#pragma once

#include <jni.h>
#include <memory>
#include <vector>
#include <cstring>
#include <cstdlib>

// For compatibility, define simple types
struct cmem_t {
    uint8_t* data;
    int size;
};

struct cmems_t {
    uint8_t* data;
    int* sizes;
    int count;
};

// Convenience macros for JNI
#define JNI_METHOD(return_type, method_name) \
    JNIEXPORT return_type JNICALL Java_com_coinbase_cbmpc_native_CBMPCNative_##method_name

#define JNI_CURVE_METHOD(return_type, method_name) \
    JNIEXPORT return_type JNICALL Java_com_coinbase_cbmpc_native_CurveNative_##method_name

#define JNI_MPC_METHOD(return_type, method_name) \
    JNIEXPORT return_type JNICALL Java_com_coinbase_cbmpc_native_MPCNative_##method_name

#define JNI_ZK_METHOD(return_type, method_name) \
    JNIEXPORT return_type JNICALL Java_com_coinbase_cbmpc_native_ZKNative_##method_name

// Memory management helpers
namespace cbmpc_jni {

// Convert Java byte array to cmem_t
inline cmem_t jbyteArrayToCmem(JNIEnv* env, jbyteArray jarray) {
    if (jarray == nullptr) {
        return {nullptr, 0};
    }

    jsize len = env->GetArrayLength(jarray);
    jbyte* bytes = env->GetByteArrayElements(jarray, nullptr);

    // Allocate and copy data
    auto data = static_cast<uint8_t*>(std::malloc(len));
    std::memcpy(data, bytes, len);

    env->ReleaseByteArrayElements(jarray, bytes, JNI_ABORT);

    return {data, static_cast<int>(len)};
}

// Convert cmem_t to Java byte array
inline jbyteArray cmemToJbyteArray(JNIEnv* env, const cmem_t& cmem) {
    if (cmem.data == nullptr || cmem.size == 0) {
        return nullptr;
    }

    jbyteArray result = env->NewByteArray(cmem.size);
    env->SetByteArrayRegion(result, 0, cmem.size, reinterpret_cast<const jbyte*>(cmem.data));

    // Clean up the native memory
    std::memset(cmem.data, 0, cmem.size);
    std::free(cmem.data);

    return result;
}

// Convert Java byte array list to cmems_t
inline cmems_t jbyteArrayListToCmems(JNIEnv* env, jobjectArray jarray) {
    if (jarray == nullptr) {
        return {nullptr, nullptr, 0};
    }

    jsize count = env->GetArrayLength(jarray);
    if (count == 0) {
        return {nullptr, nullptr, 0};
    }

    // Allocate size array
    auto sizes = static_cast<int*>(std::malloc(count * sizeof(int)));

    // Calculate total size and collect individual sizes
    size_t totalSize = 0;
    for (jsize i = 0; i < count; i++) {
        jbyteArray item = static_cast<jbyteArray>(env->GetObjectArrayElement(jarray, i));
        if (item != nullptr) {
            sizes[i] = env->GetArrayLength(item);
            totalSize += sizes[i];
        } else {
            sizes[i] = 0;
        }
    }

    // Allocate data buffer
    auto data = static_cast<uint8_t*>(std::malloc(totalSize));
    size_t offset = 0;

    // Copy data
    for (jsize i = 0; i < count; i++) {
        if (sizes[i] > 0) {
            jbyteArray item = static_cast<jbyteArray>(env->GetObjectArrayElement(jarray, i));
            jbyte* bytes = env->GetByteArrayElements(item, nullptr);
            std::memcpy(data + offset, bytes, sizes[i]);
            env->ReleaseByteArrayElements(item, bytes, JNI_ABORT);
            offset += sizes[i];
        }
    }

    return {data, sizes, static_cast<int>(count)};
}

// Convert cmems_t to Java byte array list
inline jobjectArray cmemsToJbyteArrayList(JNIEnv* env, const cmems_t& cmems) {
    if (cmems.data == nullptr || cmems.count == 0) {
        return nullptr;
    }

    jclass byteArrayClass = env->FindClass("[B");
    jobjectArray result = env->NewObjectArray(cmems.count, byteArrayClass, nullptr);

    size_t offset = 0;
    for (int i = 0; i < cmems.count; i++) {
        jbyteArray item = env->NewByteArray(cmems.sizes[i]);
        if (cmems.sizes[i] > 0) {
            env->SetByteArrayRegion(item, 0, cmems.sizes[i],
                                  reinterpret_cast<const jbyte*>(cmems.data + offset));
            offset += cmems.sizes[i];
        }
        env->SetObjectArrayElement(result, i, item);
        env->DeleteLocalRef(item);
    }

    // Clean up native memory
    if (cmems.data) {
        std::memset(cmems.data, 0, offset);
        std::free(cmems.data);
    }
    if (cmems.sizes) {
        std::free(cmems.sizes);
    }

    return result;
}

// Exception helper
inline void throwException(JNIEnv* env, const char* className, const char* message) {
    jclass exceptionClass = env->FindClass(className);
    if (exceptionClass != nullptr) {
        env->ThrowNew(exceptionClass, message);
    }
}

} // namespace cbmpc_jni