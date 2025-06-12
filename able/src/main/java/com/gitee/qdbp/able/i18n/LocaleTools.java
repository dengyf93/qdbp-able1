package com.gitee.qdbp.able.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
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
import com.gitee.qdbp.able.exception.ResourceNotFoundException;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.Config;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 本地化工具类<br>
 * <br>
 * https://www.iana.org/assignments/language-subtag-registry/language-subtag-registry <br>
 * language 语言: zh | en<br>
 * script 书写形式: Hans-简体中文 | Hant-繁体中文<br>
 * region(country) 国家或地区: CN-中国 | HK-香港<br>
 * variant 方言或变体: pinyin<br>
 * <br>
 * zh-cmn-Hans: Mandarin Chinese (Simplified) 汉语普通话(简体)<br>
 * zh-cmn-Hant: Mandarin Chinese (Traditional) 汉语普通话(繁体)<br>
 * zh-Hans-CN: PRC Mainland Chinese in simplified script 中国汉语普通话(简体)<br>
 * zh-Hant-HK: Hong Kong Chinese in traditional script 香港汉语(繁体)<br>
 * zh-Hant-TW: Taiwan Chinese in traditional script 台湾汉语(繁体)<br>
 *
 * @author zhaohuihua
 * @version 20210718
 */
public class LocaleTools {

    public static void setCurrentLocale(Locale locale) {
        LocaleHolder.setLocale(locale, false);
    }

    public static void setCurrentLocale(Locale locale, boolean inheritable) {
        LocaleHolder.setLocale(locale, inheritable);
    }

    /** Reset the Locale for the current thread. **/
    public static void resetCurrentLocale() {
        LocaleHolder.resetLocale();
    }

    /**
     * 获取当前的区域信息<br>
     * <br>
     * 取值顺序<br>
     * 1. ThreadLocale<br>
     * 2. classes/settings/i18n/base.properties<br>
     * 3. xxx.jar/settings/i18n/base.properties<br>
     * 4. qdbp-able.jar/settings/i18n/base.properties<br>
     * 如果多个jar包中都有该文件, 则取更新时间最近的<br>
     * 
     * @return 区域信息
     */
    public static Locale getCurrentLocale() {
        Locale locale = LocaleHolder.getLocale();
        if (locale == null) {
            locale = getDefaultLocale();
        }
        return locale != null ? locale : Locale.getDefault();
    }

    /**
     * 获取默认的区域信息<br>
     * 从settings/i18n/base.properties配置文件读取<br>
     * 这样做是为了应对不希望遵循系统locale的情况<br>
     * 例如, 无论部署在什么环境下, 都希望以中文作为默认的locale<br>
     * <br>
     * 取值顺序<br>
     * 1. classes/settings/i18n/base.properties<br>
     * 2. xxx.jar/settings/i18n/base.properties<br>
     * 3. qdbp-able.jar/settings/i18n/base.properties<br>
     * 如果多个jar包中都有该文件, 则取更新时间最近的<br>
     * 
     * @return 区域信息
     */
    public static Locale getDefaultLocale() {
        if (configDefaultLocale == null) {
            loadConfigDefaultLocale();
        }
        return configDefaultLocale;
    }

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
            Locale locale = getCurrentLocale();
            ResourceBundle bundle = ResourceBundle.getBundle(resource, locale, new Utf8Control());
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return toDefaultMessage(key);
        }
    }

    /**
     * 根据资源名和KEY获取本地化消息, 并替换占位符<br>
     * 消息中的占位符以{fieldName}形式定义, 以解决中英文参数顺序有可能不一致的问题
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

    private static Locale configDefaultLocale;

    private static synchronized void loadConfigDefaultLocale() {
        if (configDefaultLocale != null) {
            return;
        }
        String configPath = "settings/i18n/base.properties";
        List<URL> urls;
        try {
            urls = PathTools.scanResources(configPath);
        } catch (ResourceNotFoundException e) {
            configDefaultLocale = Locale.getDefault();
            return;
        }
        if (urls.isEmpty()) {
            configDefaultLocale = Locale.getDefault();
            return;
        }
        Config config = new Config(urls.get(0));
        String configValue = config.getString("locale.default", false);
        if (VerifyTools.isBlank(configValue) || "AUTO".equals(configValue)) {
            configDefaultLocale = Locale.getDefault();
        } else {
            configDefaultLocale = Locale.forLanguageTag(configValue);
        }
    }

    private static class Utf8Control extends Control {

        private static final Charset UTF8 = StandardCharsets.UTF_8;

        protected ResourceBundle newResourceBundle(InputStream stream) throws IOException {
            try (InputStreamReader reader = new InputStreamReader(stream, UTF8)) {
                return new PropertyResourceBundle(reader);
            }
        }

        @Override
        public Locale getFallbackLocale(String baseName, Locale locale) {
            return null;
        }

        @Override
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

        private final String resource;
        private final boolean reload;
        private final ClassLoader classLoader;

        public InputStreamAction(String resourceName, boolean reload, ClassLoader classLoader) {
            super();
            this.resource = resourceName;
            this.reload = reload;
            this.classLoader = classLoader;
        }

        public InputStream run() throws IOException {

            List<URL> urls = PathTools.scanResources(resource);
            ClassLoader threadLoader = ClassTools.getDefaultClassLoader();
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
