#include <jni.h>

#include <string>
#include <vector>

#include "library/Scanner.h"

namespace monora {

namespace {

jclass scannedTrackClass(JNIEnv* environment) {
    static jclass cached = nullptr;
    if (cached == nullptr) {
        jclass local = environment->FindClass("com/monora/library/ScannedTrack");
        cached = static_cast<jclass>(environment->NewGlobalRef(local));
        environment->DeleteLocalRef(local);
    }
    return cached;
}

jmethodID scannedTrackConstructor(JNIEnv* environment) {
    static jmethodID cached = nullptr;
    if (cached == nullptr) {
        cached = environment->GetMethodID(scannedTrackClass(environment), "<init>",
                                          "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;J)V");
    }
    return cached;
}

jobject buildScannedTrack(JNIEnv* environment, const Track& track) {
    jstring path = environment->NewStringUTF(track.path.c_str());
    jstring title = environment->NewStringUTF(track.title.c_str());
    jstring artist = environment->NewStringUTF(track.artist.c_str());
    jstring album = environment->NewStringUTF(track.album.c_str());
    jobject result = environment->NewObject(scannedTrackClass(environment), scannedTrackConstructor(environment),
                                            path, title, artist, album, static_cast<jlong>(track.durationMs));
    environment->DeleteLocalRef(path);
    environment->DeleteLocalRef(title);
    environment->DeleteLocalRef(artist);
    environment->DeleteLocalRef(album);
    return result;
}

std::string readPath(JNIEnv* environment, jstring path) {
    const char* characters = environment->GetStringUTFChars(path, nullptr);
    std::string value(characters != nullptr ? characters : "");
    environment->ReleaseStringUTFChars(path, characters);
    return value;
}

}

}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_monora_library_ScannerBridge_nativeListDirectories(JNIEnv* env, jobject, jstring path) {
    std::string root = monora::readPath(env, path);
    std::vector<std::string> directories;
    monora::Scanner::listSubdirectories(root, directories);

    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray result = env->NewObjectArray(static_cast<jsize>(directories.size()), stringClass, nullptr);
    for (size_t index = 0; index < directories.size(); ++index) {
        env->SetObjectArrayElement(result, static_cast<jsize>(index), env->NewStringUTF(directories[index].c_str()));
    }
    env->DeleteLocalRef(stringClass);
    return result;
}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_monora_library_ScannerBridge_nativeListTracks(JNIEnv* env, jobject, jstring path) {
    std::string root = monora::readPath(env, path);
    std::vector<monora::Track> tracks;
    monora::Scanner::listAudioTracks(root, tracks);

    jobjectArray result = env->NewObjectArray(static_cast<jsize>(tracks.size()),
                                              monora::scannedTrackClass(env), nullptr);
    for (size_t index = 0; index < tracks.size(); ++index) {
        env->SetObjectArrayElement(result, static_cast<jsize>(index), monora::buildScannedTrack(env, tracks[index]));
    }
    return result;
}
