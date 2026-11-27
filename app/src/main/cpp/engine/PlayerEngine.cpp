#include "engine/PlayerEngine.h"

#include <android/log.h>
#include <algorithm>
#include <chrono>
#include <cmath>

namespace monora {

namespace {

constexpr auto kLogTag = "MonoraEngine";
constexpr int kDecodeChunkFrames = 2048;
constexpr int kPrimeTargetFrames = 8192;
constexpr int kMaxCallbackFrames = 4096;

}

PlayerEngine::PlayerEngine() {
    running_ = true;
    decoderThread_ = std::thread([this] { decoderLoop(); });
}

PlayerEngine::~PlayerEngine() {
    running_ = false;
    playing_ = false;
    wake_.notify_all();
    if (decoderThread_.joinable()) {
        decoderThread_.join();
    }
    output_.close();
}

void PlayerEngine::setListener(EngineListener listener) {
    std::lock_guard<std::mutex> guard(engineMutex_);
    listener_ = std::move(listener);
}

void PlayerEngine::prepare(std::vector<Track> tracks, int startIndex) {
    int startedIndex = -1;
    bool shouldResume = false;
    {
        std::lock_guard<std::mutex> guard(engineMutex_);
        queue_.setTracks(std::move(tracks), startIndex);
        if (queue_.isEmpty()) {
            playing_ = false;
            output_.pause();
        } else {
            shouldResume = playing_;
            startedIndex = queue_.currentIndex();
            if (loadTrackLocked(startedIndex)) {
                if (shouldResume) output_.start();
            } else {
                playing_ = false;
                output_.pause();
            }
        }
    }
    if (startedIndex >= 0 && listener_.onTrackStarted) {
        listener_.onTrackStarted(startedIndex);
    }
    wake_.notify_all();
}

bool PlayerEngine::loadTrackLocked(int index) {
    int attempts = queue_.size();
    while (attempts-- > 0) {
        queue_.jumpTo(index);
        const Track& track = queue_.current();
        auto fresh = std::make_unique<AudioDecoder>();
        if (fresh->open(track.path)) {
            applyDecoderLocked(std::move(fresh));
            return true;
        }
        if (listener_.onError) listener_.onError("decode failed " + track.title);
        index = queue_.next();
        if (index < 0) break;
    }
    return false;
}

void PlayerEngine::applyDecoderLocked(std::unique_ptr<AudioDecoder> replacement) {
    output_.pauseAndDrain();
    decoder_ = std::move(replacement);
    int rate = decoder_->sampleRate();
    int channels = decoder_->channels();
    durationMs_ = decoder_->durationMs();
    ring_.configure(kPrimeTargetFrames * 4, channels);
    scratch_.assign(static_cast<size_t>(kMaxCallbackFrames) * channels, 0.0f);
    {
        std::lock_guard<std::mutex> eqGuard(equalizerMutex_);
        equalizer_.configure(rate, channels);
    }
    sampleRate_ = rate;
    channelCount_ = channels;
    framesPlayed_ = 0;
    positionBaseMs_ = 0;
    seekTargetMs_ = -1;
    if (output_.sampleRate() != rate || output_.channels() != channels || !output_.isStreamOpen()) {
        output_.close();
        output_.open(rate, channels, [this](float* output, int frames) {
            return renderAudio(output, frames);
        });
    }
}

void PlayerEngine::play() {
    int startedIndex = -1;
    {
        std::lock_guard<std::mutex> guard(engineMutex_);
        if (!decoder_) {
            int index = queue_.currentIndex();
            if (index < 0 && !queue_.isEmpty()) index = 0;
            if (index < 0 || !loadTrackLocked(index)) {
                wake_.notify_all();
                return;
            }
            startedIndex = queue_.currentIndex();
        }
        playing_ = true;
        output_.start();
    }
    if (startedIndex >= 0 && listener_.onTrackStarted) {
        listener_.onTrackStarted(startedIndex);
    }
    wake_.notify_all();
}

void PlayerEngine::pause() {
    std::lock_guard<std::mutex> guard(engineMutex_);
    playing_ = false;
    output_.pause();
    wake_.notify_all();
}

void PlayerEngine::stop() {
    std::lock_guard<std::mutex> guard(engineMutex_);
    playing_ = false;
    seekTargetMs_ = 0;
    framesPlayed_ = 0;
    positionBaseMs_ = 0;
    ring_.flushFromProducer();
    if (decoder_) decoder_->seekTo(0);
    output_.pause();
    wake_.notify_all();
}

void PlayerEngine::seek(long positionMs) {
    {
        std::lock_guard<std::mutex> guard(engineMutex_);
        positionBaseMs_ = positionMs;
        framesPlayed_ = 0;
        seekTargetMs_ = positionMs;
    }
    wake_.notify_all();
}

void PlayerEngine::skipNext() {
    int startedIndex = -1;
    {
        std::lock_guard<std::mutex> guard(engineMutex_);
        int index = queue_.next();
        if (index >= 0 && loadTrackLocked(index)) {
            startedIndex = queue_.currentIndex();
            if (playing_) output_.start();
        } else {
            playing_ = false;
            output_.pause();
        }
    }
    if (startedIndex >= 0 && listener_.onTrackStarted) {
        listener_.onTrackStarted(startedIndex);
    }
    wake_.notify_all();
}

void PlayerEngine::skipPrevious() {
    int startedIndex = -1;
    {
        std::lock_guard<std::mutex> guard(engineMutex_);
        int index = queue_.previous();
        if (index >= 0 && loadTrackLocked(index)) {
            startedIndex = queue_.currentIndex();
            if (playing_) output_.start();
        } else {
            seek(0);
        }
    }
    if (startedIndex >= 0 && listener_.onTrackStarted) {
        listener_.onTrackStarted(startedIndex);
    }
    wake_.notify_all();
}

void PlayerEngine::decoderLoop() {
    std::vector<float> chunk(static_cast<size_t>(kDecodeChunkFrames) * 2);

    while (running_) {
        std::unique_lock<std::mutex> lock(engineMutex_);

        if (!playing_ || !decoder_) {
            long pendingSeek = seekTargetMs_.exchange(-1);
            if (pendingSeek >= 0 && decoder_) {
                decoder_->seekTo(pendingSeek);
                ring_.flushFromProducer();
            }
            wake_.wait_for(lock, std::chrono::milliseconds(120), [this] {
                return seekTargetMs_.load() >= 0 || (playing_ && decoder_);
            });
            continue;
        }

        long pendingSeek = seekTargetMs_.exchange(-1);
        if (pendingSeek >= 0) {
            decoder_->seekTo(pendingSeek);
            ring_.flushFromProducer();
        }

        int channels = channelCount_.load();
        if (chunk.size() < static_cast<size_t>(kDecodeChunkFrames) * channels) {
            chunk.resize(static_cast<size_t>(kDecodeChunkFrames) * channels);
        }

        size_t freeFrames = ring_.freeFrames();
        if (freeFrames < 512) {
            wake_.wait_for(lock, std::chrono::milliseconds(12), [this] {
                return seekTargetMs_.load() >= 0 || !playing_ || !running_;
            });
            continue;
        }

        int wanted = std::min<int>(kDecodeChunkFrames, static_cast<int>(freeFrames));
        int produced = decoder_->read(chunk.data(), wanted);
        if (produced > 0) {
            ring_.write(chunk.data(), produced);
            continue;
        }

        if (!decoder_->hasReachedEnd()) {
            wake_.wait_for(lock, std::chrono::milliseconds(8), [this] {
                return seekTargetMs_.load() >= 0 || !playing_ || !running_;
            });
            continue;
        }

        long position = positionBaseMs_.load() +
                        static_cast<long>(framesPlayed_.load() * 1000.0 / sampleRate_.load());
        if (position < durationMs_ - 80 && queue_.repeatMode() != RepeatMode::One) {
            wake_.wait_for(lock, std::chrono::milliseconds(8), [this] {
                return seekTargetMs_.load() >= 0 || !playing_ || !running_;
            });
            continue;
        }

        if (queue_.repeatMode() == RepeatMode::One) {
            framesPlayed_ = 0;
            positionBaseMs_ = 0;
            decoder_->seekTo(0);
            ring_.flushFromProducer();
            continue;
        }

        int nextIndex = queue_.next();
        if (nextIndex >= 0 && loadTrackLocked(nextIndex)) {
            int trackStarted = queue_.currentIndex();
            if (playing_) output_.start();
            lock.unlock();
            if (listener_.onTrackStarted) listener_.onTrackStarted(trackStarted);
            continue;
        }

        lock.unlock();
        while (ring_.availableFrames() > 0 && playing_.load() && running_) {
            std::this_thread::sleep_for(std::chrono::milliseconds(20));
        }
        lock.lock();
        playing_ = false;
        output_.pause();
        lock.unlock();
        if (listener_.onQueueEnded) listener_.onQueueEnded();
    }
}

size_t PlayerEngine::renderAudio(float* output, int frames) {
    int channels = channelCount_.load();
    int wanted = frames < kMaxCallbackFrames ? frames : kMaxCallbackFrames;
    size_t produced = ring_.read(scratch_.data(), wanted);
    if (produced == 0) return 0;

    {
        std::lock_guard<std::mutex> guard(equalizerMutex_);
        equalizer_.process(scratch_.data(), produced);
    }

    float target = targetVolume_.load();
    float step = (target - smoothedVolume_) / static_cast<float>(produced);
    for (size_t frame = 0; frame < produced; ++frame) {
        smoothedVolume_ += step;
        for (int channel = 0; channel < channels; ++channel) {
            output[frame * channels + channel] = scratch_[frame * channels + channel] * smoothedVolume_;
        }
    }

    framesPlayed_.fetch_add(produced, std::memory_order_relaxed);
    return produced;
}

long PlayerEngine::positionMs() const {
    long base = positionBaseMs_.load();
    long frames = framesPlayed_.load();
    return base + static_cast<long>(frames * 1000.0 / sampleRate_.load());
}

long PlayerEngine::durationMs() const {
    std::lock_guard<std::mutex> guard(engineMutex_);
    return durationMs_;
}

bool PlayerEngine::isPlaying() const {
    return playing_.load();
}

bool PlayerEngine::hasCurrentTrack() const {
    std::lock_guard<std::mutex> guard(engineMutex_);
    return decoder_ != nullptr;
}

int PlayerEngine::currentTrackIndex() const {
    std::lock_guard<std::mutex> guard(engineMutex_);
    return queue_.currentIndex();
}

int PlayerEngine::queueSize() const {
    std::lock_guard<std::mutex> guard(engineMutex_);
    return queue_.size();
}

const Track& PlayerEngine::currentTrack() const {
    std::lock_guard<std::mutex> guard(engineMutex_);
    return queue_.current();
}

void PlayerEngine::setShuffle(bool enabled) {
    std::lock_guard<std::mutex> guard(engineMutex_);
    queue_.setShuffle(enabled);
}

void PlayerEngine::setRepeatMode(int mode) {
    std::lock_guard<std::mutex> guard(engineMutex_);
    queue_.setRepeatMode(static_cast<RepeatMode>(mode));
}

void PlayerEngine::setVolume(float volume) {
    targetVolume_ = volume;
}

void PlayerEngine::setEqualizerBand(int band, double gainDb) {
    std::lock_guard<std::mutex> guard(equalizerMutex_);
    equalizer_.setBandGainDb(band, gainDb);
}

void PlayerEngine::setEqualizerEnabled(bool enabled) {
    std::lock_guard<std::mutex> guard(equalizerMutex_);
    equalizer_.setEnabled(enabled);
}

void PlayerEngine::playTestTone() {
    std::lock_guard<std::mutex> guard(engineMutex_);
    __android_log_print(ANDROID_LOG_INFO, kLogTag, "test tone requested");
    ring_.configure(48000, 2);
    std::vector<float> tone(static_cast<size_t>(48000) * 2);
    for (size_t frame = 0; frame < tone.size() / 2; ++frame) {
        float sample = 0.35f * std::sin(2.0 * 3.14159265358979323846 * 440.0 * frame / 48000.0);
        tone[frame * 2] = sample;
        tone[frame * 2 + 1] = sample;
    }
    ring_.write(tone.data(), static_cast<size_t>(48000));
    if (output_.sampleRate() != 48000 || output_.channels() != 2 || !output_.isStreamOpen()) {
        output_.close();
        output_.open(48000, 2, [this](float* output, int frames) {
            return renderAudio(output, frames);
        });
    }
    if (!output_.start()) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "test tone output start failed");
    }
}

}
