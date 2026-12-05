#include <jni.h>
#include <math.h>
#include <stdint.h>

static volatile float g_move_x, g_move_y, g_look_x, g_look_y;
static volatile float g_gyro_x, g_gyro_y, g_gyro_z;
static volatile uint8_t g_actions[17];

static float clamp_axis(float value) {
    if (value < -1.0f) return -1.0f;
    if (value > 1.0f) return 1.0f;
    return value;
}

JNIEXPORT void JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeSetAxes(
        JNIEnv *env, jclass cls, jfloat moveX, jfloat moveY,
        jfloat lookX, jfloat lookY) {
    (void)env; (void)cls;
    g_move_x = clamp_axis(moveX);
    g_move_y = clamp_axis(moveY);
    g_look_x = clamp_axis(lookX);
    g_look_y = clamp_axis(lookY);
}

JNIEXPORT void JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeSetGyro(
        JNIEnv *env, jclass cls, jfloat x, jfloat y, jfloat z) {
    (void)env; (void)cls;
    g_gyro_x = x; g_gyro_y = y; g_gyro_z = z;
}

JNIEXPORT void JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeSetAction(
        JNIEnv *env, jclass cls, jint action, jboolean pressed) {
    (void)env; (void)cls;
    if (action >= 1 && action <= 16)
        g_actions[action] = pressed ? 1 : 0;
}

JNIEXPORT jfloatArray JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeGetInputSnapshot(
        JNIEnv *env, jclass cls) {
    (void)cls;
    jfloat values[23] = {
        g_move_x, g_move_y, g_look_x, g_look_y,
        g_gyro_x, g_gyro_y, g_gyro_z,
        (jfloat)g_actions[1], (jfloat)g_actions[2],
        (jfloat)g_actions[3], (jfloat)g_actions[4],
        (jfloat)g_actions[5], (jfloat)g_actions[6],
        (jfloat)g_actions[7], (jfloat)g_actions[8],
        (jfloat)g_actions[9], (jfloat)g_actions[10],
        (jfloat)g_actions[11], (jfloat)g_actions[12],
        (jfloat)g_actions[13], (jfloat)g_actions[14],
        (jfloat)g_actions[15], (jfloat)g_actions[16]
    };
    jfloatArray result = (*env)->NewFloatArray(env, 23);
    if (result != 0) (*env)->SetFloatArrayRegion(env, result, 0, 23, values);
    return result;
}

JNIEXPORT jstring JNICALL
Java_com_matrix_mohandroid_MainActivity_nativeGetStatus(JNIEnv *env, jclass cls) {
    (void)cls;
    return (*env)->NewStringUTF(env,
        "ARM64 native input bridge ready; original game runtime not linked.");
}
