#include <jni.h>

#include <string>
#include <vector>

#include "tags/TagReader.h"

namespace monora {

namespace {

jstring toJString(JNIEnv* environment, const std::string& value) {
    return environment->NewStringUTF(value.c_str());
}

}

}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_monora_audio_TagBridge_nativeReadTagTexts(JNIEnv* env, jobject, jstring path) {
    const char* characters = env->GetStringUTFChars(path, nullptr);
    std::string filePath(characters != nullptr ? characters : "");
    env->ReleaseStringUTFChars(path, characters);

    monora::AudioTags tags;
    monora::TagReader::read(filePath, tags);

    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray result = env->NewObjectArray(4, stringClass, nullptr);
    env->SetObjectArrayElement(result, 0, monora::toJString(env, tags.title));
    env->SetObjectArrayElement(result, 1, monora::toJString(env, tags.artist));
    env->SetObjectArrayElement(result, 2, monora::toJString(env, tags.album));
    env->SetObjectArrayElement(result, 3, monora::toJString(env, tags.genre));
    env->DeleteLocalRef(stringClass);
    return result;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_monora_audio_TagBridge_nativeReadTagStats(JNIEnv* env, jobject, jstring path) {
    const char* characters = env->GetStringUTFChars(path, nullptr);
    std::string filePath(characters != nullptr ? characters : "");
    env->ReleaseStringUTFChars(path, characters);

    monora::AudioTags tags;
    monora::TagReader::read(filePath, tags);

    jint stats[7] = {
        static_cast<jint>(tags.durationMs),
        tags.sampleRate,
        tags.bitDepth,
        tags.channels,
        tags.bitrateKbps,
        tags.trackNumber,
        tags.year
    };
    jintArray result = env->NewIntArray(7);
    env->SetIntArrayRegion(result, 0, 7, stats);
    return result;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_monora_audio_TagBridge_nativeExtractArtwork(JNIEnv* env, jobject, jstring path) {
    const char* characters = env->GetStringUTFChars(path, nullptr);
    std::string filePath(characters != nullptr ? characters : "");
    env->ReleaseStringUTFChars(path, characters);

    std::vector<uint8_t> artwork = monora::TagReader::extractArtwork(filePath);
    if (artwork.empty()) return nullptr;

    jbyteArray result = env->NewByteArray(static_cast<jsize>(artwork.size()));
    env->SetByteArrayRegion(result, 0, static_cast<jsize>(artwork.size()),
                            reinterpret_cast<const jbyte*>(artwork.data()));
    return result;
}
