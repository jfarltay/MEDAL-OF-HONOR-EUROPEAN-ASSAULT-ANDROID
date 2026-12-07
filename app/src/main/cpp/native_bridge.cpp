#include <jni.h>
#include <android/log.h>
#include <array>
#include <atomic>
#include <mutex>
#include <string>

namespace {
constexpr const char* TAG = "MOH-Android";
std::mutex stateMutex;
bool initialized = false;
float moveX = 0.0f, moveY = 0.0f;
float lookX = 0.0f, lookY = 0.0f;
std::array<bool, 6> buttons{{false, false, false, false, false, false}};
const char* buttonNames[] = {"FIRE", "AIM", "JUMP", "CROUCH", "SPRINT", "USE"};
int buttonIndex(const char* name) {
  for (int i = 0; i < 6; ++i) if (std::string(name) == buttonNames[i]) return i;
  return -1;
}
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeInitialize(JNIEnv*, jclass) {
  std::lock_guard<std::mutex> lock(stateMutex);
  initialized = true;
  moveX = moveY = lookX = lookY = 0.0f;
  buttons.fill(false);
  __android_log_print(ANDROID_LOG_INFO, TAG, "Native input host initialized; game engine is not linked");
  return JNI_TRUE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeShutdown(JNIEnv*, jclass) {
  std::lock_guard<std::mutex> lock(stateMutex);
  initialized = false;
  moveX = moveY = lookX = lookY = 0.0f;
  buttons.fill(false);
}

extern "C" JNIEXPORT void JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeSetMove(JNIEnv*, jclass, jfloat x, jfloat y) {
  std::lock_guard<std::mutex> lock(stateMutex);
  if (initialized) { moveX = x; moveY = y; }
}

extern "C" JNIEXPORT void JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeSetLook(JNIEnv*, jclass, jfloat x, jfloat y) {
  std::lock_guard<std::mutex> lock(stateMutex);
  if (initialized) { lookX = x; lookY = y; }
}

extern "C" JNIEXPORT void JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeSetButton(JNIEnv* env, jclass, jstring name, jboolean pressed) {
  if (!name) return;
  const char* chars = env->GetStringUTFChars(name, nullptr);
  if (!chars) return;
  const int index = buttonIndex(chars);
  env->ReleaseStringUTFChars(name, chars);
  if (index < 0) return;
  std::lock_guard<std::mutex> lock(stateMutex);
  if (initialized) buttons[static_cast<size_t>(index)] = pressed == JNI_TRUE;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_matrix_moh_NativeEngineBridge_nativeGetStatus(JNIEnv* env, jclass) {
  std::lock_guard<std::mutex> lock(stateMutex);
  const char* status = initialized
      ? "Native input host ready. XboxRecomp game engine and renderer are not linked."
      : "Native input host is not initialized.";
  return env->NewStringUTF(status);
}
