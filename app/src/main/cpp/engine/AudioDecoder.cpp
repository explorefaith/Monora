#include "engine/AudioDecoder.h"

#include <android/log.h>
#include <cstring>

namespace monora {

namespace {

constexpr auto kLogTag = "MonoraDecoder";
constexpr int kEncodingFloat = 4;
constexpr int kEncodingInt24Packed = 21;
constexpr int kEncodingInt32 = 22;

int bytesPerSampleFor(int encoding) {
    if (encoding == kEncodingFloat || encoding == kEncodingInt32) return 4;
    if (encoding == kEncodingInt24Packed) return 3;
    return 2;
}

}

AudioDecoder::~AudioDecoder() {
    close();
}

void AudioDecoder::close() {
    if (codec_ != nullptr) {
        AMediaCodec_stop(codec_);
        AMediaCodec_delete(codec_);
        codec_ = nullptr;
    }
    if (extractor_ != nullptr) {
        AMediaExtractor_delete(extractor_);
        extractor_ = nullptr;
    }
    usingCodec_ = false;
    reachedEnd_ = false;
    pending_.clear();
    pendingOffset_ = 0;
}

bool AudioDecoder::open(const std::string& path) {
    close();
    extractor_ = AMediaExtractor_new();
    if (extractor_ == nullptr) return false;
    media_status_t status = AMediaExtractor_setDataSource(extractor_, path.c_str());
    if (status != AMEDIA_OK) {
        __android_log_print(ANDROID_LOG_WARN, kLogTag, "dataSource failed %s", path.c_str());
        AMediaExtractor_delete(extractor_);
        extractor_ = nullptr;
        return false;
    }
    if (!selectAudioTrack()) {
        AMediaExtractor_delete(extractor_);
        extractor_ = nullptr;
        return false;
    }
    if (usingCodec_ && !startCodecIfNeeded()) {
        AMediaExtractor_delete(extractor_);
        extractor_ = nullptr;
        return false;
    }
    __android_log_print(ANDROID_LOG_INFO, kLogTag, "open %s rate=%d ch=%d codec=%d dur=%ld",
                        path.c_str(), sampleRate_, channels_, usingCodec_, durationUs_ / 1000);
    return true;
}

bool AudioDecoder::selectAudioTrack() {
    int trackCount = AMediaExtractor_getTrackCount(extractor_);
    for (int index = 0; index < trackCount; ++index) {
        AMediaFormat* format = AMediaExtractor_getTrackFormat(extractor_, index);
        const char* mime = nullptr;
        if (!AMediaFormat_getString(format, AMEDIAFORMAT_KEY_MIME, &mime)) {
            AMediaFormat_delete(format);
            continue;
        }
        if (std::strncmp(mime, "audio/", 6) != 0) {
            AMediaFormat_delete(format);
            continue;
        }
        AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_SAMPLE_RATE, &sampleRate_);
        AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_CHANNEL_COUNT, &channels_);
        AMediaFormat_getInt64(format, AMEDIAFORMAT_KEY_DURATION, &durationUs_);
        AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_PCM_ENCODING, &pcmEncoding_);
        usingCodec_ = std::strcmp(mime, "audio/raw") != 0;
        AMediaExtractor_selectTrack(extractor_, index);
        trackIndex_ = index;
        AMediaFormat_delete(format);
        return true;
    }
    return false;
}

bool AudioDecoder::startCodecIfNeeded() {
    AMediaFormat* format = AMediaExtractor_getTrackFormat(extractor_, trackIndex_);
    const char* mime = nullptr;
    AMediaFormat_getString(format, AMEDIAFORMAT_KEY_MIME, &mime);
    codec_ = AMediaCodec_createDecoderByType(mime);
    if (codec_ == nullptr) {
        AMediaFormat_delete(format);
        return false;
    }
    media_status_t status = AMediaCodec_configure(codec_, format, nullptr, nullptr, 0);
    AMediaFormat_delete(format);
    if (status != AMEDIA_OK) return false;
    status = AMediaCodec_start(codec_);
    return status == AMEDIA_OK;
}

bool AudioDecoder::seekTo(long positionMs) {
    if (extractor_ == nullptr) return false;
    AMediaExtractor_seekTo(extractor_, positionMs * 1000, AMEDIAEXTRACTOR_SEEK_CLOSEST_SYNC);
    if (codec_ != nullptr) {
        AMediaCodec_flush(codec_);
    }
    pending_.clear();
    pendingOffset_ = 0;
    reachedEnd_ = false;
    return true;
}

void AudioDecoder::appendConverted(const uint8_t* source, size_t sampleCount) {
    if (pendingOffset_ > 0) {
        pending_.erase(pending_.begin(), pending_.begin() + static_cast<long>(pendingOffset_));
        pendingOffset_ = 0;
    }
    size_t previousSize = pending_.size();
    pending_.resize(previousSize + sampleCount);
    float* target = pending_.data() + previousSize;
    switch (pcmEncoding_) {
        case kEncodingFloat: {
            float value;
            for (size_t index = 0; index < sampleCount; ++index) {
                std::memcpy(&value, source + index * 4, 4);
                target[index] = value;
            }
            break;
        }
        case kEncodingInt32: {
            int32_t value;
            for (size_t index = 0; index < sampleCount; ++index) {
                std::memcpy(&value, source + index * 4, 4);
                target[index] = static_cast<float>(value) / 2147483648.0f;
            }
            break;
        }
        case kEncodingInt24Packed: {
            for (size_t index = 0; index < sampleCount; ++index) {
                const uint8_t* bytes = source + index * 3;
                int32_t value = static_cast<int8_t>(bytes[2]) << 16 | bytes[1] << 8 | bytes[0];
                target[index] = static_cast<float>(value) / 8388608.0f;
            }
            break;
        }
        default: {
            int16_t value;
            for (size_t index = 0; index < sampleCount; ++index) {
                std::memcpy(&value, source + index * 2, 2);
                target[index] = static_cast<float>(value) / 32768.0f;
            }
            break;
        }
    }
}

