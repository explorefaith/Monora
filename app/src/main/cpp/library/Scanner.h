#pragma once

#include <string>
#include <vector>

#include "support/Track.h"

namespace monora {

class Scanner {
public:
    static bool listSubdirectories(const std::string& root, std::vector<std::string>& output);
    static void listAudioTracks(const std::string& root, std::vector<Track>& output);
    static bool isAudioFile(const std::string& name);
};

}
