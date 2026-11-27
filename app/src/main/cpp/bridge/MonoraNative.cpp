#include <jni.h>

#include <android/log.h>
#include <memory>
#include <string>
#include <vector>

#include "bridge/JniRuntime.h"
#include "engine/PlayerEngine.h"
#include "support/Track.h"

namespace monora {

namespace {

PlayerEngine& sharedEngine() {
    static PlayerEngine engine;
    return engine;
}

jobject listenerReference = nullptr;
jmethodID methodTrackStarted = nullptr;
jmethodID methodQueueEnded = nullptr;
jmethodID methodError = nullptr;

void emitTrackStarted(int index) {
    JNIEnv* environment = JniRuntime::environment();
    if (environment == nullptr || listenerReference == nullptr) return;
    environment->CallVoidMethod(listenerReference, methodTrackStarted, index);
    JniRuntime::release(environment);
}

void emitQueueEnded() {
    JNIEnv* environment = JniRuntime::environment();
    if (environment == nullptr || listenerReference == nullptr) return;
    environment->CallVoidMethod(listenerReference, methodQueueEnded);
    JniRuntime::release(environment);
}

void emitError(const std::string& message) {
    JNIEnv* environment = JniRuntime::environment();
    if (environment == nullptr || listenerReference == nullptr) return;
    jstring text = environment->NewStringUTF(message.c_str());
    environment->CallVoidMethod(listenerReference, methodError, text);
    environment->DeleteLocalRef(text);
    JniRuntime::release(environment);
}

std::vector<Track> readTracks(JNIEnv* environment,
                              jobjectArray paths,
                              jobjectArray titles,
                              jobjectArray artists,
                              jobjectArray albums,
                              jlongArray durations) {
    jsize count = environment->GetArrayLength(paths);
    std::vector<Track> tracks;
    tracks.reserve(static_cast<size_t>(count));
    jlong* durationValues = environment->GetLongArrayElements(durations, nullptr);
    for (jsize index = 0; index < count; ++index) {
        auto readString = [environment](jobjectArray array, jsize position) {
            jstring value = static_cast<jstring>(environment->GetObjectArrayElement(array, position));
            if (value == nullptr) return std::string();
            const char* characters = environment->GetStringUTFChars(value, nullptr);
            std::string result(characters != nullptr ? characters : "");
            environment->ReleaseStringUTFChars(value, characters);
            environment->DeleteLocalRef(value);
            return result;
        };
        Track track;
        track.path = readString(paths, index);
        track.title = readString(titles, index);
        track.artist = readString(artists, index);
        track.album = readString(albums, index);
        track.durationMs = durationValues[index];
        if (track.title.empty()) track.title = track.path;
        if (track.artist.empty()) track.artist = "Unknown Artist";
        if (track.album.empty()) track.album = "Unknown Album";
        tracks.push_back(std::move(track));
    }
    environment->ReleaseLongArrayElements(durations, durationValues, JNI_ABORT);
    return tracks;
}

EngineListener makeEngineListener() {
    EngineListener listener;
    listener.onTrackStarted = [](int index) { emitTrackStarted(index); };
    listener.onQueueEnded = []() { emitQueueEnded(); };
    listener.onError = [](std::string message) { emitError(message); };
    return listener;
}

}

}

extern "C" JNIEXPORT jint JNICALL
JNI_OnLoad(JavaVM* machine, void*) {
    monora::JniRuntime::initialize(machine);
    return JNI_VERSION_1_6;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_monora_audio_MonoraEngine_nativeEngineVersion(JNIEnv* env, jobject) {
    return env->NewStringUTF("MONORA NATIVE 1.0.0");
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetListener(JNIEnv* env, jobject, jobject listener) {
    if (monora::listenerReference != nullptr) {
        env->DeleteGlobalRef(monora::listenerReference);
        monora::listenerReference = nullptr;
    }
    if (listener == nullptr) return;
    monora::listenerReference = env->NewGlobalRef(listener);
    jclass listenerClass = env->GetObjectClass(listener);
    monora::methodTrackStarted = env->GetMethodID(listenerClass, "onTrackStarted", "(I)V");
    monora::methodQueueEnded = env->GetMethodID(listenerClass, "onQueueEnded", "()V");
    monora::methodError = env->GetMethodID(listenerClass, "onError", "(Ljava/lang/String;)V");
    env->DeleteLocalRef(listenerClass);
    monora::sharedEngine().setListener(monora::makeEngineListener());
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativePrepare(JNIEnv* env,
                                                 jobject,
                                                 jobjectArray paths,
                                                 jobjectArray titles,
                                                 jobjectArray artists,
                                                 jobjectArray albums,
                                                 jlongArray durations,
                                                 jobjectArray thumbnails,
                                                 jint startIndex) {
    (void)thumbnails;
    std::vector<monora::Track> tracks = monora::readTracks(env, paths, titles, artists, albums, durations);
    monora::sharedEngine().prepare(std::move(tracks), startIndex);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_monora_audio_MonoraEngine_nativePlay(JNIEnv*, jobject) {
    monora::sharedEngine().play();
    return monora::sharedEngine().isPlaying();
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativePause(JNIEnv*, jobject) {
    monora::sharedEngine().pause();
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeStop(JNIEnv*, jobject) {
    monora::sharedEngine().stop();
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSeek(JNIEnv*, jobject, jlong positionMs) {
    monora::sharedEngine().seek(positionMs);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSkipNext(JNIEnv*, jobject) {
    monora::sharedEngine().skipNext();
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSkipPrevious(JNIEnv*, jobject) {
    monora::sharedEngine().skipPrevious();
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_monora_audio_MonoraEngine_nativePositionMs(JNIEnv*, jobject) {
    return monora::sharedEngine().positionMs();
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_monora_audio_MonoraEngine_nativeDurationMs(JNIEnv*, jobject) {
    return monora::sharedEngine().durationMs();
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_monora_audio_MonoraEngine_nativeIsPlaying(JNIEnv*, jobject) {
    return monora::sharedEngine().isPlaying();
}

extern "C" JNIEXPORT jint JNICALL
Java_com_monora_audio_MonoraEngine_nativeCurrentTrackIndex(JNIEnv*, jobject) {
    return monora::sharedEngine().currentTrackIndex();
}

extern "C" JNIEXPORT jint JNICALL
Java_com_monora_audio_MonoraEngine_nativeQueueSize(JNIEnv*, jobject) {
    return monora::sharedEngine().queueSize();
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetShuffle(JNIEnv*, jobject, jboolean enabled) {
    monora::sharedEngine().setShuffle(enabled);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetRepeatMode(JNIEnv*, jobject, jint mode) {
    monora::sharedEngine().setRepeatMode(mode);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetVolume(JNIEnv*, jobject, jfloat volume) {
    monora::sharedEngine().setVolume(volume);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetEqualizerBand(JNIEnv*, jobject, jint band, jfloat gainDb) {
    monora::sharedEngine().setEqualizerBand(band, gainDb);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativeSetEqualizerEnabled(JNIEnv*, jobject, jboolean enabled) {
    monora::sharedEngine().setEqualizerEnabled(enabled);
}

extern "C" JNIEXPORT void JNICALL
Java_com_monora_audio_MonoraEngine_nativePlayTestTone(JNIEnv*, jobject) {
    monora::sharedEngine().playTestTone();
}
