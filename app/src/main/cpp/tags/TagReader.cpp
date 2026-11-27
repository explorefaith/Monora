#include "tags/TagReader.h"

#include <taglib/fileref.h>
#include <taglib/tag.h>
#include <taglib/audioproperties.h>
#include <taglib/toolkit/tpropertymap.h>
#include <taglib/flac/flacfile.h>
#include <taglib/flac/flacpicture.h>
#include <taglib/mpeg/mpegfile.h>
#include <taglib/mpeg/id3v2/id3v2tag.h>
#include <taglib/mpeg/id3v2/frames/attachedpictureframe.h>
#include <taglib/mp4/mp4file.h>
#include <taglib/riff/wav/wavproperties.h>
#include <taglib/ogg/xiphcomment.h>

namespace monora {

namespace {

void fillCommonTags(const TagLib::FileRef& file, AudioTags& tags) {
    if (file.tag() != nullptr) {
        tags.title = file.tag()->title().toCString(true);
        tags.artist = file.tag()->artist().toCString(true);
        tags.album = file.tag()->album().toCString(true);
        tags.genre = file.tag()->genre().toCString(true);
        tags.trackNumber = static_cast<int>(file.tag()->track());
        tags.year = static_cast<int>(file.tag()->year());
    }
    if (file.audioProperties() != nullptr) {
        const TagLib::AudioProperties* properties = file.audioProperties();
        tags.durationMs = static_cast<long>(properties->lengthInMilliseconds());
        tags.sampleRate = properties->sampleRate();
        tags.channels = properties->channels();
        tags.bitrateKbps = properties->bitrate();
        const auto* flac = dynamic_cast<const TagLib::FLAC::Properties*>(properties);
        if (flac != nullptr) tags.bitDepth = flac->bitsPerSample();
        const auto* wav = dynamic_cast<const TagLib::RIFF::WAV::Properties*>(properties);
        if (wav != nullptr) tags.bitDepth = wav->bitsPerSample();
    }
}

std::vector<uint8_t> id3Artwork(TagLib::MPEG::File& file) {
    if (file.ID3v2Tag() == nullptr) return {};
    const TagLib::ID3v2::FrameList& frames = file.ID3v2Tag()->frameList("APIC");
    for (const auto& frame : frames) {
        const auto* picture = dynamic_cast<const TagLib::ID3v2::AttachedPictureFrame*>(frame);
        if (picture == nullptr) continue;
        if (picture->type() != TagLib::ID3v2::AttachedPictureFrame::FrontCover &&
            picture->type() != TagLib::ID3v2::AttachedPictureFrame::Other) continue;
        const TagLib::ByteVector& data = picture->picture();
        return {data.begin(), data.end()};
    }
    return {};
}

std::vector<uint8_t> flacArtwork(TagLib::FLAC::File& file) {
    for (const auto* picture : file.pictureList()) {
        if (picture->type() == TagLib::FLAC::Picture::FrontCover ||
            picture->type() == TagLib::FLAC::Picture::Other) {
            const TagLib::ByteVector& data = picture->data();
            return {data.begin(), data.end()};
        }
    }
    return {};
}

std::vector<uint8_t> mp4Artwork(TagLib::MP4::File& file) {
    if (file.tag() == nullptr) return {};
    TagLib::MP4::Item cover = file.tag()->item("covr");
    TagLib::MP4::CoverArtList covers = cover.toCoverArtList();
    for (const auto& art : covers) {
        const TagLib::ByteVector data = art.data();
        return {data.begin(), data.end()};
    }
    return {};
}

}

bool TagReader::read(const std::string& path, AudioTags& tags) {
    TagLib::FileRef file(path.c_str(), true, TagLib::AudioProperties::Fast);
    if (file.isNull()) return false;
    fillCommonTags(file, tags);
    if (tags.title.empty()) {
        size_t separator = path.find_last_of('/');
        tags.title = path.substr(separator + 1);
    }
    return true;
}

std::vector<uint8_t> TagReader::extractArtwork(const std::string& path) {
    TagLib::FileRef file(path.c_str(), true, TagLib::AudioProperties::Fast);
    if (file.isNull()) return {};
    if (auto* mpeg = dynamic_cast<TagLib::MPEG::File*>(file.file())) {
        std::vector<uint8_t> artwork = id3Artwork(*mpeg);
        if (!artwork.empty()) return artwork;
    }
    if (auto* flac = dynamic_cast<TagLib::FLAC::File*>(file.file())) {
        std::vector<uint8_t> artwork = flacArtwork(*flac);
        if (!artwork.empty()) return artwork;
    }
    if (auto* mp4 = dynamic_cast<TagLib::MP4::File*>(file.file())) {
        std::vector<uint8_t> artwork = mp4Artwork(*mp4);
        if (!artwork.empty()) return artwork;
    }
    if (auto* vorbisTag = dynamic_cast<TagLib::Ogg::XiphComment*>(file.file()->tag())) {
        for (const auto* picture : vorbisTag->pictureList()) {
            const TagLib::ByteVector& data = picture->data();
            return {data.begin(), data.end()};
        }
    }
    return {};
}

}
