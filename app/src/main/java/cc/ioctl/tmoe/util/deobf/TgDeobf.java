package cc.ioctl.tmoe.util.deobf;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import cc.ioctl.tmoe.util.Log;
import cc.ioctl.tmoe.util.Utils;

/**
 * Resolves original (pre-obfuscation) Telegram member names to their renamed forms
 * in R8-obfuscated official builds.
 *
 * Since Telegram 12.10.2 the official release builds no longer use -dontobfuscate,
 * so every class/member that is not covered by a keep rule gets renamed. This
 * resolver restores the mapping for the members TMoe touches.
 *
 * Lookup order:
 * 1. identity (for unobfuscated / third-party builds);
 * 2. an embedded map for a known host versionCode;
 * 3. identity fallback with a one-shot warning (the caller then fails gracefully).
 */
public final class TgDeobf {
    private static final String TAG = "TgDeobf";

    public static final int KNOWN_VERSION_CODE = 74079; // Telegram 13.4.4 (org.telegram.messenger.web)

    private static volatile boolean sInitialized = false;
    private static volatile boolean sObfuscated = false;
    private static volatile int sStrategy = 0; // 0=identity, 1=embedded map
    private static volatile Map<String, String> sClassMap = Collections.emptyMap();
    private static volatile Map<String, String> sMethodMap = Collections.emptyMap();
    private static volatile Map<String, String> sFieldMap = Collections.emptyMap();
    private static boolean sWarnedUnknownVersion = false;

    private TgDeobf() {
    }

    public static synchronized void init(ClassLoader rawHostLoader) {
        if (sInitialized) {
            return;
        }
        sInitialized = true;
        try {
            Class<?> chatActivity = rawHostLoader.loadClass("org.telegram.ui.ChatActivity");
            // class resolved under its original name -> not obfuscated
            sObfuscated = false;
            sStrategy = 0;
            Log.i(TAG + ": host is not obfuscated, using identity mapping");
        } catch (Throwable notFound) {
            sObfuscated = true;
            // HostInfo is not populated yet at package-load time, so identify the
            // host build by probing the dex for this map's fingerprint instead of
            // the versionCode. A future Telegram with different names fails the
            // probe and every hook degrades gracefully.
            if (DeobfMap74079.probe(rawHostLoader)) {
                sClassMap = DeobfMap74079.CLASS_MAP;
                sMethodMap = DeobfMap74079.METHOD_MAP;
                sFieldMap = DeobfMap74079.FIELD_MAP;
                sStrategy = 1;
                Log.i(TAG + ": obfuscated host detected, using embedded map ("
                        + sClassMap.size() + " classes)");
            } else {
                sStrategy = 0;
                Log.w(TAG + ": obfuscated host detected, no matching deobf map; most hooks will be disabled");
            }
        }
    }

    public static boolean isObfuscated() {
        return sObfuscated;
    }

    /** original FQCN -> obfuscated FQCN (dot-separated). Identity when unknown. */
    public static String mapClass(String origName) {
        if (origName == null || !sObfuscated || sStrategy != 1) {
            return origName;
        }
        String mapped = sClassMap.get(origName);
        return mapped != null ? mapped : origName;
    }

    /** host class FQCN + original method name -> obfuscated method name. Identity when unknown. */
    public static String mn(String origClassName, String origMethodName) {
        if (!sObfuscated || sStrategy != 1) {
            return origMethodName;
        }
        String mapped = sMethodMap.get(origClassName + "#" + origMethodName);
        return mapped != null ? mapped : origMethodName;
    }

    /** host class FQCN + original field name -> obfuscated field name. Identity when unknown. */
    public static String fn(String origClassName, String origFieldName) {
        if (!sObfuscated || sStrategy != 1) {
            return origFieldName;
        }
        String mapped = sFieldMap.get(origClassName + "#" + origFieldName);
        return mapped != null ? mapped : origFieldName;
    }

    public static boolean hasClass(String origName) {
        if (!sObfuscated || sStrategy != 1) {
            return true;
        }
        return sClassMap.containsKey(origName);
    }

    public static boolean hasMethod(String origClass, String origMethod) {
        if (!sObfuscated || sStrategy != 1) {
            return true;
        }
        return sMethodMap.containsKey(origClass + "#" + origMethod);
    }

    public static boolean hasField(String origClass, String origField) {
        if (!sObfuscated || sStrategy != 1) {
            return true;
        }
        return sFieldMap.containsKey(origClass + "#" + origField);
    }

    /** Convenience for logging: describe why a host member was not found. */
    public static String describeMissing(String origClass, String member) {
        if (!sObfuscated) {
            return origClass + "." + member + " not found in unobfuscated host";
        }
        if (sStrategy != 1) {
            if (!sWarnedUnknownVersion) {
                sWarnedUnknownVersion = true;
                Utils.loge(TAG + ": host version has no deobf map, cannot resolve " + origClass);
            }
            return origClass + "." + member + " unresolved: no deobf map for this version";
        }
        return origClass + "." + member + " unresolved: not in deobf map";
    }
}
