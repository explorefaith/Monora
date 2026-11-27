#pragma once

#include <string>
#include <vector>

namespace monora {

struct LrcLine {
    long timeMs = 0;
    std::string text;
};

class LrcParser {
public:
    static std::vector<LrcLine> parse(const std::string& content);
};

}
