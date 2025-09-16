#include "cbmpc_jni.h"

// Core native methods implementation
extern "C" {

// Memory management
JNI_METHOD(jlong, allocateMemory)(JNIEnv* env, jobject, jint size) {
    return reinterpret_cast<jlong>(std::malloc(size));
}

JNI_METHOD(void, freeMemory)(JNIEnv* env, jobject, jlong ptr) {
    std::free(reinterpret_cast<void*>(ptr));
}

JNI_METHOD(void, copyMemory)(JNIEnv* env, jobject, jbyteArray src, jlong dst, jint size) {
    if (src == nullptr) return;

    jbyte* bytes = env->GetByteArrayElements(src, nullptr);
    std::memcpy(reinterpret_cast<void*>(dst), bytes, size);
    env->ReleaseByteArrayElements(src, bytes, JNI_ABORT);
}

JNI_METHOD(jbyteArray, readMemory)(JNIEnv* env, jobject, jlong ptr, jint size) {
    if (ptr == 0 || size <= 0) return nullptr;

    jbyteArray result = env->NewByteArray(size);
    env->SetByteArrayRegion(result, 0, size, reinterpret_cast<const jbyte*>(ptr));
    return result;
}

// Job management - placeholder implementations
// In a complete implementation, these would interface with the actual CB-MPC library

JNI_METHOD(jlong, createJob2P)(JNIEnv* env, jobject, jint partyIndex, jobjectArray partyNames) {
    // Placeholder: would create actual Job2P instance
    return 1; // Mock reference
}

JNI_METHOD(void, freeJob2P)(JNIEnv* env, jobject, jlong jobRef) {
    // Placeholder: would free actual Job2P instance
}

JNI_METHOD(void, setJobMessenger)(JNIEnv* env, jobject, jlong jobRef, jlong messengerRef) {
    // Placeholder: would set messenger on job
}

JNI_METHOD(jlong, createJobMP)(JNIEnv* env, jobject, jint partyIndex, jobjectArray partyNames) {
    // Placeholder: would create actual JobMP instance
    return 1; // Mock reference
}

JNI_METHOD(void, freeJobMP)(JNIEnv* env, jobject, jlong jobRef) {
    // Placeholder: would free actual JobMP instance
}

JNI_METHOD(void, setJobMPMessenger)(JNIEnv* env, jobject, jlong jobRef, jlong messengerRef) {
    // Placeholder: would set messenger on multi-party job
}

// Error handling
JNI_METHOD(jstring, getLastErrorMessage)(JNIEnv* env, jobject) {
    // Placeholder: would return actual last error message
    return env->NewStringUTF("No error");
}

JNI_METHOD(void, clearLastError)(JNIEnv* env, jobject) {
    // Placeholder: would clear error state
}

} // extern "C"