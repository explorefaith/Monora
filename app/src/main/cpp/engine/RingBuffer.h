#pragma once

#include <atomic>
#include <cstddef>
#include <vector>

namespace monora {

class RingBuffer {
public:
    void configure(size_t capacityFrames, int channels) {
        size_t frames = nextPowerOfTwo(capacityFrames);
        storage_.assign(frames * channels, 0.0f);
        channels_ = channels;
        mask_ = frames - 1;
        readIndex_.store(0, std::memory_order_relaxed);
        writeIndex_.store(0, std::memory_order_relaxed);
    }

    void write(const float* source, size_t frames) {
        size_t writePos = writeIndex_.load(std::memory_order_relaxed);
        for (size_t frame = 0; frame < frames; ++frame) {
            size_t slot = (writePos + frame) & mask_;
            for (int channel = 0; channel < channels_; ++channel) {
                storage_[slot * channels_ + channel] = source[frame * channels_ + channel];
            }
        }
        writeIndex_.store(writePos + frames, std::memory_order_release);
    }

    size_t read(float* destination, size_t frames) {
        size_t readPos = readIndex_.load(std::memory_order_relaxed);
        size_t writePos = writeIndex_.load(std::memory_order_acquire);
        size_t available = writePos - readPos;
        size_t toRead = frames < available ? frames : available;
        for (size_t frame = 0; frame < toRead; ++frame) {
            size_t slot = (readPos + frame) & mask_;
            for (int channel = 0; channel < channels_; ++channel) {
                destination[frame * channels_ + channel] = storage_[slot * channels_ + channel];
            }
        }
        readIndex_.store(readPos + toRead, std::memory_order_release);
        return toRead;
    }

    void skip(size_t frames) {
        readIndex_.fetch_add(frames, std::memory_order_release);
    }

    size_t availableFrames() const {
        return writeIndex_.load(std::memory_order_acquire) - readIndex_.load(std::memory_order_relaxed);
    }

    size_t freeFrames() const {
        return mask_ + 1 - availableFrames();
    }

    void clear() {
        readIndex_.store(0, std::memory_order_relaxed);
        writeIndex_.store(0, std::memory_order_relaxed);
    }

    void flushFromProducer() {
        writeIndex_.store(readIndex_.load(std::memory_order_acquire), std::memory_order_release);
    }

private:
    static size_t nextPowerOfTwo(size_t value) {
        size_t result = 1;
        while (result < value) result <<= 1;
        return result;
    }

    std::vector<float> storage_;
    std::atomic<size_t> readIndex_{0};
    std::atomic<size_t> writeIndex_{0};
    size_t mask_ = 0;
    int channels_ = 2;
};

}
