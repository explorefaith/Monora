#pragma once

#include <aaudio/AAudio.h>
#include <functional>
#include <string>

namespace monora {

class OutputStage {
public:
    using RenderCallback = std::function<size_t(float* output, int frames)>;

    ~OutputStage();

    bool open(int sampleRate, int channels, const RenderCallback& callback);
    bool openWithConfig(int sampleRate, int channels, aaudio_performance_mode_t performanceMode);
    void close();

    bool start();
    bool pause();
    bool pauseAndDrain();

    bool isStreamOpen() const;
    bool isRunning() const;
    int sampleRate() const { return sampleRate_; }
    int channels() const { return channels_; }
    std::string lastError() const { return lastError_; }

private:
    static aaudio_data_callback_result_t renderRequested(AAudioStream* stream, void* userData, void* audioData, int32_t frames);

    AAudioStream* stream_ = nullptr;
    RenderCallback callback_;
    int sampleRate_ = 48000;
    int channels_ = 2;
    std::string lastError_;
};

}
