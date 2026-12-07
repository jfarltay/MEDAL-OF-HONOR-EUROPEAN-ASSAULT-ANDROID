package com.matrix.moh;

/**
 * JNI boundary for the future XboxRecomp Android runtime.
 * This currently forwards input state only; it does not execute DEFAULT.XBE.
 */
public final class NativeEngineBridge {
  private static boolean loaded;
  private static boolean initialized;

  static {
    try {
      System.loadLibrary("moh_android_bridge");
      loaded = true;
    } catch (UnsatisfiedLinkError error) {
      loaded = false;
    }
  }

  private NativeEngineBridge() {}

  public static synchronized boolean initialize() {
    if (!loaded) return false;
    initialized = nativeInitialize();
    return initialized;
  }

  public static synchronized void shutdown() {
    if (loaded && initialized) nativeShutdown();
    initialized = false;
  }

  public static void setMove(float x, float y) {
    if (loaded && initialized) nativeSetMove(clamp(x), clamp(y));
  }

  public static void setLook(float x, float y) {
    if (loaded && initialized) nativeSetLook(x, y);
  }

  public static void setButton(String name, boolean pressed) {
    if (loaded && initialized && name != null) nativeSetButton(name, pressed);
  }

  public static String status() {
    if (!loaded) return "Native bridge library could not be loaded.";
    return nativeGetStatus();
  }

  private static float clamp(float value) {
    return Math.max(-1.0f, Math.min(1.0f, value));
  }

  private static native boolean nativeInitialize();
  private static native void nativeShutdown();
  private static native void nativeSetMove(float x, float y);
  private static native void nativeSetLook(float x, float y);
  private static native void nativeSetButton(String name, boolean pressed);
  private static native String nativeGetStatus();
}
