#pragma once

#include <string>

namespace monora {

struct Track {
    std::string path;
    std::string title;
    std::string artist;
    std::string album;
    long durationMs = 0;
    long sizeBytes = 0;

    bool isValid() const { return !path.empty(); }
};

}
