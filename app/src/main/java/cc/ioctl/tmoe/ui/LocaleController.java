package cc.ioctl.tmoe.ui;

import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;

import cc.ioctl.tmoe.lifecycle.Parasitics;
import cc.ioctl.tmoe.util.HostInfo;
import cc.ioctl.tmoe.util.Initiator;
import cc.ioctl.tmoe.util.Reflex;
import cc.ioctl.tmoe.util.Utils;
import cc.ioctl.tmoe.util.deobf.TgDeobf;

public class LocaleController {
    private LocaleController() {
        throw new AssertionError("no instance");
    }

    public static String getString(@NonNull String key) {
        return getString(key, 0);
    }

    public static String getString(@NonNull String key, int res) {
        return getStringImpl(key, null, res);
    }

    public static String getString(@NonNull String key, @Nullable String fallback, int res) {
        return getStringImpl(key, fallback, res);
    }

    private static final HashMap<String, Integer> sNameToResIdCache = new HashMap<>();

    private static String getStringImpl(@NonNull String key, @Nullable String fallback, int res) {
        Objects.requireNonNull(key, "key is null");
        if (res == 0) {
            // guess resource id
            Integer guessedResId = sNameToResIdCache.get(key);
            if (guessedResId == null) {
                res = HostInfo.getApplication().getResources().
                        getIdentifier(key, "string", HostInfo.getPackageName());
                // put back even if 0, faster next time
                sNameToResIdCache.put(key, res);
            } else {
                res = guessedResId;
            }
        }
        Class<?> kLocaleController = Initiator.load("org.telegram.messenger.LocaleController");
        if (kLocaleController != null) {
            try {
                String value = (String) Reflex.invokeStatic(kLocaleController, "getString", key, fallback, res, String.class, String.class, int.class, String.class);
                if (value != null && !isLocalizationError(value)) {
                    return value;
                }
            } catch (Exception ignored) {
            }
            // Telegram >= 12.10 obfuscated builds: getString(String,String,int) was removed,
            // resolve the renamed static getString(String) through the deobf map instead.
            String mapped = TgDeobf.mn("org.telegram.messenger.LocaleController", "getString(String)");
            if (!mapped.equals("getString(String)")) {
                try {
                    java.lang.reflect.Method m = kLocaleController.getDeclaredMethod(mapped, String.class);
                    m.setAccessible(true);
                    String value = (String) m.invoke(null, key);
                    // the host returns the key itself when no translation exists
                    if (value != null && !value.equals(key)) {
                        return value;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        // Nullgram 12.10.4+ resolves strings from a hash-based Localization asset and no longer
        // falls back to ApplicationLoader.applicationContext.getString(res), so resolve TMoe's
        // injected resources ourselves when the host cannot find the string.
        if (fallback != null) {
            return fallback;
        }
        // fallback to resource
        if (res != 0) {
            try {
                return HostInfo.getApplication().getString(res);
            } catch (Resources.NotFoundException e1) {
                Parasitics.injectModuleResources(HostInfo.getApplication().getResources());
                // second try
                try {
                    return HostInfo.getApplication().getString(res);
                } catch (Resources.NotFoundException ignored) {
                }
            }
        }
        // fallback to key
        return "LC_ERR:" + key;
    }

    private static boolean isLocalizationError(@NonNull String value) {
        return value.startsWith("LOC_ERR:") || value.startsWith("LOC_ERR ") || value.startsWith("LC_ERR:");
    }

    public static String formatString(@NonNull String key, int res, Object... args) {
        return formatString(key, null, res, args);
    }

    public static String formatString(@NonNull String key, String fallback, int res, Object... args) {
        String value = getStringImpl(key, fallback, res);
        Locale locale = null;
        Class<?> kLocaleController = Initiator.load("org.telegram.messenger.LocaleController");
        if (kLocaleController != null) {
            try {
                Object instance = Reflex.invokeStatic(kLocaleController, "getInstance", kLocaleController);
                if (instance != null) {
                    locale = (Locale) Reflex.getInstanceObjectOrNull(instance, "currentLocale", Locale.class);
                }
            } catch (NoSuchMethodException ignored) {
            } catch (InvocationTargetException e) {
                Utils.loge(e);
            }
        }
        if (locale != null) {
            return String.format(locale, value, args);
        } else {
            return String.format(value, args);
        }
    }

    public static boolean isRTL() {
        Class<?> kLocaleController = Initiator.load("org.telegram.messenger.LocaleController");
        if (kLocaleController != null) {
            try {
                return Boolean.TRUE.equals(Reflex.getStaticObject(kLocaleController, "isRTL", boolean.class));
            } catch (NoSuchFieldException ignored) {
            }
        }
        // unable to load LocaleController
        return false;
    }

    public static void invalidate() {
        // nothing to invalidate yet
    }
}
