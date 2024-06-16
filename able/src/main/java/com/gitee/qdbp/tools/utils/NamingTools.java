package com.gitee.qdbp.tools.utils;

/**
 * 命名格式转换
 *
 * @author zhaohuihua
 * @version 181220
 */
public class NamingTools {

    /** 静态工具类私有构造方法 **/
    private NamingTools() {
    }

    /**
     * 如果全是大写字母, 则转换为小写字母
     * 
     * @param string 待转换的名称
     * @return 转换后的名称
     */
    public static String toLowerCaseIfAllUpperCase(String string) {
        if (string == null || string.length() == 0) {
            return string;
        }
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (c >= 'a' && c <= 'z') {
                return string; // 有小写字母, 不处理, 直接返回
            }
        }
        return string.toLowerCase(); // 整个字符串都没有小写字母则转换为小写字母
    }

    /**
     * 转换为驼峰命名法格式<br>
     * 如: user_name = userName, iuser_service = iuserService, i_user_service = iUserService<br>
     * 如: USER_name = userName, iUserSERVICE = iUserService, I_user_service = iUserService
     *
     * @author zhaohuihua
     * @param name 待转换的名称
     * @return 驼峰命名法名称
     */
    public static String toCamelString(String name) {
        return toCamelString(name, false);
    }

    /**
     * 转换为驼峰命名法格式<br>
     * 如startsWithUpperCase=true时:<br>
     * user_name = UserName, iuser_service = IuserService, i_user_service = IUserService
     *
     * @author zhaohuihua
     * @param name 待转换的名称
     * @param startsWithUpperCase 是否以大写字母开头
     * @return 驼峰命名法名称
     */
    public static String toCamelString(String name, boolean startsWithUpperCase) {
        if (name == null || name.length() == 0) {
            return name;
        }
        char[] chars = toUnderlineString(name).toCharArray();

        StringBuilder buffer = new StringBuilder();
        boolean underline = startsWithUpperCase;
        for (char c : chars) {
            if (c == '_') {
                underline = true;
            } else {
                if (underline) {
                    buffer.append(Character.toUpperCase(c));
                } else {
                    buffer.append(c);
                }
                underline = false;
            }
        }
        return buffer.toString();
    }

    /**
     * 转换为下划线命名法格式<br>
     * 如: userName = user_name, SiteURL = site_url, IUserService = iuser_service<br>
     * user$Name = user$name, user_Name = user_name, user name = user_name, md5String = md5_string
     *
     * @author zhaohuihua
     * @param name 待转换的名称
     * @return 下划线命名法名称
     */
    public static String toUnderlineString(String name) {
        return toSeparatorString(name, '_');
    }

    /**
     * 转换为空格拆分格式<br>
     * 如: userName = user name, SiteURL = site url, IUserService = iuser service<br>
     * user$Name = user$name, user Name = user name, user name = user name, md5String = md5 string
     *
     * @author zhaohuihua
     * @param name 待转换的名称
     * @return 空格拆分的字符串
     */
    public static String toSpaceSplitString(String name) {
        return toSeparatorString(name, ' ');
    }

    private static String toSeparatorString(String name, char separator) {
        if (name == null || name.length() == 0) {
            return name;
        }
        char[] chars = StringTools.trim(name).toCharArray();

        boolean lastLowerCase = false;
        StringBuilder buffer = new StringBuilder();
        for (char c : chars) {
            if (Character.isWhitespace(c)) {
                if (lastLowerCase) {
                    buffer.append(separator);
                }
                lastLowerCase = false;
            } else if (Character.isUpperCase(c)) {
                if (lastLowerCase) {
                    buffer.append(separator);
                }
                buffer.append(Character.toLowerCase(c));
                lastLowerCase = false;
            } else if (c == '-') {
                buffer.append(separator);
                lastLowerCase = false;
            } else {
                buffer.append(c);
                lastLowerCase = Character.isLowerCase(c) || Character.isDigit(c);
            }
        }
        return buffer.toString();
    }

    /**
     * Capitalizes a String changing the first letter to title case as per {@link Character#toTitleCase(char)}.<br>
     * No other letters are changed. <br>
     * For a word based algorithm, see org.apache.commons.lang3.text.WordUtils.capitalize(String). <br>
     * A {@code null} input String returns {@code null}.
     *
     * <pre>
     * NamingTools.capitalize(null)  = null
     * NamingTools.capitalize("")    = ""
     * NamingTools.capitalize("cat") = "Cat"
     * NamingTools.capitalize("cAt") = "CAt"
     * </pre>
     *
     * @param str the String to capitalize, may be null
     * @return the capitalized String, {@code null} if null String input
     * @since 2.0
     */
    public static String capitalize(final String str) {
        int len;
        if (str == null || (len = str.length()) == 0) {
            return str;
        }

        char firstChar = str.charAt(0);
        if (Character.isTitleCase(firstChar)) {
            // already capitalized
            return str;
        }

        return new StringBuilder(len).append(Character.toTitleCase(firstChar)).append(str.substring(1)).toString();
    }

    /**
     * Decapitalize the first letter of the given string if it is a letter.
     * If the first character is not a letter or the string is empty or null,
     * it returns the string unchanged.
     *
     * @param str the string to decapitalize
     * @return the decapitalized string
     */
    public static String decapitalize(final String str) {
        int len;
        if (str == null || (len = str.length()) == 0) {
            return str;
        }

        char firstChar = str.charAt(0);
        if (!Character.isUpperCase(firstChar)) {
            return str;
        }

        return new StringBuilder(len).append(Character.toLowerCase(firstChar)).append(str.substring(1)).toString();
    }
}
