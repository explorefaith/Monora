#pragma once

#include <array>
#include <cmath>
#include <cstddef>
#include <vector>

namespace monora {

class Equalizer {
public:
    static constexpr int kBandCount = 5;
    static constexpr double kBandCenterHz[kBandCount] = {60.0, 230.0, 910.0, 3600.0, 14000.0};

    void configure(double sampleRate, int channels) {
        sampleRate_ = sampleRate;
        channels_ = channels;
        for (int band = 0; band < kBandCount; ++band) {
            rebuildBand(band);
        }
    }

    void setBandGainDb(int band, double gainDb) {
        if (band < 0 || band >= kBandCount) return;
        bandGainDb_[band] = gainDb;
        rebuildBand(band);
    }

    double bandGainDb(int band) const {
        return band < 0 || band >= kBandCount ? 0.0 : bandGainDb_[band];
    }

    void setEnabled(bool enabled) { enabled_ = enabled; }
    bool isEnabled() const { return enabled_; }

    void reset() {
        for (auto& band : bands_) {
            for (auto& channel : band.channels) {
                channel = FilterState{};
            }
        }
    }

    void process(float* interleaved, size_t frames) {
        if (!enabled_ || allBandsFlat()) return;
        int activeChannels = channels_ < 8 ? channels_ : 8;
        for (size_t frame = 0; frame < frames; ++frame) {
            for (int channel = 0; channel < activeChannels; ++channel) {
                double sample = interleaved[frame * channels_ + channel];
                for (auto& band : bands_) {
                    sample = band.channels[channel].apply(sample);
                }
                interleaved[frame * channels_ + channel] = static_cast<float>(sample);
            }
        }
    }

private:
    struct FilterState {
        double num0 = 1.0;
        double num1 = 0.0;
        double num2 = 0.0;
        double den1 = 0.0;
        double den2 = 0.0;
        double x1 = 0.0;
        double x2 = 0.0;
        double y1 = 0.0;
        double y2 = 0.0;

        double apply(double input) {
            double output = num0 * input + num1 * x1 + num2 * x2 - den1 * y1 - den2 * y2;
            x2 = x1;
            x1 = input;
            y2 = y1;
            y1 = output;
            return output;
        }
    };

    struct Band {
        std::array<FilterState, 8> channels;
    };

    void rebuildBand(int band) {
        double normalizedFrequency = kBandCenterHz[band] / sampleRate_;
        if (normalizedFrequency <= 0.0 || normalizedFrequency >= 1.0) return;
        double gain = std::pow(10.0, bandGainDb_[band] / 40.0);
        double omega = 2.0 * 3.14159265358979323846 * normalizedFrequency;
        double cosine = std::cos(omega);
        double sine = std::sin(omega);
        double alpha = sine / (2.0 * kBandQ[band]);

        double b0, b1, b2, a0, a1, a2;
        if (band == 0) {
            b0 = gain * ((gain + 1.0) - (gain - 1.0) * cosine + 2.0 * std::sqrt(gain) * alpha);
            b1 = 2.0 * gain * ((gain - 1.0) - (gain + 1.0) * cosine);
            b2 = gain * ((gain + 1.0) - (gain - 1.0) * cosine - 2.0 * std::sqrt(gain) * alpha);
            a0 = (gain + 1.0) + (gain - 1.0) * cosine + 2.0 * std::sqrt(gain) * alpha;
            a1 = -2.0 * ((gain - 1.0) + (gain + 1.0) * cosine);
            a2 = (gain + 1.0) + (gain - 1.0) * cosine - 2.0 * std::sqrt(gain) * alpha;
        } else if (band == kBandCount - 1) {
            b0 = gain * ((gain + 1.0) + (gain - 1.0) * cosine + 2.0 * std::sqrt(gain) * alpha);
            b1 = -2.0 * gain * ((gain - 1.0) + (gain + 1.0) * cosine);
            b2 = gain * ((gain + 1.0) + (gain - 1.0) * cosine - 2.0 * std::sqrt(gain) * alpha);
            a0 = (gain + 1.0) - (gain - 1.0) * cosine + 2.0 * std::sqrt(gain) * alpha;
            a1 = 2.0 * ((gain - 1.0) - (gain + 1.0) * cosine);
            a2 = (gain + 1.0) - (gain - 1.0) * cosine - 2.0 * std::sqrt(gain) * alpha;
        } else {
            b0 = 1.0 + alpha * gain;
            b1 = -2.0 * cosine;
            b2 = 1.0 - alpha * gain;
            a0 = 1.0 + alpha / gain;
            a1 = -2.0 * cosine;
            a2 = 1.0 - alpha / gain;
        }

        b1 /= a0;
        b2 /= a0;
        a1 /= a0;
        a2 /= a0;
        b0 /= a0;
        for (auto& channel : bands_[band].channels) {
            channel.num0 = b0;
            channel.num1 = b1;
            channel.num2 = b2;
            channel.den1 = a1;
            channel.den2 = a2;
        }
    }

    bool allBandsFlat() const {
        for (double gain : bandGainDb_) {
            if (std::fabs(gain) > 0.05) return false;
        }
        return true;
    }

    static constexpr double kBandQ[kBandCount] = {0.7071, 1.1, 1.1, 1.1, 0.7071};

    std::array<Band, kBandCount> bands_;
    std::array<double, kBandCount> bandGainDb_{0.0, 0.0, 0.0, 0.0, 0.0};
    double sampleRate_ = 48000.0;
    int channels_ = 2;
    bool enabled_ = true;
};

}
