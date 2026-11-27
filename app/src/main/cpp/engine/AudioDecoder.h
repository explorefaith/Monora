#pragma once

#include <media/NdkMediaCodec.h>
#include <media/NdkMediaExtractor.h>
#include <media/NdkMediaFormat.h>
#include <cstdint>
#include <string>
#include <vector>

namespace monora {

class AudioDecoder {
public:
    AudioDecoder() = default;
    ~AudioDecoder();

    AudioDecoder(const AudioDecoder&) = delete;
    AudioDecoder& operator=(const AudioDecoder&) = delete;

    bool open(const std::string& path);
    void close();

    int read(float* destination, int frames);
    bool seekTo(long positionMs);

    long durationMs() const { return durationUs_ / 1000; }
    int sampleRate() const { return sampleRate_; }
    int channels() const { return channels_; }
    bool hasReachedEnd() const { return reachedEnd_; }

private:
    bool selectAudioTrack();
    bool startCodecIfNeeded();
    int consumePending(float* destination, int frames);
    int decodeFromCodec();
    int readRawPcm(int frames);
    void appendConverted(const uint8_t* source, size_t sampleCount);

    AMediaExtractor* extractor_ = nullptr;
    AMediaCodec* codec_ = nullptr;
    bool usingCodec_ = false;
    bool reachedEnd_ = false;
    int trackIndex_ = -1;
    int sampleRate_ = 44100;
    int channels_ = 2;
    int pcmEncoding_ = 2;
    int64_t durationUs_ = 0;
    std::vector<float> pending_;
    size_t pendingOffset_ = 0;
};

}
