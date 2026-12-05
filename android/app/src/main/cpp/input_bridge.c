#include <jni.h>
#include <math.h>
#include <stdint.h>
#include <string.h>

static volatile float g_move_x, g_move_y, g_look_x, g_look_y;
static volatile float g_gyro_x, g_gyro_y, g_gyro_z;

JNIEXPORT void JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeSetAxes(
        JNIEnv *env, jclass cls, jfloat moveX, jfloat moveY,
        jfloat lookX, jfloat lookY) {
    (void)env; (void)cls;
    g_move_x = fmaxf(-1.0f, fminf(1.0f, moveX));
    g_move_y = fmaxf(-1.0f, fminf(1.0f, moveY));
    g_look_x = fmaxf(-1.0f, fminf(1.0f, lookX));
    g_look_y = fmaxf(-1.0f, fminf(1.0f, lookY));
}

JNIEXPORT void JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeSetGyro(
        JNIEnv *env, jclass cls, jfloat x, jfloat y, jfloat z) {
    (void)env; (void)cls;
    g_gyro_x = x; g_gyro_y = y; g_gyro_z = z;
}

JNIEXPORT jstring JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeGetStatus(JNIEnv *env, jclass cls) {
    (void)cls;
    return (*env)->NewStringUTF(env,
        "Touch and gyro bridge loaded; game runtime is not connected.");
}
