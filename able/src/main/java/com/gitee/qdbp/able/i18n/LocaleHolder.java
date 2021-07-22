package com.gitee.qdbp.able.i18n;

import java.util.Locale;

/**
 * 区域设置的线程池
 *
 * @author zhaohuihua
 * @version 20210718
 */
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

    public static Locale getLocale() {
        Locale locale = localeHolder.get();
        if (locale == null) {
            locale = inheritableLocaleHolder.get();
        }
        if (locale == null) {
            locale = LocaleTools.getDefaultLocale();
        }
        return locale != null ? locale : Locale.getDefault();
    }
}
