#include "engine/OutputStage.h"

#include <android/log.h>

namespace monora {

namespace {

constexpr auto kLogTag = "MonoraOutput";

}

OutputStage::~OutputStage() {
    close();
}

aaudio_data_callback_result_t OutputStage::renderRequested(AAudioStream*, void* userData, void* audioData, int32_t frames) {
    auto* stage = static_cast<OutputStage*>(userData);
    if (stage->callback_ == nullptr) return AAUDIO_CALLBACK_RESULT_CONTINUE;
    auto* output = static_cast<float*>(audioData);
    size_t produced = stage->callback_(output, frames);
    if (static_cast<size_t>(frames) > produced) {
        for (size_t index = produced * stage->channels_; index < static_cast<size_t>(frames) * stage->channels_; ++index) {
            output[index] = 0.0f;
        }
    }
    return AAUDIO_CALLBACK_RESULT_CONTINUE;
}

bool OutputStage::openWithConfig(int sampleRate, int channels, aaudio_performance_mode_t performanceMode) {
    AAudioStreamBuilder* builder = nullptr;
    aaudio_result_t result = AAudio_createStreamBuilder(&builder);
    if (result != AAUDIO_OK || builder == nullptr) {
        lastError_ = "builder";
        return false;
    }
    AAudioStreamBuilder_setPerformanceMode(builder, performanceMode);
    AAudioStreamBuilder_setUsage(builder, AAUDIO_USAGE_MEDIA);
    AAudioStreamBuilder_setContentType(builder, AAUDIO_CONTENT_TYPE_MUSIC);
    AAudioStreamBuilder_setFormat(builder, AAUDIO_FORMAT_PCM_FLOAT);
    AAudioStreamBuilder_setSampleRate(builder, sampleRate);
    AAudioStreamBuilder_setChannelCount(builder, channels);
    AAudioStreamBuilder_setDataCallback(builder, renderRequested, this);
    AAudioStreamBuilder_setErrorCallback(builder,
        [](AAudioStream*, void* userData, aaudio_result_t error) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag, "stream error %d", error);
            static_cast<OutputStage*>(userData)->stream_ = nullptr;
        },
        this);

    result = AAudioStreamBuilder_openStream(builder, &stream_);
    AAudioStreamBuilder_delete(builder);
    if (result != AAUDIO_OK) {
        lastError_ = AAudio_convertResultToText(result);
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "open failed rate=%d ch=%d mode=%d err=%s",
                            sampleRate, channels, performanceMode, lastError_.c_str());
        stream_ = nullptr;
        return false;
    }
    __android_log_print(ANDROID_LOG_INFO, kLogTag, "open rate=%d ch=%d mode=%d burst=%d", sampleRate, channels,
                        performanceMode, AAudioStream_getFramesPerBurst(stream_));
    return true;
}

bool OutputStage::open(int sampleRate, int channels, const RenderCallback& callback) {
    close();
    callback_ = callback;
    sampleRate_ = sampleRate;
    channels_ = channels;

    if (openWithConfig(sampleRate, channels, AAUDIO_PERFORMANCE_MODE_LOW_LATENCY)) return true;
    __android_log_print(ANDROID_LOG_WARN, kLogTag, "low-latency open failed, retrying without performance mode");
    if (openWithConfig(sampleRate, channels, AAUDIO_PERFORMANCE_MODE_NONE)) return true;
    __android_log_print(ANDROID_LOG_ERROR, kLogTag, "all output configurations failed: %s", lastError_.c_str());
    return false;
}

void OutputStage::close() {
    if (stream_ != nullptr) {
        AAudioStream_close(stream_);
        stream_ = nullptr;
    }
}

bool OutputStage::start() {
    if (stream_ == nullptr) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "start called with no stream");
        return false;
    }
    aaudio_result_t result = AAudioStream_requestStart(stream_);
    if (result != AAUDIO_OK) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "start failed %d", result);
        return false;
    }
    __android_log_print(ANDROID_LOG_INFO, kLogTag, "started");
    return true;
}

bool OutputStage::pause() {
    if (stream_ == nullptr) return false;
    aaudio_result_t result = AAudioStream_requestPause(stream_);
    return result == AAUDIO_OK;
}

bool OutputStage::pauseAndDrain() {
    if (stream_ == nullptr) return false;
    AAudioStream_requestPause(stream_);
    aaudio_stream_state_t nextState = AAUDIO_STREAM_STATE_UNKNOWN;
    aaudio_result_t result = AAudioStream_waitForStateChange(stream_, AAUDIO_STREAM_STATE_PAUSING, &nextState, 300000000);
    return result == AAUDIO_OK && nextState == AAUDIO_STREAM_STATE_PAUSED;
}

bool OutputStage::isStreamOpen() const {
    return stream_ != nullptr;
}

bool OutputStage::isRunning() const {
    if (stream_ == nullptr) return false;
    aaudio_stream_state_t state = AAudioStream_getState(stream_);
    return state == AAUDIO_STREAM_STATE_STARTED || state == AAUDIO_STREAM_STATE_STARTING;
}

}
