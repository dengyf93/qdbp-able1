package com.gitee.qdbp.able.i18n;

import java.net.URL;
import java.util.List;
import java.util.Locale;
import com.gitee.qdbp.able.exception.ResourceNotFoundException;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.Config;
import com.gitee.qdbp.tools.utils.VerifyTools;

public class LocaleHolder {

    private static final ThreadLocal<Locale> localeHolder = new ThreadLocal<Locale>();
    private static final ThreadLocal<Locale> inheritableLocaleHolder = new InheritableThreadLocal<Locale>();

    /** Reset the Locale for the current thread. **/
    public static void resetLocale() {
        localeHolder.remove();
        inheritableLocaleHolder.remove();
    }

    public static void setLocale(Locale locale) {
        setLocale(locale, false);
    }

    public static void setLocale(Locale locale, boolean inheritable) {
        if (locale == null) {
            resetLocale();
        } else {
            if (inheritable) {
                inheritableLocaleHolder.set(locale);
                localeHolder.remove();
            } else {
                localeHolder.set(locale);
                inheritableLocaleHolder.remove();
            }
        }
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
        if (VerifyTools.isBlank(configValue)) {
            configDefaultLocale = Locale.getDefault();
        } else {
            configDefaultLocale = Locale.forLanguageTag(configValue);
        }
    }

    public static Locale getLocale() {
        Locale locale = localeHolder.get();
        if (locale == null) {
            locale = inheritableLocaleHolder.get();
        }
        if (locale == null) {
            if (configDefaultLocale == null) {
                loadConfigDefaultLocale();
            }
            locale = configDefaultLocale;
        }
        return locale != null ? locale : Locale.getDefault();
    }
}
