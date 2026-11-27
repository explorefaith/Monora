#pragma once

#include <atomic>
#include <condition_variable>
#include <functional>
#include <memory>
#include <mutex>
#include <string>
#include <thread>
#include <vector>

#include "engine/AudioDecoder.h"
#include "engine/Equalizer.h"
#include "engine/OutputStage.h"
#include "engine/RingBuffer.h"
#include "queue/PlaybackQueue.h"
#include "support/Track.h"

namespace monora {

struct EngineListener {
    std::function<void(int index)> onTrackStarted;
    std::function<void()> onQueueEnded;
    std::function<void(std::string message)> onError;
};

class PlayerEngine {
public:
    PlayerEngine();
    ~PlayerEngine();

    PlayerEngine(const PlayerEngine&) = delete;
    PlayerEngine& operator=(const PlayerEngine&) = delete;

    void setListener(EngineListener listener);
    void prepare(std::vector<Track> tracks, int startIndex);
    void play();
    void pause();
    void stop();
    void seek(long positionMs);
    void skipNext();
    void skipPrevious();

    long positionMs() const;
    long durationMs() const;
    bool isPlaying() const;
    bool hasCurrentTrack() const;
    int currentTrackIndex() const;
    int queueSize() const;
    const Track& currentTrack() const;

    void setShuffle(bool enabled);
    void setRepeatMode(int mode);
    void setVolume(float volume);
    void setEqualizerBand(int band, double gainDb);
    void setEqualizerEnabled(bool enabled);
    void playTestTone();

private:
    void decoderLoop();
    bool loadTrackLocked(int index);
    void applyDecoderLocked(std::unique_ptr<AudioDecoder> replacement);
    size_t renderAudio(float* output, int frames);

    OutputStage output_;
    Equalizer equalizer_;
    RingBuffer ring_;
    PlaybackQueue queue_;
    std::unique_ptr<AudioDecoder> decoder_;
    EngineListener listener_;

    std::thread decoderThread_;
    mutable std::mutex engineMutex_;
    std::mutex equalizerMutex_;
    std::condition_variable wake_;

    std::atomic<bool> running_{false};
    std::atomic<bool> playing_{false};
    std::atomic<long> framesPlayed_{0};
    std::atomic<long> positionBaseMs_{0};
    std::atomic<long> seekTargetMs_{-1};
    std::atomic<int> sampleRate_{48000};
    std::atomic<int> channelCount_{2};
    std::atomic<float> targetVolume_{1.0f};
    long durationMs_ = 0;
    std::vector<float> scratch_;
    float smoothedVolume_ = 1.0f;
};

}