int AudioDecoder::consumePending(float* destination, int frames) {
    int available = static_cast<int>((pending_.size() - pendingOffset_) / channels_);
    int toCopy = frames < available ? frames : available;
    if (toCopy > 0) {
        std::memcpy(destination, pending_.data() + pendingOffset_,
                    static_cast<size_t>(toCopy) * channels_ * sizeof(float));
        pendingOffset_ += static_cast<size_t>(toCopy) * channels_;
        if (pendingOffset_ >= pending_.size()) {
            pending_.clear();
            pendingOffset_ = 0;
        }
    }
    return toCopy;
}

int AudioDecoder::read(float* destination, int frames) {
    if (extractor_ == nullptr) return 0;
    int copied = consumePending(destination, frames);
    while (copied < frames && !reachedEnd_) {
        int produced = usingCodec_
            ? decodeFromCodec()
            : readRawPcm(frames - copied);
        if (produced <= 0) break;
        copied += consumePending(destination + static_cast<size_t>(copied) * channels_, frames - copied);
    }
    return copied;
}

int AudioDecoder::readRawPcm(int frames) {
    if (!pending_.empty()) return 0;
    static thread_local std::vector<uint8_t> raw;
    int bytesPerSample = bytesPerSampleFor(pcmEncoding_);
    size_t wanted = static_cast<size_t>(frames) * channels_ * bytesPerSample;
    raw.resize(wanted);
    ssize_t sampleSize = AMediaExtractor_readSampleData(extractor_, raw.data(), wanted);
    if (sampleSize <= 0) {
        reachedEnd_ = true;
        return 0;
    }
    size_t sampleCount = static_cast<size_t>(sampleSize) / bytesPerSample;
    appendConverted(raw.data(), sampleCount);
    AMediaExtractor_advance(extractor_);
    return static_cast<int>(sampleCount / channels_);
}

int AudioDecoder::decodeFromCodec() {
    if (!pending_.empty()) return 0;
    static thread_local std::vector<uint8_t> raw;
    bool inputQueued = false;

    ssize_t inputIndex = AMediaCodec_dequeueInputBuffer(codec_, 10000);
    if (inputIndex >= 0) {
        size_t inputCapacity = 0;
        uint8_t* inputBuffer = AMediaCodec_getInputBuffer(codec_, inputIndex, &inputCapacity);
        ssize_t sampleSize = AMediaExtractor_readSampleData(extractor_, inputBuffer, inputCapacity);
        if (sampleSize < 0) {
            AMediaCodec_queueInputBuffer(codec_, inputIndex, 0, 0, 0, AMEDIACODEC_BUFFER_FLAG_END_OF_STREAM);
        } else {
            AMediaCodec_queueInputBuffer(codec_, inputIndex, 0, static_cast<size_t>(sampleSize),
                                         AMediaExtractor_getSampleTime(extractor_), 0);
            AMediaExtractor_advance(extractor_);
        }
        inputQueued = true;
    }

    AMediaCodecBufferInfo info{};
    for (;;) {
        ssize_t outputIndex = AMediaCodec_dequeueOutputBuffer(codec_, &info, inputQueued ? 10000 : 0);
        if (outputIndex == AMEDIACODEC_INFO_TRY_AGAIN_LATER) break;
        if (outputIndex == AMEDIACODEC_INFO_OUTPUT_FORMAT_CHANGED) {
            AMediaFormat* format = AMediaCodec_getOutputFormat(codec_);
            AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_SAMPLE_RATE, &sampleRate_);
            AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_CHANNEL_COUNT, &channels_);
            AMediaFormat_getInt32(format, AMEDIAFORMAT_KEY_PCM_ENCODING, &pcmEncoding_);
            AMediaFormat_delete(format);
            continue;
        }
        if (outputIndex < 0) break;

        size_t outputCapacity = 0;
        uint8_t* outputBuffer = AMediaCodec_getOutputBuffer(codec_, outputIndex, &outputCapacity);
        if (outputBuffer != nullptr && info.size > 0) {
            int bytesPerSample = bytesPerSampleFor(pcmEncoding_);
            size_t sampleCount = static_cast<size_t>(info.size) / bytesPerSample;
            appendConverted(outputBuffer + info.offset, sampleCount);
        }
        AMediaCodec_releaseOutputBuffer(codec_, outputIndex, false);
        if ((info.flags & AMEDIACODEC_BUFFER_FLAG_END_OF_STREAM) != 0) {
            reachedEnd_ = true;
        }
    }

    return pending_.empty() ? 0 : static_cast<int>(pending_.size() / channels_);
}

}
