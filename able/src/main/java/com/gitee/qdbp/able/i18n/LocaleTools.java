package com.gitee.qdbp.able.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.ResourceBundle.Control;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 本地化工具类
 *
 * @author zhaohuihua
 * @version 20210718
 */
public class LocaleTools {

    /**
     * 根据枚举文件名和枚举name()获取本地化消息
     * 
     * @param code 枚举
     * @return 本地化消息
     */
    public static String getMessage(Enum<?> code) {
        String resource = "settings/i18n/" + code.getClass().getSimpleName();
        String key = code.name();
        return getMessage(resource, key);
    }

    /**
     * 根据资源名和KEY获取本地化消息<br>
     * 如 getMessage("settings/i18n/ResultCode", "REMOTE_SERVICE_ERROR");
     * 
     * @param resource 资源名
     * @param key KEY
     * @return 本地化消息
     */
    public static String getMessage(String resource, String key) {
        try {
            Locale locale = LocaleHolder.getLocale();
            ResourceBundle bundle = ResourceBundle.getBundle(resource, locale, new Utf8Control());
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return toDefaultMessage(key);
        }
    }

    /**
     * 根据资源名和KEY获取本地化消息, 并替换占位符<br>
     * 消息中的占位符以{userName}形式定义
     * 
     * @param resource 资源名
     * @param key KEY
     * @return 本地化消息
     */
    public static String getMessage(String resource, String key, Map<String, Object> params) {
        String msg = getMessage(resource, key);
        return params == null || params.isEmpty() ? msg : StringTools.format(msg, params);
    }

    private static String toDefaultMessage(String key) {
        return StringTools.replace(key.toLowerCase(), "_", " ", ".", "");
    }

    private static class Utf8Control extends Control {

        private static Charset UTF8 = Charset.forName("UTF-8");

        protected ResourceBundle newResourceBundle(InputStream stream) throws IOException {
            InputStreamReader reader = new InputStreamReader(stream, UTF8);
            try {
                return new PropertyResourceBundle(reader);
            } finally {
                reader.close();
            }
        }

        public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader,
                boolean reload) throws IllegalAccessException, InstantiationException, IOException {
            String bundleName = toBundleName(baseName, locale);
            if (format.equals("java.class")) {
                try {
                    @SuppressWarnings("unchecked")
                    Class<? extends ResourceBundle> bundleClass =
                            (Class<? extends ResourceBundle>) loader.loadClass(bundleName);

                    // If the class isn't a ResourceBundle subclass, throw a ClassCastException.
                    if (ResourceBundle.class.isAssignableFrom(bundleClass)) {
                        return bundleClass.newInstance();
                    } else {
                        throw new ClassCastException(bundleClass.getName() + " cannot be cast to ResourceBundle");
                    }
                } catch (ClassNotFoundException e) {
                    return null;
                }
            } else if (format.equals("java.properties")) {
                final String resourceName = toResourceName0(bundleName, "properties");
                if (resourceName == null) {
                    return null;
                }
                InputStream stream;
                try {
                    InputStreamAction action = new InputStreamAction(resourceName, reload, loader);
                    stream = AccessController.doPrivileged(action);
                } catch (PrivilegedActionException e) {
                    throw (IOException) e.getException();
                }
                if (stream == null) {
                    return null;
                }

                try {
                    return newResourceBundle(stream);
                } finally {
                    stream.close();
                }
            } else {
                throw new IllegalArgumentException("unknown format: " + format);
            }
        }

        private String toResourceName0(String bundleName, String suffix) {
            // application protocol check
            if (bundleName.contains("://")) {
                return null;
            } else {
                return toResourceName(bundleName, suffix);
            }
        }
    }

    private static class InputStreamAction implements PrivilegedExceptionAction<InputStream> {

        private String resource;
        private boolean reload;
        private ClassLoader classLoader;

        public InputStreamAction(String resourceName, boolean reload, ClassLoader classLoader) {
            super();
            this.resource = resourceName;
            this.reload = reload;
            this.classLoader = classLoader;
        }

        public InputStream run() throws IOException {

            List<URL> urls = PathTools.scanResources(resource);
            ClassLoader threadLoader = PathTools.getDefaultClassLoader();
            if (threadLoader == null) {
                threadLoader = ClassLoader.getSystemClassLoader();
            }
            if (classLoader != threadLoader) {
                URL url = classLoader.getResource(resource);
                if (url != null) {
                    urls.add(url);
                    PathTools.sortResources(urls);
                }
            }
            if (urls.isEmpty()) {
                
                return null;
            }
            URL url = urls.get(0);
            URLConnection connection = url.openConnection();
            if (connection == null) {
                return null;
            }
            // Disable caches to get fresh data for reloading.
            if (reload) {
                connection.setUseCaches(false);
            }
            return connection.getInputStream();
        }
    }
}
