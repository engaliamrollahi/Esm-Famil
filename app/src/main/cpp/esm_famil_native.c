#include <jni.h>
#include "esm_famil_core.hpp"

JNIEXPORT jint JNICALL
Java_com_example_polyglot_java_NativeCBridge_nativeScorePair(
    JNIEnv* env,
    jclass clazz,
    jboolean localValid,
    jboolean opponentValid,
    jboolean isShared
) {
    (void)env;
    (void)clazz;
    return (jint)esmfamil_c_score_pair_packed(
        localValid == JNI_TRUE ? 1 : 0,
        opponentValid == JNI_TRUE ? 1 : 0,
        isShared == JNI_TRUE ? 1 : 0
    );
}

JNIEXPORT jint JNICALL
Java_com_example_polyglot_java_NativeCBridge_nativeEditDistance(
    JNIEnv* env,
    jclass clazz,
    jstring left,
    jstring right
) {
    (void)clazz;
    const char* leftChars = left ? (*env)->GetStringUTFChars(env, left, NULL) : "";
    const char* rightChars = right ? (*env)->GetStringUTFChars(env, right, NULL) : "";

    jint distance = (jint)esmfamil_c_edit_distance(leftChars, rightChars);

    if (left && leftChars) {
        (*env)->ReleaseStringUTFChars(env, left, leftChars);
    }
    if (right && rightChars) {
        (*env)->ReleaseStringUTFChars(env, right, rightChars);
    }
    return distance;
}

JNIEXPORT jstring JNICALL
Java_com_example_polyglot_java_NativeCBridge_nativeEngineBanner(
    JNIEnv* env,
    jclass clazz
) {
    (void)clazz;
    return (*env)->NewStringUTF(env, esmfamil_c_engine_banner());
}
