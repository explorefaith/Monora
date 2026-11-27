#include "lyrics/LrcParser.h"

#include <algorithm>
#include <cctype>

namespace monora {

namespace {

bool parseTimestamp(const std::string& token, long& output) {
    if (token.size() < 5 || token.front() != '[' || token.back() != ']') return false;
    std::string inner = token.substr(1, token.size() - 2);
    size_t colon = inner.find(':');
    if (colon == std::string::npos) return false;
    std::string minutesPart = inner.substr(0, colon);
    std::string secondsPart = inner.substr(colon + 1);
    size_t dot = secondsPart.find('.');
    if (dot == std::string::npos) dot = secondsPart.find(':');
    std::string secondsText = dot == std::string::npos ? secondsPart : secondsPart.substr(0, dot);
    std::string fractionText = dot == std::string::npos ? "0" : secondsPart.substr(dot + 1);
    for (char character : minutesPart) {
        if (!std::isdigit(static_cast<unsigned char>(character))) return false;
    }
    for (char character : secondsText) {
        if (!std::isdigit(static_cast<unsigned char>(character))) return false;
    }
    for (char character : fractionText) {
        if (!std::isdigit(static_cast<unsigned char>(character))) return false;
    }
    int minutes = std::stoi(minutesPart);
    int seconds = std::stoi(secondsText);
    long fraction = 0;
    if (fractionText.size() == 1) fraction = std::stol(fractionText) * 100;
    else if (fractionText.size() == 2) fraction = std::stol(fractionText) * 10;
    else fraction = std::stol(fractionText.substr(0, 3));
    output = minutes * 60000L + seconds * 1000L + fraction;
    return true;
}

bool isMetadataKey(const std::string& inner) {
    static const char* keys[] = {"ti:", "ar:", "al:", "by:", "re:", "ve:", "offset:", "length:", "tool:"};
    for (const char* key : keys) {
        if (inner.rfind(key, 0) == 0) return true;
    }
    return false;
}

}

std::vector<LrcLine> LrcParser::parse(const std::string& content) {
    long offsetMs = 0;
    std::vector<LrcLine> lines;
    size_t cursor = 0;

    while (cursor < content.size()) {
        size_t lineEnd = content.find('\n', cursor);
        if (lineEnd == std::string::npos) lineEnd = content.size();
        std::string line = content.substr(cursor, lineEnd - cursor);
        cursor = lineEnd + 1;
        if (!line.empty() && line.back() == '\r') line.pop_back();

        std::vector<long> timestamps;
        std::string text;
        size_t position = 0;
        bool metadataLine = false;

        while (position < line.size() && line[position] == '[') {
            size_t closing = line.find(']', position);
            if (closing == std::string::npos) break;
            std::string inner = line.substr(position + 1, closing - position - 1);
            if (inner.rfind("offset:", 0) == 0) {
                try {
                    offsetMs = -std::stol(inner.substr(7));
                } catch (...) {
                    offsetMs = 0;
                }
            } else if (isMetadataKey(inner)) {
                metadataLine = true;
            } else {
                long stamp = 0;
                if (parseTimestamp("[" + inner + "]", stamp)) {
                    timestamps.push_back(stamp);
                } else {
                    metadataLine = true;
                }
            }
            position = closing + 1;
        }

        if (metadataLine) continue;
        text = line.substr(position);
        std::string trimmed;
        for (char character : text) {
            if (!std::isspace(static_cast<unsigned char>(character)) || !trimmed.empty()) trimmed.push_back(character);
        }
        while (!trimmed.empty() && std::isspace(static_cast<unsigned char>(trimmed.back()))) trimmed.pop_back();
        for (long stamp : timestamps) {
            lines.push_back({stamp + offsetMs, trimmed});
        }
    }

    std::sort(lines.begin(), lines.end(),
              [](const LrcLine& left, const LrcLine& right) { return left.timeMs < right.timeMs; });
    return lines;
}

}
