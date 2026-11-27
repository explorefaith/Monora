#include <jni.h>

#include <string>
#include <vector>

#include "lyrics/LrcParser.h"

namespace monora {

namespace {

jclass parsedLineClass(JNIEnv* environment) {
    static jclass cached = nullptr;
    if (cached == nullptr) {
        jclass local = environment->FindClass("com/monora/lyrics/ParsedLrcLine");
        cached = static_cast<jclass>(environment->NewGlobalRef(local));
        environment->DeleteLocalRef(local);
    }
    return cached;
}

jmethodID parsedLineConstructor(JNIEnv* environment) {
    static jmethodID cached = nullptr;
    if (cached == nullptr) {
        cached = environment->GetMethodID(parsedLineClass(environment), "<init>",
                                          "(JLjava/lang/String;)V");
    }
    return cached;
}

}

}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_monora_lyrics_LrcBridge_nativeParseLrc(JNIEnv* env, jobject, jstring content) {
    const char* characters = env->GetStringUTFChars(content, nullptr);
    std::string text(characters != nullptr ? characters : "");
    env->ReleaseStringUTFChars(content, characters);

    std::vector<monora::LrcLine> lines = monora::LrcParser::parse(text);
    jobjectArray result = env->NewObjectArray(static_cast<jsize>(lines.size()), monora::parsedLineClass(env), nullptr);
    for (size_t index = 0; index < lines.size(); ++index) {
        jstring lineText = env->NewStringUTF(lines[index].text.c_str());
        jobject line = env->NewObject(monora::parsedLineClass(env), monora::parsedLineConstructor(env),
                                      static_cast<jlong>(lines[index].timeMs), lineText);
        env->SetObjectArrayElement(result, static_cast<jsize>(index), line);
        env->DeleteLocalRef(lineText);
        env->DeleteLocalRef(line);
    }
    return result;
}
