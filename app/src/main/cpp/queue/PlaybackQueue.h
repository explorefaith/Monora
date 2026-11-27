#pragma once

#include <algorithm>
#include <numeric>
#include <random>
#include <vector>

#include "support/Track.h"

namespace monora {

enum class RepeatMode { Off, All, One };

class PlaybackQueue {
public:
    void setTracks(std::vector<Track> tracks, int startIndex) {
        tracks_ = std::move(tracks);
        order_.resize(tracks_.size());
        std::iota(order_.begin(), order_.end(), 0);
        shuffled_ = false;
        currentIndex_ = startIndex >= 0 && startIndex < static_cast<int>(tracks_.size()) ? startIndex : -1;
    }

    const Track& current() const {
        return trackAt(currentIndex_);
    }

    int currentIndex() const { return currentIndex_; }
    int size() const { return static_cast<int>(tracks_.size()); }
    bool isEmpty() const { return tracks_.empty(); }

    int next() {
        if (tracks_.empty()) return -1;
        if (shuffle_ && !shuffled_) reshuffle();
        if (currentIndex_ < 0) return order_.empty() ? -1 : static_cast<int>(order_.front());

        int position = positionOf(currentIndex_);
        if (position + 1 < static_cast<int>(order_.size())) return order_[position + 1];
        if (repeat_ == RepeatMode::All) {
            if (shuffle_ && !order_.empty()) {
                std::shuffle(order_.begin(), order_.end(), random_);
                return order_.front();
            }
            return order_.front();
        }
        return -1;
    }

    int previous() {
        if (tracks_.empty() || currentIndex_ < 0) return -1;
        int position = positionOf(currentIndex_);
        if (position > 0) return order_[position - 1];
        if (repeat_ == RepeatMode::All && !order_.empty()) return order_.back();
        return -1;
    }

    bool hasNext() {
        if (tracks_.empty()) return false;
        if (repeat_ == RepeatMode::All) return true;
        if (currentIndex_ < 0) return !order_.empty();
        return positionOf(currentIndex_) + 1 < static_cast<int>(order_.size());
    }

    void jumpTo(int index) {
        if (index >= 0 && index < static_cast<int>(tracks_.size())) currentIndex_ = index;
    }

    void setShuffle(bool enabled) {
        shuffle_ = enabled;
        shuffled_ = false;
    }

    bool isShuffle() const { return shuffle_; }

    void setRepeatMode(RepeatMode mode) { repeat_ = mode; }
    RepeatMode repeatMode() const { return repeat_; }

private:
    const Track& trackAt(int index) const {
        static const Track empty;
        return index >= 0 && index < static_cast<int>(tracks_.size()) ? tracks_[index] : empty;
    }

    int positionOf(int trackIndex) const {
        auto it = std::find(order_.begin(), order_.end(), trackIndex);
        return it == order_.end() ? -1 : static_cast<int>(it - order_.begin());
    }

    void reshuffle() {
        if (tracks_.empty()) return;
        std::shuffle(order_.begin(), order_.end(), random_);
        if (currentIndex_ >= 0) {
            int position = positionOf(currentIndex_);
            if (position > 0) {
                std::swap(order_[0], order_[position]);
            }
        }
        shuffled_ = true;
    }

    std::vector<Track> tracks_;
    std::vector<int> order_;
    std::mt19937 random_{std::random_device{}()};
    int currentIndex_ = -1;
    bool shuffle_ = false;
    bool shuffled_ = false;
    RepeatMode repeat_ = RepeatMode::Off;
};

}
