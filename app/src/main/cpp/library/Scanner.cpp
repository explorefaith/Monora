#include "library/Scanner.h"

#include <dirent.h>
#include <sys/stat.h>

#include <algorithm>
#include <cctype>
#include <cstring>

#include "tags/TagReader.h"

namespace monora {

namespace {

std::string lowercased(std::string value) {
    std::transform(value.begin(), value.end(), value.begin(),
                   [](unsigned char character) { return static_cast<char>(std::tolower(character)); });
    return value;
}

bool isDirectory(const std::string& path) {
    struct stat info {};
    return stat(path.c_str(), &info) == 0 && S_ISDIR(info.st_mode);
}

bool isRegularFile(const std::string& path) {
    struct stat info {};
    return stat(path.c_str(), &info) == 0 && S_ISREG(info.st_mode);
}

}

bool Scanner::isAudioFile(const std::string& name) {
    static const char* extensions[] = {".mp3", ".flac", ".wav", ".m4a", ".aac", ".ogg", ".opus"};
    std::string lowered = lowercased(name);
    for (const char* extension : extensions) {
        if (lowered.size() > strlen(extension) &&
            lowered.compare(lowered.size() - strlen(extension), strlen(extension), extension) == 0) {
            return true;
        }
    }
    return false;
}

bool Scanner::listSubdirectories(const std::string& root, std::vector<std::string>& output) {
    DIR* directory = opendir(root.c_str());
    if (directory == nullptr) return false;
    while (dirent* entry = readdir(directory)) {
        std::string name = entry->d_name;
        if (name == "." || name == "..") continue;
        std::string full = root + "/" + name;
        if (isDirectory(full)) {
            output.push_back(full);
        }
    }
    closedir(directory);
    std::sort(output.begin(), output.end());
    return true;
}

void Scanner::listAudioTracks(const std::string& root, std::vector<Track>& output) {
    DIR* directory = opendir(root.c_str());
    if (directory == nullptr) return;
    while (dirent* entry = readdir(directory)) {
        std::string name = entry->d_name;
        if (name == "." || name == "..") continue;
        std::string full = root + "/" + name;
        if (!isRegularFile(full) || !isAudioFile(name)) continue;
        Track track;
        track.path = full;
        AudioTags tags;
        if (TagReader::read(full, tags)) {
            track.title = tags.title.empty() ? name : tags.title;
            track.artist = tags.artist.empty() ? "Unknown Artist" : tags.artist;
            track.album = tags.album.empty() ? "Unknown Album" : tags.album;
            track.durationMs = tags.durationMs;
        } else {
            track.title = name;
            track.artist = "Unknown Artist";
            track.album = "Unknown Album";
        }
        output.push_back(std::move(track));
    }
    closedir(directory);
    std::sort(output.begin(), output.end(),
              [](const Track& left, const Track& right) { return left.title < right.title; });
}

}
