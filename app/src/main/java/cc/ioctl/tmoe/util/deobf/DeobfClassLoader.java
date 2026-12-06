package cc.ioctl.tmoe.util.deobf;

import java.util.HashMap;
import java.util.Map;

/**
 * A class loader facade that translates original Telegram class names to their
 * obfuscated forms before delegating to the host class loader. Used as the
 * module-wide "host class loader" so that every loadClass("org.telegram.X")
 * keeps working on obfuscated builds.
 */
public class DeobfClassLoader extends ClassLoader {

    private final ClassLoader mHost;
    private final Map<String, Class<?>> mCache = new HashMap<>();
    private final Object mLock = new Object();

    public DeobfClassLoader(ClassLoader host) {
        super(DeobfClassLoader.class.getClassLoader());
        mHost = host;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        Class<?> clazz;
        synchronized (mLock) {
            clazz = mCache.get(name);
        }
        if (clazz != null) {
            return clazz;
        }
        try {
            clazz = mHost.loadClass(name);
        } catch (ClassNotFoundException ignored) {
            String mapped = TgDeobf.mapClass(name);
            if (mapped != null && !mapped.equals(name)) {
                clazz = mHost.loadClass(mapped);
            } else {
                throw ignored;
            }
        }
        synchronized (mLock) {
            mCache.put(name, clazz);
        }
        if (resolve) {
            resolveClass(clazz);
        }
        return clazz;
    }
}
