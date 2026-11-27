#pragma once

#include <string>
#include <vector>
#include <cstdint>

namespace monora {

struct AudioTags {
    std::string title;
    std::string artist;
    std::string album;
    std::string genre;
    long durationMs = 0;
    int sampleRate = 0;
    int bitDepth = 0;
    int channels = 0;
    int bitrateKbps = 0;
    int trackNumber = 0;
    int year = 0;
};

class TagReader {
public:
    static bool read(const std::string& path, AudioTags& tags);
    static std::vector<uint8_t> extractArtwork(const std::string& path);
};

}
