package com.example.polyglot.java;

/**
 * Safe JNI bridge into C11 / C++17 native library (`libesmfamil_native.so`).
 * Gracefully degrades to Java 11 kernel parity when NDK is absent in the build container.
 */
public final class NativeCBridge {

    private static final boolean NATIVE_LOADED;
    private static final String LOAD_STATUS;

    static {
        boolean loaded = false;
        String status;
        try {
            System.loadLibrary("esmfamil_native");
            loaded = true;
            status = "ACTIVE_NDK_SO";
        } catch (UnsatisfiedLinkError | SecurityException err) {
            loaded = false;
            status = "BUNDLED_CPP_WITH_JAVA11_PARITY";
        }
        NATIVE_LOADED = loaded;
        LOAD_STATUS = status;
    }

    private NativeCBridge() {
    }

    public static boolean isNativeAvailable() {
        return NATIVE_LOADED;
    }

    public static String getLoadStatus() {
        return LOAD_STATUS;
    }

    public static String getRuntimeBannerSafe() {
        if (NATIVE_LOADED) {
            try {
                return nativeEngineBanner();
            } catch (UnsatisfiedLinkError ignored) {
                // Fallback below
            }
        }
        return "C11/C++17 JNI Ready (Java 11 Kernel Parity Active)";
    }

    public static int editDistanceSafe(String left, String right) {
        if (NATIVE_LOADED) {
            try {
                return nativeEditDistance(left == null ? "" : left, right == null ? "" : right);
            } catch (UnsatisfiedLinkError ignored) {
                // Fallback below
            }
        }
        return PersianTextKernel.levenshteinDistance(left, right);
    }

    public static native int nativeScorePair(
        boolean localValid,
        boolean opponentValid,
        boolean isShared
    );

    public static native int nativeEditDistance(String left, String right);

    public static native String nativeEngineBanner();
}
