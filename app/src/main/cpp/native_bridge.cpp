#include <jni.h>
#include <android/log.h>
#define LOG_TAG "MOH-Android"
extern "C" JNIEXPORT jstring JNICALL Java_com_matrix_moh_MainActivity_nativeEngineStatus(JNIEnv* env, jobject) {
  return env->NewStringUTF("Engine not integrated: generated XboxRecomp game code and Android renderer/audio backend are still required.");
}
