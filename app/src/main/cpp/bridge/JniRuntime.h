#pragma once

#include <jni.h>

namespace monora {

class JniRuntime {
public:
    static void initialize(JavaVM* machine) { machine_ = machine; }

    static JavaVM* machine() { return machine_; }

    static JNIEnv* environment() {
        if (machine_ == nullptr) return nullptr;
        JNIEnv* environment = nullptr;
        jint status = machine_->GetEnv(reinterpret_cast<void**>(&environment), JNI_VERSION_1_6);
        if (status == JNI_OK) return environment;
        if (status == JNI_EDETACHED) {
            machine_->AttachCurrentThread(&environment, nullptr);
            return environment;
        }
        return nullptr;
    }

    static void release(JNIEnv* environment) {
        if (environment == nullptr || machine_ == nullptr) return;
        JNIEnv* current = nullptr;
        if (machine_->GetEnv(reinterpret_cast<void**>(&current), JNI_VERSION_1_6) == JNI_OK) return;
        machine_->DetachCurrentThread();
    }

private:
    static inline JavaVM* machine_ = nullptr;
};

}
