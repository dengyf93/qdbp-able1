package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.tools.parse.StringParser;

/**
 * 字符串工具
 *
 * @author zhaohuihua
 * @version 150913
 * @since 5.0.0
 */
public class StringTools {

    /** 静态工具类私有构造方法 **/
    private StringTools() {
    }

    /** 手机正则表达式 **/
    private static final Pattern PHONE = Pattern.compile("(1\\d{2})(\\d{4})(\\d{4})");

    /** 邮箱正则表达式 **/
    private static final Pattern EMAIL = Pattern.compile("([-.\\w]+)(@)([-.\\w]+\\.\\w+)");

    /** 正则表达式转义字符 **/
    private static final Pattern REG_CHAR = Pattern.compile("([{}\\[\\]()^$.*?\\-+|\\\\])");

    /** 是否存在表情字符 (Emoji字符使用UTF8编码占4位,可使用Character.isHighSurrogate判断) **/
    public static boolean existsEmoji(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (Character.isHighSurrogate(c)) {
                return true;
            }
        }
        return false;
    }

    /** 清除表情字符 (Emoji字符使用UTF8编码占4位,可使用Character.isHighSurrogate判断) **/
    public static String clearEmoji(String string) {
        if (string == null || string.length() == 0) {
            return string;
        }
        StringBuilder buffer = new StringBuilder();
        boolean changed = false;
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (Character.isHighSurrogate(c)) {
                buffer.append('?');
                changed = true;
                i++;
            } else {
                buffer.append(c);
            }
        }
        return changed ? buffer.toString() : string;
    }

    /**
     * 判断字符串是不是手机号码
     *
     * @param string 字符串
     * @return 是不是手机号码, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isPhone(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return string.length() == 11 && string.charAt(0) == '1' && isDigit(string);
    }

    /**
     * 判断字符串是不是手机号码
     *
     * @param string 字符串
     * @return 是不是手机号码, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isPhone(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isPhone(string.toString());
    }

    /**
     * 判断字符串是不是邮箱地址
     *
     * @param string 字符串
     * @return 是不是邮箱地址, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isEmail(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return EMAIL.matcher(string).matches();
    }

    /**
     * 判断字符串是不是邮箱地址
     *
     * @param string 字符串
     * @return 是不是邮箱地址, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isEmail(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return EMAIL.matcher(string).matches();
    }

    /**
     * 判断字符串是不是网址
     *
     * @param string 字符串
     * @return 是不是网址, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isUrl(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return string.startsWith("http://") || string.startsWith("https://") || string.startsWith("HTTP://")
                || string.startsWith("HTTPS://");
    }

    /**
     * 判断字符串是不是网址
     *
     * @param string 字符串
     * @return 是不是网址, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isUrl(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isUrl(string.toString());
    }

    /**
     * 判断字符串是不是纯数字
     *
     * @param string 字符串
     * @return 是不是数字, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isDigit(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        for (int i = 0, z = string.length() - 1; i <= z; i++) {
            char c = string.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是不是纯数字
     *
     * @param string 字符串
     * @return 是不是数字, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isDigit(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isDigit(string.toString());
    }

    /**
     * 判断字符串是不是数字 (可带+-号/小数点/逗号)
     *
     * @param string 字符串
     * @return 是不是数字, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isNumber(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        String number = trim(string);
        int dot = 0;
        int flag = 0;
        int digit = 0;
        for (int i = 0, z = number.length() - 1; i <= z; i++) {
            char c = number.charAt(i);
            if (c == '+' || c == '-') {
                if (flag > 0 || digit > 0 || dot > 0) {
                    return false; // 出现多个+-或数字中间的+-号
                }
                flag++;
            } else if (c == '.') {
                if (dot > 0) {
                    return false; // 出现多个点
                }
                if (i > 0) {
                    char lc = number.charAt(i - 1);
                    if (lc == ' ' || lc == ',' || lc == '.') {
                        return false; // 点后面出现空格/逗号
                    }
                }
                dot++;
            } else if (c == ' ') {
                if (i > 0) {
                    char lc = number.charAt(i - 1);
                    if (lc == ' ' || lc == ',' || lc == '.') {
                        return false; // 空格后出现空格/逗号/点
                    }
                }
                continue;
            } else if (c == ',') {
                if (digit == 0 || i == z || dot > 0) {
                    return false; // 数字前或最后出现逗号, 或点后面出现逗号
                }
                if (i > 0) {
                    char lc = number.charAt(i - 1);
                    if (lc == ',' || lc == ' ' || lc == '.') {
                        return false; // 逗号后出现逗号/空格/点
                    }
                }
                continue;
            } else if (c >= '0' && c <= '9') {
                digit++;
                continue;
            } else {
                return false;
            }
        }
        return digit > 0;
    }

    /**
     * 判断字符串是不是数字 (可带+-号/小数点/逗号)
     *
     * @param string 字符串
     * @return 是不是数字, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isNumber(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isNumber(string.toString());
    }

    /**
     * 判断字符串是不是英文字符
     *
     * @param string 字符串
     * @return 是不是英文字符, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isAscii(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        for (int i = 0, z = string.length() - 1; i <= z; i++) {
            char c = string.charAt(i);
            if (c > 0x7F) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是不是英文字符
     *
     * @param string 字符串
     * @return 是不是英文字符, 如果字符串等于null或空字符串, 返回false
     */
    public static boolean isAscii(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isAscii(string.toString());
    }

    /**
     * 是不是单词字符
     *
     * @param c 字符
     * @return 是不是单词字符
     */
    public static boolean isWordChar(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '$';
    }

    /**
     * 是不是单词字符
     *
     * @param c 字符
     * @param allowChars 除字母数字以外的允许字符
     * @return 是不是单词字符
     */
    private static boolean isWordChar(char c, char... allowChars) {
        if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9') {
            return true;
        }
        if (allowChars != null) {
            for (int i = 0; i < allowChars.length; i++) {
                if (c == allowChars[i]) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 是不是单词
     *
     * @param string 字符串
     * @return 是不是单词
     */
    public static boolean isWordString(String string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        char[] allowChars = {'_', '$'};
        return checkWordString(string, allowChars);
    }

    /**
     * 是不是单词
     *
     * @param string 字符串
     * @return 是不是单词
     */
    public static boolean isWordString(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        char[] allowChars = {'_', '$'};
        return checkWordString(string.toString(), allowChars);
    }

    /**
     * 是不是单词
     *
     * @param string 字符串
     * @param allowChars 除字母数字以外的允许字符
     * @return 是不是单词
     */
    public static boolean isWordString(String string, char... allowChars) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return checkWordString(string, allowChars);
    }

    /**
     * 是不是单词
     *
     * @param string 字符串
     * @param allowChars 除字母数字以外的允许字符
     * @return 是不是单词
     */
    public static boolean isWordString(CharSequence string, char... allowChars) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return checkWordString(string.toString(), allowChars);
    }

    private static boolean checkWordString(String string, char... allowChars) {
        char fc = string.charAt(0);
        if (fc >= '0' && fc <= '9') {
            return false; // 以数字开头的, 不是单词
        }
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (!isWordChar(c, allowChars)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 格式化, 实现参数替换<br>
     * 1. 占位符具有语义性<br>
     * 2. params可以直接由JSON转换而来<br>
     *
     * <pre>
     * String ptn = "尊敬的{nickName}:感谢注册!手机号码{phone}可作为登录账号使用.";
     * Map&lt;String, Object&gt; params = (JSONObject) JSON.toJSON(user);
     * String message = StringTools.format(ptn, params);
     * </pre>
     *
     * @param string 原字符串
     * @param params 参数键值对
     * @return 参数替换后的字符串
     */
    public static String format(String string, Map<String, Object> params) {
        if (string == null || params == null || params.isEmpty()) {
            return string;
        }
        for (Map.Entry<String, Object> item : params.entrySet()) {
            String temp = item.getKey().trim();
            String key;
            if (temp.startsWith("{") && temp.endsWith("}")) {
                key = temp;
            } else {
                key = "{" + temp + "}";
            }
            // 替换正则表达式的转义字符, KEY不需要支持正则表达式
            // 如果不替换, user.id这个点就会成为通配符
            key = REG_CHAR.matcher(key).replaceAll("\\\\$1");

            Object object = item.getValue();
            String value = object == null ? "" : object.toString();
            value = REG_CHAR.matcher(value).replaceAll("\\\\$1");
            string = string.replaceAll(key, value);
        }
        return string;
    }

    /**
     * 格式化, 实现参数替换
     *
     * <pre>
     * String ptn = "尊敬的{nickName}:感谢注册!手机号码{phone}可作为登录账号使用.";
     * String message = StringTools.format(ptn, "nickName", user.getNickName(), "phone", user.getPhone());
     * </pre>
     *
     * @param string 原字符串
     * @param params 参数键值对, 参数个数必须是2的倍数
     * @return 参数替换后的字符串
     */
    public static String format(String string, Object... params) {
        if (string == null || params == null || params.length == 0) {
            return string;
        }

        if (params.length % 2 != 0) {
            throw new IllegalArgumentException("The parameter must be a key value pair.");
        }

        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < params.length; ) {
            map.put(params[i++].toString(), params[i++]);
        }
        return format(string, map);
    }

    /**
     * 求目标字符在原字符串中最先出现的位置
     *
     * @param string 原字符串
     * @param chars 目标字符
     * @return 位置 (均未找到时返回-1)
     */
    public static int charIndex(String string, char... chars) {
        if (string == null || string.length() == 0 || chars == null || chars.length == 0) {
            return -1;
        }
        char[] sChars = string.toCharArray();
        for (int i = 0; i < sChars.length; i++) {
            for (int j = 0; j < chars.length; j++) {
                if (sChars[i] == chars[j]) {
                    return i;
                }
            }
        }
        return -1;
    }

    /**
     * 拆分字符串, 以逗号,或竖杠|为分隔符<br>
     * 每一个子字符串都已经trim()过了<br>
     * "aa|bb|cc" --&gt; [aa, bb, cc]<br>
     * "aa|bb||cc" --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @return 拆分后的字符串数组
     */
    public static String[] split(String string) {
        return split(string, true, ',', '|');
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * 每一个子字符串都已经trim()过了<br>
     * split("aa|bb|cc", '|') --&gt; [aa, bb, cc]<br>
     * split("aa|bb||cc", '|') --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @param chars 分隔符
     * @return 拆分后的字符串数组
     */
    public static String[] split(String string, char... chars) {
        return split(string, true, chars);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * split("aa|bb|cc", '|') --&gt; [aa, bb, cc]<br>
     * split("aa|bb||cc", '|') --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @param trim 每一个子字符串是否执行trim()
     * @param chars 分隔符
     * @return 拆分后的字符串数组
     */
    public static String[] split(String string, boolean trim, char... chars) {
        if (string == null) {
            return null;
        }
        if (string.length() == 0) {
            return new String[0];
        }
        if (chars == null || chars.length == 0) {
            return new String[] {string};
        }
        List<String> list = splits(string, trim, chars);
        return list == null ? null : list.toArray(new String[0]);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * split("", "@|@") --&gt; []<br>
     * split("aa@|@bb@|@cc", "@|@") --&gt; [aa, bb, cc]<br>
     * split("aa@|@bb@|@@|@cc", "@|@") --&gt; [aa, bb, , cc]<br>
     * split("@|@aa@|@bb@|@@|@cc@|@", "@|@") --&gt; [, aa, bb, , cc, ]
     *
     * @param string 原字符串
     * @param delimiter 分隔符
     * @return 拆分后的字符串数组
     */
    public static String[] split(String string, String delimiter) {
        return split(string, true, delimiter);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * split("", "@|@") --&gt; []<br>
     * split("aa@|@bb@|@cc", "@|@") --&gt; [aa, bb, cc]<br>
     * split("aa@|@bb@|@@|@cc", "@|@") --&gt; [aa, bb, , cc]<br>
     * split("@|@aa@|@bb@|@@|@cc@|@", "@|@") --&gt; [, aa, bb, , cc, ]
     *
     * @param string 原字符串
     * @param trim 每一个子字符串是否执行trim()
     * @param delimiter 分隔符
     * @return 拆分后的字符串数组
     */
    public static String[] split(String string, boolean trim, String delimiter) {
        if (string == null) {
            return null;
        }
        if (string.length() == 0) {
            return new String[0];
        }
        if (delimiter == null || delimiter.length() == 0) {
            return new String[] {string};
        }
        List<String> list = splits(string, trim, delimiter);
        return list == null ? null : list.toArray(new String[0]);
    }

    /**
     * 将字符串数组中的每一项继续拆分字符串数组, 以逗号,或竖杠|为分隔符
     *
     * @param strings 原字符串数组
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(Collection<?> strings) {
        if (strings == null) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (Object item : strings) {
            if (item instanceof String) {
                result.addAll(splits((String) item));
            } else {
                result.add(item.toString());
            }
        }
        return result;
    }

    /**
     * 拆分字符串, 以逗号,或竖杠|为分隔符<br>
     * 每一个子字符串都已经trim()过了<br>
     * "aa|bb|cc" --&gt; [aa, bb, cc]<br>
     * "aa|bb||cc" --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string) {
        return splits(string, true, ',', '|');
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * 每一个子字符串都已经trim()过了<br>
     * splits("aa|bb|cc", '|') --&gt; [aa, bb, cc]<br>
     * splits("aa|bb||cc", '|') --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @param chars 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string, char... chars) {
        if (string == null) {
            return null;
        }
        return splits(string, true, chars);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * splits("aa|bb|cc", '|') --&gt; [aa, bb, cc]<br>
     * splits("aa|bb||cc", '|') --&gt; [aa, bb, , cc]
     *
     * @param string 原字符串
     * @param trim 每一个子字符串是否执行trim()
     * @param chars 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string, boolean trim, char... chars) {
        return splits(string, trim, false, chars);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * splits("aa|bb|cc", '|') --&gt; [aa, bb, cc]<br>
     * splits("aa|bb||cc", '|') --&gt; [aa, bb, , cc]<br>
     * splits("aa\\|bb||cc|\\\\d", true, false, '|') --&gt; ["aa\\", "bb", "", "cc", "\\\\d"]<br>
     * splits("aa\\|bb||cc|\\\\d", true, true, '|') --&gt; ["aa|bb", "", "cc", "\\d"]
     *
     * @param string 原字符串
     * @param trim 每一个子字符串是否执行trim()
     * @param escape 是否使用转义 (分隔符前面带反斜杠\当前普通字符)
     * @param chars 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string, boolean trim, boolean escape, char... chars) {
        if (string == null) {
            return null;
        }
        if (string.length() == 0) {
            return new ArrayList<>();
        }
        if (chars == null || chars.length == 0) {
            List<String> list = new ArrayList<>();
            list.add(string);
            return list;
        }
        Map<Character, ?> separatorMaps = new HashMap<>();
        Map<Character, Character> escapeMaps = new HashMap<>();
        escapeMaps.put('\\', '\\');
        for (char c : chars) {
            separatorMaps.put(c, null);
            if (escape) {
                if (c == '\r') {
                    escapeMaps.put('r', '\r');
                } else if (c == '\n') {
                    escapeMaps.put('n', '\n');
                } else if (c == '\t') {
                    escapeMaps.put('t', '\t');
                } else if (c == '\f') {
                    escapeMaps.put('f', '\f');
                } else {
                    escapeMaps.put(c, c);
                }
            }
        }
        List<String> list = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();
        boolean lastIsSplitChar = false;
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (escape && c == '\\' && i < z - 1) {
                char next = string.charAt(++i);
                if (escapeMaps.containsKey(next)) {
                    // 是转义字符 (只加转换后的字符, 吞掉斜杠)
                    buffer.append(escapeMaps.get(next));
                    lastIsSplitChar = false;
                    continue;
                } else {
                    // 斜杠后面不是转义字符, 补上斜杠, 继续处理下一字符
                    buffer.append(c);
                    c = next;
                }
            }
            if (separatorMaps.containsKey(c)) {
                // 遇到分隔符
                if (trim) {
                    list.add(trim(buffer.toString()));
                } else {
                    list.add(buffer.toString());
                }
                buffer.setLength(0);
                lastIsSplitChar = true;
            } else {
                // 不是分隔符
                buffer.append(c);
                lastIsSplitChar = false;
            }
        }
        if (buffer.length() > 0) {
            if (trim) {
                list.add(trim(buffer.toString()));
            } else {
                list.add(buffer.toString());
            }
            buffer.setLength(0);
        }
        if (lastIsSplitChar) {
            list.add("");
        }
        return list;
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * splits("", "@|@") --&gt; []<br>
     * splits("aa@|@bb@|@cc", "@|@") --&gt; [aa, bb, cc]<br>
     * splits("aa@|@bb@|@@|@cc", "@|@") --&gt; [aa, bb, , cc]<br>
     * splits("@|@aa@|@bb@|@@|@cc@|@", "@|@") --&gt; [, aa, bb, , cc, ]
     *
     * @param string 原字符串
     * @param delimiter 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string, String delimiter) {
        if (string == null) {
            return null;
        }
        return splits(string, true, delimiter);
    }

    /**
     * 按指定分隔符拆分字符串<br>
     * splits("", "@|@") --&gt; []<br>
     * splits("aa@|@bb@|@cc", "@|@") --&gt; [aa, bb, cc]<br>
     * splits("aa@|@bb@|@@|@cc", "@|@") --&gt; [aa, bb, , cc]<br>
     * splits("@|@aa@|@bb@|@@|@cc@|@", "@|@") --&gt; [, aa, bb, , cc, ]
     *
     * @param string 原字符串
     * @param trim 每一个子字符串是否执行trim()
     * @param delimiter 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splits(String string, boolean trim, String delimiter) {
        if (string == null) {
            return null;
        }
        if (string.length() == 0) {
            return new ArrayList<>();
        }
        if (delimiter == null || delimiter.length() == 0) {
            return new ArrayList<>(Collections.singletonList(string));
        }
        List<String> list = new ArrayList<>();
        int index = 0;
        while (index < string.length()) {
            int nextIndex = string.indexOf(delimiter, index);
            if (nextIndex < index) {
                break;
            }
            String sub = string.substring(index, nextIndex);
            list.add(trim ? trim(sub) : sub);
            index = nextIndex + delimiter.length();
        }
        if (index == string.length()) {
            list.add("");
        } else if (index < string.length()) {
            String sub = string.substring(index);
            list.add(trim ? trim(sub) : sub);
        }
        return list;
    }

    /**
     * 拆分字段名<br>
     *
     * @param fields 字段名字符串
     * @return 字段名数组
     * @deprecated move to {@link StringParser#splitFields(String)}
     */
    @Deprecated
    public static String[] splitFields(String fields) {
        return StringParser.splitFields(fields);
    }

    /**
     * 拆分字段名
     *
     * @param fields 字段名字符串
     * @return 字段名数组
     * @deprecated move to {@link StringParser#splitsFields(String)}
     */
    @Deprecated
    public static List<String> splitsFields(String fields) {
        return StringParser.splitsFields(fields);
    }

    /**
     * 超过指定长度则省略中间字符<br>
     * 如果未超过指定长度则返回原字符, length小于20时省略最后部分而不是中间部分<br>
     * 如: 诺贝尔奖是以瑞典著名的 ... 基金创立的
     *
     * @param string 长文本
     * @param length 指定长度
     * @return 省略中间部分的字符
     */
    public static String ellipsis(String string, int length) {
        if (string == null || string.length() <= length || length <= 0) {
            return string;
        }
        String flag = " ... ";
        if (length < 20) {
            return string.substring(0, length) + flag;
        }
        int suffix = (length - flag.length()) / 4;
        int prefix = length - flag.length() - suffix;
        int end = string.length() - suffix;
        return string.substring(0, prefix) + flag + string.substring(end);
    }

    /**
     * 连接字符串
     *
     * @param parts 字符串片断
     * @return 完整字符串
     * @since 5.0.0
     */
    public static String concat(String... parts) {
        if (parts == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        for (String part : parts) {
            if (part != null && part.length() > 0) {
                buffer.append(part);
            }
        }
        return buffer.toString();
    }

    /**
     * 连接字符串
     *
     * @param c 分隔符
     * @param parts 字符串片断
     * @return 完整字符串
     */
    public static String concat(char c, String... parts) {
        return concat(c, null, parts, 0, parts.length);
    }

    /**
     * 连接字符串
     *
     * @param c 分隔符
     * @param parts 字符串片断
     * @param start 起始位置
     * @param end 结束位置
     * @return 完整字符串
     */
    public static String concat(char c, String[] parts, int start, int end) {
        return concat(c, null, parts, start, end);
    }

    /**
     * 连接字符串
     *
     * @param c 分隔符
     * @param prefix 前缀
     * @param parts 字符串片断
     * @param start 起始位置
     * @param end 结束位置
     * @return 完整字符串
     */
    public static String concat(char c, String prefix, String[] parts, int start, int end) {
        StringBuilder buffer = new StringBuilder();
        if (prefix != null && prefix.length() > 0) {
            buffer.append(prefix);
        }
        for (int i = Math.max(start, 0), len = Math.min(end, parts.length); i < len; i++) {
            String part = parts[i];
            if (part == null || part.length() == 0) {
                continue;
            }
            if (buffer.length() == 0) {
                buffer.append(part);
            } else if (!endsWithChar(buffer, c) && !startsWithChar(part, c)) {
                buffer.append(c).append(part);
            } else if (endsWithChar(buffer, c) && endsWithChar(part, c)) {
                buffer.append(part.substring(1));
            } else {
                buffer.append(part);
            }
        }
        return buffer.toString();
    }

    /**
     * 连接字段路径
     *
     * @param parts 字段名
     * @return 字段路径
     */
    public static String concatFieldPaths(String... parts) {
        StringBuilder buffer = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.isEmpty()) {
                continue;
            }
            if (buffer.length() == 0) {
                buffer.append(part);
            } else if (StringTools.startsWithChar(part, '[')) {
                buffer.append(part);
            } else {
                buffer.append('.').append(part);
            }
        }
        return buffer.length() == 0 ? null : buffer.toString();
    }

    /** 是不是以指定字符开头 **/
    public static boolean startsWithChar(CharSequence string, char c) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return c == string.charAt(0);
    }

    /** 是不是以指定字符结尾 **/
    public static boolean endsWithChar(CharSequence string, char c) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return c == string.charAt(string.length() - 1);
    }

    /**
     * 指定字符串是不是以空白字符开头
     *
     * @param string 指定字符串
     * @return 是不是以空白字符开头
     * @since 5.0.0
     */
    public static boolean startsWithAsciiWhitespace(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isAsciiWhitespace(string.charAt(0));
    }

    /**
     * 指定字符串是不是以空白字符结尾
     *
     * @param string 指定字符串
     * @return 是不是以空白字符结尾
     * @since 5.0.0
     */
    public static boolean endsWithAsciiWhitespace(CharSequence string) {
        if (string == null || string.length() == 0) {
            return false;
        }
        return isAsciiWhitespace(string.charAt(string.length() - 1));
    }

    /**
     * 是不是英文空白字符<br>
     * 不能用Character.isWhitespace(' '); 因为中文空格也会返回true
     *
     * @param c 指定字符
     * @return 是不是空白字符
     * @since 5.0.0
     */
    public static boolean isAsciiWhitespace(char c) {
        // \r=CARRIAGE RETURN,回到行首; \n=LINE FEED,换行; \t=HORIZONTAL TABULATION,水平制表位
        // \f=FORM FEED,换页, 这个不作处理, 相当于一个不可见字符
        return c == ' ' || c == '\t' || c == '\r' || c == '\n';
    }

    /**
     * 指定字符串是否全是英文空白字符
     *
     * @param string 指定字符串
     * @return 是不是空白字符串
     * @since 5.2.0
     */
    public static boolean isAsciiWhitespace(CharSequence string) {
        if (string == null) {
            return true;
        }
        for (int i = 0; i < string.length(); i++) {
            if (!isAsciiWhitespace(string.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** 删除左右两侧空白字符 **/
    public static String trim(String string) {
        return trimLeftRight(string, true, true);
    }

    /** 删除左侧空白字符 **/
    public static String trimLeft(String string) {
        return trimLeftRight(string, true, false);
    }

    /** 删除右侧空白字符 **/
    public static String trimRight(String string) {
        return trimLeftRight(string, false, true);
    }

    private static String trimLeftRight(String string, boolean trimLeft, boolean trimRight) {
        if (string == null || string.length() == 0) {
            return string;
        }

        int size = string.length();
        int start = 0;
        char[] chars = string.toCharArray();

        int end = size;
        if (trimLeft) {
            while ((start < end) && (chars[start] <= ' ')) {
                start++;
            }
        }
        if (trimRight) {
            while ((start < end) && (chars[end - 1] <= ' ')) {
                end--;
            }
        }
        return ((start > 0) || (end < size)) ? string.substring(start, end) : string;
    }

    /**
     * 删除左右两侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     */
    public static String trimLeftRight(String string, char... chars) {
        return removeLeftRight(string, true, true, chars);
    }

    /**
     * 删除左侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     */
    public static String trimLeft(String string, char... chars) {
        return removeLeftRight(string, true, false, chars);
    }

    /**
     * 删除右侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     */
    public static String trimRight(String string, char... chars) {
        return removeLeftRight(string, false, true, chars);
    }

    /**
     * 删除左右两侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     * @deprecated 方法名含义不明确, 改为removeLeftRight(String string, char... chars)
     */
    @Deprecated
    public static String remove(String string, char... chars) {
        return trimLeftRight(string, chars);
    }

    /**
     * 删除左右两侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     * @deprecated 与removeLeftRight(string, int, int)冲突, 改为trimLeftRight(String string, char... chars)
     */
    @Deprecated
    public static String removeLeftRight(String string, char... chars) {
        return removeLeftRight(string, true, true, chars);
    }

    /**
     * 删除左侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     * @deprecated 与removeLeft(string, int)冲突, 改为trimLeft(String string, char... chars)
     */
    @Deprecated
    public static String removeLeft(String string, char... chars) {
        return removeLeftRight(string, true, false, chars);
    }

    /**
     * 删除右侧的指定字符
     *
     * @param string 原文本
     * @param chars 待删除的字符
     * @return 删除后的字符串
     * @deprecated 与removeRight(string, int)冲突, 改为trimRight(String string, char... chars)
     */
    @Deprecated
    public static String removeRight(String string, char... chars) {
        return removeLeftRight(string, false, true, chars);
    }

    private static String removeLeftRight(String string, boolean left, boolean right, char... chars) {
        if (string == null) {
            return null;
        }
        char[] value = string.toCharArray();
        int length = value.length;
        int start = 0;

        if (left) {
            while ((start < length) && inArray(value[start], chars)) {
                start++;
            }
        }
        if (right) {
            while ((start < length) && inArray(value[length - 1], chars)) {
                length--;
            }
        }
        return ((start > 0) || (length < value.length)) ? string.substring(start, length) : string;
    }

    /**
     * 删除中间的字符
     *
     * @param string 原文本
     * @param start 左侧开始删除的数量(左侧保留的数量)
     * @param end 删除到右侧的位置(右侧保留的数量)
     * @return 删除后的字符串
     * @deprecated 方法名含义不明确, 改为removeMiddle(String string, int start, int end)
     */
    @Deprecated
    public static String remove(String string, int start, int end) {
        return removeMiddle(string, start, end);
    }

    /**
     * 删除中间的字符
     *
     * @param string 原文本
     * @param start 左侧开始删除的数量(左侧保留的数量)
     * @param end 删除到右侧的位置(右侧保留的数量)
     * @return 删除后的字符串
     * @since 5.2.2
     */
    public static String removeMiddle(String string, int start, int end) {
        if (string == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        if (start > 0) {
            buffer.append(string, 0, start);
        }
        if (end < string.length()) {
            buffer.append(string.substring(string.length() - end));
        }
        return buffer.toString();
    }

    /**
     * 删除左右两侧指定数量的字符
     *
     * @param string 原文本
     * @param left 左侧删除的数量
     * @param right 右侧删除的数量
     * @return 删除后的字符串
     */
    public static String removeLeftRight(String string, int left, int right) {
        if (string == null) {
            return null;
        }
        int length = string.length();
        if (left > length || right > length) {
            return "";
        }
        int start = Math.max(left, 0);
        int end = right <= 0 ? length : length - right;
        if (start >= end) {
            return "";
        }
        return string.substring(start, end);
    }

    /**
     * 删除前缀, 如果没有指定的前缀就返回原字符串<br>
     * removePrefix("userNameEquals", "userName") = "Equals"
     *
     * @param string 待处理的字符串
     * @param prefix 指定前缀
     * @return 处理后的字符串
     */
    public static String removePrefix(String string, String prefix) {
        if (string == null || prefix == null || !string.startsWith(prefix)) {
            return string;
        }
        if (string.length() < prefix.length()) {
            return "";
        }
        return string.substring(prefix.length());
    }

    /**
     * 删除后缀, 如果没有指定的后缀就返回原字符串<br>
     * removeSuffix("userNameEquals", "Equals") = "userName"
     *
     * @param string 待处理的字符串
     * @param suffix 指定后缀
     * @return 处理后的字符串
     */
    public static String removeSuffix(String string, String suffix) {
        if (string == null || suffix == null || !string.endsWith(suffix)) {
            return string;
        }
        int end = string.length() - suffix.length();
        if (end <= 0) {
            return "";
        }
        return string.substring(0, end);
    }

    /**
     * 删除前缀和后缀, 如果没有指定的前缀和后缀就返回原字符串<br>
     * removePrefixSuffix("userNameEquals", "user", "Equals") = "Name"
     *
     * @param string 待处理的字符串
     * @param prefix 指定前缀
     * @param suffix 指定后缀
     * @return 处理后的字符串
     * @since 5.2.2
     */
    public static String removePrefixSuffix(String string, String prefix, String suffix) {
        if (string == null || (prefix == null && suffix == null)) {
            return string;
        }
        int start = prefix == null || !string.startsWith(prefix) ? 0 : prefix.length();
        int end = suffix == null || !string.endsWith(suffix) ? string.length() : string.length() - suffix.length();
        if (start >= end) {
            return "";
        } else if (start == 0 && end == string.length()) {
            return string;
        } else {
            return string.substring(start, end);
        }
    }

    /**
     * 删除前缀(删除到最后一个指定字符为止)<br>
     * removePrefixAt("userName$Equals", '$') = "Equals"<br>
     * removePrefixAt("user$Name$Equals", '$') = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 处理后的字符串, 如果没有指定字符就返回源字符串
     */
    public static String removePrefixAt(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? string : string.substring(index + 1);
    }

    /**
     * 删除前缀(删除到最后一个指定字符串为止)<br>
     * removePrefixAt("userName$$Equals", "$$") = "Equals"<br>
     * removePrefixAt("user$$Name$$Equals","$$") = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 处理后的字符串, 如果没有指定字符串就返回源字符串
     * @since 5.1.0
     */
    public static String removePrefixAt(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? string : string.substring(index + c.length());
    }

    /**
     * 删除后缀(从第一个指定字符开始删除)<br>
     * removeSuffixAt("userName$Equals", '$') = "userName"<br>
     * removeSuffixAt("user$Name$Equals", '$') = "user"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 处理后的字符串, 如果没有指定字符就返回源字符串
     */
    public static String removeSuffixAt(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }

    /**
     * 删除后缀(从第一个指定字符串开始删除)<br>
     * removeSuffixAt("userName$$Equals", "$$") = "userName"<br>
     * removeSuffixAt("user$$Name$$Equals", "$$") = "user"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 处理后的字符串, 如果没有指定字符串就返回源字符串
     * @since 5.1.0
     */
    public static String removeSuffixAt(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }

    /**
     * 删除指定的子字符串<br>
     * 如: removeSubStrings("11223344", "22", "33") 输出 1144<br>
     *
     * @param string 源字符串
     * @param sub 待删除的字符串
     * @return 删除后的字符串
     */
    public static String removeSubStrings(String string, String... sub) {
        if (string == null || sub == null) {
            return string;
        }
        for (String s : sub) {
            string = removeSubString(string, s);
        }
        return string;
    }

    /**
     * 删除指定的子字符串<br>
     * 如: removeSubString("11223344", "22") 输出 113344<br>
     *
     * @param string 源字符串
     * @param sub 待删除的字符串
     * @return 删除后的字符串
     */
    public static String removeSubString(String string, String sub) {
        if (string == null || sub == null || sub.length() == 0) {
            return string;
        }
        StringBuilder buffer = new StringBuilder();
        int index = 0;
        int startIndex;
        while ((startIndex = string.indexOf(sub, index)) >= index) {
            if (index < startIndex) {
                buffer.append(string, index, startIndex);
            }
            index = startIndex + sub.length();
        }
        if (index < string.length()) {
            buffer.append(string.substring(index));
        }
        return buffer.toString();
    }

    /**
     * 删除指定的字符<br>
     * 如: removeChars("11223344", '2','3') 输出 1144<br>
     *
     * @param string 源字符串
     * @param chars 待删除的字符
     * @return 删除后的字符串
     */
    public static String removeChars(String string, char... chars) {
        if (string == null || chars == null || chars.length == 0) {
            return string;
        }
        StringBuilder buffer = new StringBuilder();
        char[] sources = string.toCharArray();
        for (char source : sources) {
            int index = -1;
            for (int j = 0; j < chars.length; j++) {
                if (source == chars[j]) {
                    index = j;
                    break;
                }
            }
            if (index < 0) {
                buffer.append(source);
            }
        }
        return buffer.toString();
    }

    /**
     * 删除成对的符号及包含在中间的内容<br>
     * 如: removeInPairedSymbol("111<!--xxx-->222<!--xxx-->333", "<!--", "-->") 输出 111222333<br>
     * 如: removeInPairedSymbol("111/&#42;xxx&#42;/222/&#42;xxx&#42;/333", "/&#42;", "&#42;/") 输出 111222333<br>
     *
     * @param string 源字符串
     * @param leftSymbol 左侧的符号
     * @param rightSymbol 右侧的符号
     * @return 删除后的字符串
     */
    public static String removeInPairedSymbol(String string, String leftSymbol, String rightSymbol) {
        if (string == null || leftSymbol == null || rightSymbol == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        int index = 0;
        int leftIndex;
        while ((leftIndex = string.indexOf(leftSymbol, index)) >= index) {
            if (index < leftIndex) {
                buffer.append(string, index, leftIndex);
            }
            int rightIndex = string.indexOf(rightSymbol, leftIndex);
            if (rightIndex < 0) {
                return buffer.toString();
            }
            index = rightIndex + rightSymbol.length();
        }
        if (index < string.length()) {
            buffer.append(string.substring(index));
        }
        return buffer.toString();
    }

    /**
     * 获取成对符号之间的内容<br>
     * 如: getSubstringInPairedSymbol("111<!--222-->333", "<!--", "-->") 输出 222<br>
     * 如: getSubstringInPairedSymbol("111/&#42;222&#42;/333", "/&#42;", "&#42;/") 输出 222<br>
     *
     * @param string 源字符串
     * @param leftSymbol 左侧的符号
     * @param rightSymbol 右侧的符号
     * @return 子字符串, 未找到符号时返回null
     * @since 5.0.0
     */
    public static String getSubstringInPairedSymbol(String string, String leftSymbol, String rightSymbol) {
        if (string == null || leftSymbol == null || rightSymbol == null) {
            return null;
        }
        int startIndex = string.indexOf(leftSymbol);
        if (startIndex < 0) {
            return null;
        }
        startIndex += leftSymbol.length();
        int endIndex = string.indexOf(rightSymbol, startIndex);
        if (endIndex < 0) {
            return null;
        }
        return string.substring(startIndex, endIndex);
    }

    /**
     * 获取前缀(遇到第一个指定字符为止)<br>
     * getPrefixAtFirst("userName$Equals", '$') = "userName"<br>
     * getSuffixAtFirst("userName$Equals", '$') = "Equals"<br>
     * getPrefixAtFirst("user$Name$Equals", '$') = "user"<br>
     * getSuffixAtFirst("user$Name$Equals", '$') = "Name$Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 前缀, 如果没有指定字符就返回源字符串
     * @since 5.7.240414
     */
    public static String getPrefixAtFirst(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }

    /**
     * 获取前缀(遇到最后一个指定字符为止)<br>
     * getPrefixAtLast("userName$Equals", '$') = "userName"<br>
     * getSuffixAtLast("userName$Equals", '$') = "Equals"<br>
     * getPrefixAtLast("user$Name$Equals", '$') = "user$Name"<br>
     * getSuffixAtLast("user$Name$Equals", '$') = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 前缀, 如果没有指定字符就返回源字符串
     * @since 5.7.240414
     */
    public static String getPrefixAtLast(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }


    /**
     * 获取前缀(从第一个指定字符开始)<br>
     * getPrefixAtFirst("userName$Equals", '$') = "userName"<br>
     * getSuffixAtFirst("userName$Equals", '$') = "Equals"<br>
     * getPrefixAtFirst("user$Name$Equals", '$') = "user"<br>
     * getSuffixAtFirst("user$Name$Equals", '$') = "Name$Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 后缀, 如果没有指定字符就返回null
     * @since 5.7.240414
     */
    public static String getSuffixAtFirst(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? null : string.substring(index + 1);
    }

    /**
     * 获取后缀(从最后一个指定字符开始)<br>
     * getPrefixAtLast("userName$Equals", '$') = "userName"<br>
     * getSuffixAtLast("userName$Equals", '$') = "Equals"<br>
     * getPrefixAtLast("user$Name$Equals", '$') = "user$Name"<br>
     * getSuffixAtLast("user$Name$Equals", '$') = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符
     * @return 后缀, 如果没有指定字符就返回null
     * @since 5.7.240414
     */
    public static String getSuffixAtLast(String string, char c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? null : string.substring(index + 1);
    }

    /**
     * 获取前缀(遇到第一个指定字符串为止)<br>
     * getPrefixAtFirst("userName$$Equals", "$$") = "userName"<br>
     * getSuffixAtFirst("userName$$Equals", "$$") = "Equals"<br>
     * getPrefixAtFirst("user$$Name$$Equals", "$$") = "user"<br>
     * getSuffixAtFirst("user$$Name$$Equals", "$$") = "Name$$Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 前缀, 如果没有指定字符就返回源字符串
     * @since 5.7.240414
     */
    public static String getPrefixAtFirst(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }

    /**
     * 获取前缀(遇到最后一个指定字符串为止)<br>
     * getPrefixAtLast("userName$$Equals", "$$") = "userName"<br>
     * getSuffixAtLast("userName$$Equals", "$$") = "Equals"<br>
     * getPrefixAtLast("user$$Name$$Equals", "$$") = "user$$Name"<br>
     * getSuffixAtLast("user$$Name$$Equals", "$$") = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 前缀, 如果没有指定字符就返回源字符串
     * @since 5.7.240414
     */
    public static String getPrefixAtLast(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? string : string.substring(0, index);
    }


    /**
     * 获取前缀(从第一个指定字符串开始)<br>
     * getPrefixAtFirst("userName$Equals", "$$") = "userName"<br>
     * getSuffixAtFirst("userName$Equals", "$$") = "Equals"<br>
     * getPrefixAtFirst("user$Name$Equals", "$$") = "user"<br>
     * getSuffixAtFirst("user$Name$Equals", "$$") = "Name$Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 后缀, 如果没有指定字符就返回null
     * @since 5.7.240414
     */
    public static String getSuffixAtFirst(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.indexOf(c);
        return index < 0 ? null : string.substring(index + c.length());
    }

    /**
     * 获取后缀(从最后一个指定字符串开始)<br>
     * getPrefixAtLast("userName$Equals", "$$") = "userName"<br>
     * getSuffixAtLast("userName$Equals", "$$") = "Equals"<br>
     * getPrefixAtLast("user$Name$Equals", "$$") = "user$Name"<br>
     * getSuffixAtLast("user$Name$Equals", "$$") = "Equals"<br>
     *
     * @param string 源字符串
     * @param c 指定字符串
     * @return 后缀, 如果没有指定字符就返回null
     * @since 5.7.240414
     */
    public static String getSuffixAtLast(String string, String c) {
        if (string == null) {
            return null;
        }
        int index = string.lastIndexOf(c);
        return index < 0 ? null : string.substring(index + c.length());
    }

    /**
     * 替换相同长度的前缀
     *
     * @param string 源字符串
     * @param prefix 新的前缀
     * @return 替换后的字符串
     */
    public static String replacePrefix(String string, String prefix) {
        if (string == null || prefix == null) {
            return string;
        }
        if (prefix.length() == 0 || string.length() < prefix.length()) {
            return string;
        }
        return prefix + removeLeftRight(string, prefix.length(), 0);
    }

    /**
     * 替换相同长度的后缀
     *
     * @param string 源字符串
     * @param suffix 新的后缀
     * @return 替换后的字符串
     */
    public static String replaceSuffix(String string, String suffix) {
        if (string == null || suffix == null) {
            return string;
        }
        if (suffix.length() == 0 || string.length() < suffix.length()) {
            return string;
        }
        return removeLeftRight(string, 0, suffix.length()) + suffix;
    }

    /**
     * 字符串替换(非正则)<br>
     * 例如: \t替换为空格, \r\n替换为\n<br>
     * StringTools.replace("abc\tdef\r\nxyz", "\t", " ", "\r\n", "\n");
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @return 替换后的字符串
     * @since 5.0.0
     */
    public static String replace(String string, String... patterns) {
        if (string == null || patterns == null || patterns.length == 0) {
            return string;
        }

        List<KeyString> list = parseReplaceKeyValue(patterns);
        if (list.isEmpty()) {
            return string;
        }

        StringBuilder buffer = new StringBuilder(string);
        doReplace(buffer, list);
        return buffer.toString();
    }

    /**
     * 字符串替换(非正则)<br>
     * 例如: \t替换为空格, \r\n替换为\n<br>
     * StringTools.replace("abc\tdef\r\nxyz", "\t", " ", "\r\n", "\n");
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @since 5.0.0
     */
    public static void replace(StringBuilder string, String... patterns) {
        if (string == null || patterns == null || patterns.length == 0) {
            return;
        }

        List<KeyString> list = parseReplaceKeyValue(patterns);
        if (list.isEmpty()) {
            return;
        }
        doReplace(string, list);
    }

    /**
     * 字符串替换(非正则)<br>
     * 例如: \t替换为空格, \r\n替换为\n<br>
     * StringTools.replace("abc\tdef\r\nxyz", "\t", " ", "\r\n", "\n");
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @since 5.0.0
     */
    public static void replace(StringBuffer string, String... patterns) {
        if (string == null || patterns == null || patterns.length == 0) {
            return;
        }
        List<KeyString> list = parseReplaceKeyValue(patterns);
        if (list.isEmpty()) {
            return;
        }
        doReplace(string, list);
    }

    /**
     * 字符串替换(非正则)
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @since 5.0.0
     */
    public static String replace(String string, List<KeyString> patterns) {
        if (string == null || string.length() == 0) {
            return string;
        }
        if (patterns == null || patterns.isEmpty()) {
            return string;
        }

        StringBuilder buffer = new StringBuilder(string);
        doReplace(buffer, patterns);
        return buffer.toString();
    }

    /**
     * 字符串替换(非正则)
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @since 5.0.0
     */
    public static void replace(StringBuilder string, List<KeyString> patterns) {
        if (string == null || string.length() == 0) {
            return;
        }
        if (patterns == null || patterns.isEmpty()) {
            return;
        }

        doReplace(string, patterns);
    }

    private static void doReplace(StringBuilder string, List<KeyString> patterns) {
        for (KeyString kv : patterns) {
            replace(string, kv.getKey(), kv.getValue());
        }
    }

    /**
     * 字符串替换(非正则)
     *
     * @param string 源字符串
     * @param patterns 替换规则
     * @since 5.0.0
     */
    public static void replace(StringBuffer string, List<KeyString> patterns) {
        if (string == null || string.length() == 0) {
            return;
        }
        if (patterns == null || patterns.isEmpty()) {
            return;
        }

        doReplace(string, patterns);
    }

    private static void doReplace(StringBuffer string, List<KeyString> patterns) {
        for (KeyString kv : patterns) {
            replace(string, kv.getKey(), kv.getValue());
        }
    }

    /**
     * 字符串替换(非正则)
     *
     * @param string 源字符串
     * @param pattern 替换规则
     * @param replacement 替换目标
     * @since 5.0.0
     */
    public static void replace(StringBuilder string, String pattern, String replacement) {
        if (string == null || string.length() == 0) {
            return;
        }
        if (pattern == null || pattern.isEmpty()) {
            return;
        }

        doReplace(string, pattern, replacement);
    }

    private static void doReplace(StringBuilder string, String pattern, String replacement) {
        int index = 0;
        while (true) {
            int nextIndex = string.indexOf(pattern, index);
            if (nextIndex < 0) {
                break;
            }
            if (replacement == null || replacement.isEmpty()) {
                string.delete(nextIndex, nextIndex + pattern.length());
                index = nextIndex;
            } else {
                string.replace(nextIndex, nextIndex + pattern.length(), replacement);
                index = nextIndex + replacement.length();
            }
        }
    }

    /**
     * 字符串替换(非正则)
     *
     * @param string 源字符串
     * @param pattern 替换规则
     * @param replacement 替换目标
     * @since 5.0.0
     */
    public static void replace(StringBuffer string, String pattern, String replacement) {
        if (string == null || string.length() == 0) {
            return;
        }
        if (pattern == null || pattern.isEmpty()) {
            return;
        }

        doReplace(string, pattern, replacement);
    }

    private static void doReplace(StringBuffer string, String pattern, String replacement) {
        if (pattern == null || pattern.isEmpty()) {
            return;
        }
        int index = 0;
        while (true) {
            int nextIndex = string.indexOf(pattern, index);
            if (nextIndex < 0) {
                break;
            }
            if (replacement == null || replacement.isEmpty()) {
                string.delete(nextIndex, pattern.length());
                index = nextIndex;
            } else {
                string.replace(nextIndex, nextIndex + pattern.length(), replacement);
                index = nextIndex + replacement.length();
            }
        }
    }

    private static List<KeyString> parseReplaceKeyValue(String... patterns) {
        if (patterns.length % 2 != 0) {
            throw new IllegalArgumentException("参数必须是键值对, 参数个数必须是2的倍数");
        }

        List<KeyString> list = new ArrayList<>();
        for (int i = 0; i < patterns.length; ) {
            list.add(new KeyString(patterns[i++], patterns[i++]));
        }

        return list;
    }

    private static boolean inArray(char c, char[] array) {
        for (char item : array) {
            if (c == item) {
                return true;
            }
        }
        return false;
    }

    /** 左侧补零 **/
    public static String pad(int number, int length) {
        return pad(String.valueOf(number), '0', true, length);
    }

    /** 左侧补零 **/
    public static String pad(long number, int length) {
        return pad(String.valueOf(number), '0', true, length);
    }

    /** 左侧补空格 **/
    public static String pad(String string, int length) {
        return pad(string, ' ', true, length);
    }

    /**
     * 左侧补字符<br>
     * pad("12345", '_', 10) 返回 _____12345<br>
     *
     * @param string 原字符串
     * @param c 补充的字符
     * @param length 目标长度
     * @return 目标字符串
     */
    public static String pad(String string, char c, int length) {
        return pad(string, c, true, length);
    }

    /**
     * 左侧或右侧补字符<br>
     * pad("12345", '_', false, 10) 返回 12345_____<br>
     *
     * @param string 原字符串
     * @param c 补充的字符
     * @param left 左侧补(true)还是右侧补(false)
     * @param length 目标长度
     * @return 目标字符串
     */
    public static String pad(String string, char c, boolean left, int length) {
        if (string == null || string.length() >= length) {
            return string;
        }

        char[] array = new char[length - string.length()];
        Arrays.fill(array, c);
        return left ? new String(array) + string : string + new String(array);
    }

    /**
     * 统计子字符串出现次数
     *
     * @param string 源字符串
     * @param substring 子字符串
     * @return 次数
     */
    public static int countSubstring(String string, String substring) {
        int count = 0;
        for (int i = 0; (i = string.indexOf(substring, i)) >= 0; i += substring.length()) {
            count++;
        }
        return count;
    }

    /**
     * 统计字符出现次数
     *
     * @param string 源字符串
     * @param character 目标字符
     * @return 次数
     */
    public static int countCharacter(String string, char character) {
        int count = 0;
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (c == character) {
                count++;
            }
        }
        return count;
    }

    /** 是不是肯定的 **/
    public static Boolean isPositive(String value, Boolean defValue) {
        if (value == null || value.length() == 0) {
            return defValue;
        } else {
            if (isExists(true, value, "Y", "yes", "true", "on", "1")) {
                return true;
            } else if (isExists(true, value, "N", "no", "false", "off", "0")) {
                return false;
            } else { // 配置了不能识别为boolean的字符串, 返回defValue
                return defValue;
            }
        }
    }

    /** 是不是否定的 **/
    public static Boolean isNegative(String value, Boolean defValue) {
        if (value == null || value.length() == 0) {
            return defValue;
        } else {
            if (isExists(true, value, "Y", "yes", "true", "on", "1")) {
                return false;
            } else if (isExists(true, value, "N", "no", "false", "off", "0")) {
                return true;
            } else { // 配置了不能识别为boolean的字符串, 返回defValue
                return defValue;
            }
        }
    }

    /**
     * 判断指定字符串是不是字段名称
     *
     * @param string 字符串
     * @return 是不是字段名称
     */
    public static boolean isFieldNames(String string) {
        if (string == null || string.isEmpty()) {
            return false;
        }
        if (string.charAt(0) == '.' || string.charAt(string.length() - 1) == '.') {
            return false;
        }
        String[] array = StringParser.splitFields(string);
        if (array == null || array.length == 0) {
            return false;
        }
        for (String item : array) {
            if (item.length() == 0 || !isFieldString(item)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isFieldString(CharSequence string) {
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (!isFieldChar(c)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是不是单词字符
     *
     * @param c 字符
     * @return 是不是单词字符
     */
    private static boolean isFieldChar(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9'
                // 支持这些特殊字符
                || c == '$' || c == '_' || c == '-' || c == ':' || c == '.';
    }

    /** 判断字符串是否存在数组中 **/
    public static boolean isExists(String string, String... strings) {
        return isExists(false, string, strings);
    }

    /** 判断字符串是否存在数组中 **/
    public static boolean isNotExists(String string, String... strings) {
        return !isExists(false, string, strings);
    }

    /** 判断字符串是否存在数组中 **/
    public static boolean isExists(boolean ignoreCase, String string, String... strings) {
        if (strings == null) {
            return false;
        }
        for (String i : strings) {
            if (i == null && string == null) {
                return true;
            } else if (ignoreCase) {
                if (i != null && i.equalsIgnoreCase(string)) {
                    return true;
                } else if (string != null && string.equalsIgnoreCase(i)) {
                    return true;
                }
            } else {
                if (i != null && i.equals(string)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 判断字符串是否存在数组中 **/
    public static boolean isNotExists(boolean ignoreCase, String string, String... strings) {
        return !isExists(ignoreCase, string, strings);
    }

    /**
     * 是否存在指定单词
     *
     * @param string 字符串
     * @param keyword 指定单词
     * @return 是否存在指定单词
     */
    public static boolean existsWord(CharSequence string, String keyword) {
        char[] schars = string.toString().toCharArray();
        char[] kchars = keyword.toCharArray();
        boolean lastIsWord = false; // 最后一个字符是不是词的边界
        boolean matches = false;
        for (int i = 0; i < schars.length; i++) {
            boolean currIsWord = isWordChar(schars[i]);
            if (matches && !currIsWord) {
                return true; // 前面全部匹配了, 遇到非单词, 返回true
            }
            matches = false;
            if (!lastIsWord && currIsWord) { // 前面不是单词, 开始遇到单词了
                matches = true; // 先假定可以匹配
                for (int k = 0; k < kchars.length; k++) {
                    if (schars[i + k] != kchars[k]) {
                        matches = false; // 遇到不匹配的char
                        break;
                    }
                }
                if (matches) {
                    i += kchars.length - 1;
                }
            }
            lastIsWord = currIsWord;
        }
        return matches;
    }

    /**
     * 判断字符是否以指定前缀开头<br>
     * <table>
     * <tr><th>方法</th><th>text="fail"</th><th>text="failed"</th><th>text="failCont"</th></tr>
     * <tr center><td right>startsWith(text, "fail")</td><td>true</td><td>true</td><td>true</td></tr>
     * <tr center><td right>startsWord(text, "fail")</td><td>true</td><td>false</td><td>true</td></tr>
     * </table>
     *
     * @param text 字符串
     * @param prefixes 前缀
     * @return 是否
     * @see #startsWord(String, String...)
     * @since 5.7.240330
     */
    public static boolean startsWith(String text, String... prefixes) {
        return doCheckStartsWith(text, false, prefixes);
    }

    /**
     * 判断字符是否以指定单词开头<br>
     * <table>
     * <tr><th>方法</th><th>text="fail"</th><th>text="failed"</th><th>text="failCont"</th></tr>
     * <tr center><td right>startsWith(text, "fail")</td><td>true</td><td>true</td><td>true</td></tr>
     * <tr center><td right>startsWord(text, "fail")</td><td>true</td><td>false</td><td>true</td></tr>
     * </table>
     *
     * @param text 字符串
     * @param words 单词
     * @return 是否
     * @see #startsWith(String, String...)
     * @since 5.7.240330
     */
    public static boolean startsWord(String text, String... words) {
        return doCheckStartsWith(text, true, words);
    }

    private static boolean doCheckStartsWith(String text, boolean word, String... prefixes) {
        if (text == null || prefixes == null) {
            return false;
        }
        for (String prefix : prefixes) {
            if (text.startsWith(prefix)) {
                if (!word) {
                    // 不按单词匹配, 直接返回true
                    return true;
                } else {
                    // 按单词匹配, 还需要继续判断
                    if (text.length() == prefix.length() || !Character.isLowerCase(text.charAt(prefix.length()))) {
                        // 长度一致 或 下个字符不是小写字母, 说明当前单词结束了, 返回true
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 判断字符是否以指定前缀结尾<br>
     * <table>
     * <tr><th>方法</th><th>text="FileId"</th><th>text="fileId"</th><th>text="profileId"</th></tr>
     * <tr center><td right>endsWith(text, "FieldId")</td><td>true</td><td>false</td><td>false</td></tr>
     * <tr center><td right>endsWord(text, "FieldId")</td><td>true</td><td>true</td><td>false</td></tr>
     * <tr center><td right>endsWith(text, "fieldId")</td><td>false</td><td>true</td><td>true</td></tr>
     * <tr center><td right>endsWord(text, "fieldId")</td><td colspan=3>同上(说明此方法使用小写word无效)</td></tr>
     * </table>
     *
     * @param text 字符串
     * @param suffixes 前缀
     * @return 是否
     * @see #endsWord(String, String...) 
     * @since 5.7.240330
     */
    public static boolean endsWith(String text, String... suffixes) {
        return doCheckEndsWith(text, false, suffixes);
    }

    /**
     * 判断字符是否以指定单词结尾<br>
     * <table>
     * <tr><th>方法</th><th>text="FileId"</th><th>text="fileId"</th><th>text="profileId"</th></tr>
     * <tr center><td right>endsWith(text, "FieldId")</td><td>true</td><td>false</td><td>false</td></tr>
     * <tr center><td right>endsWord(text, "FieldId")</td><td>true</td><td>true</td><td>false</td></tr>
     * <tr center><td right>endsWith(text, "fieldId")</td><td>false</td><td>true</td><td>true</td></tr>
     * <tr center><td right>endsWord(text, "fieldId")</td><td colspan=3>同上(说明此方法使用小写word无效)</td></tr>
     * </table>
     *
     * @param text 字符串
     * @param words 单词
     * @return 是否
     * @see #endsWith(String, String...)
     * @since 5.7.240330
     */
    public static boolean endsWord(String text, String... words) {
        return doCheckEndsWith(text, true, words);
    }

    private static boolean doCheckEndsWith(String text, boolean word, String... suffixes) {
        if (text == null || suffixes == null) {
            return false;
        }
        for (String suffix : suffixes) {
            if (!word) {
                if (text.endsWith(suffix)) {
                    // 不按单词匹配, 直接返回true
                    return true;
                }
            } else {
                // endsWord("fileId", "FileId")也返回true, 将"fileId"的首字母转换为大写再与"FileId"对比
                if (text.endsWith(suffix)
                        || (Character.toUpperCase(text.charAt(0)) + text.substring(1)).equals(suffix)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 隐藏手机号码邮箱或名字
     *
     * @param string 手机号码邮箱或名字
     * @return 隐藏后的字符串, 如: 139****1382, zh****ua@126.com, <br>
     * 黄山-〇山, 昆仑山-〇〇山, 黄山毛峰-〇〇毛峰
     */
    public static String hidden(String string) {
        if (string == null || string.length() == 0) {
            return string;
        }

        String ahide = "****";
        String uhide = "〇"; // \\u3007

        Matcher phone = PHONE.matcher(string);
        if (phone.matches()) {
            return phone.group(1) + ahide + phone.group(3);
        }

        Matcher email = EMAIL.matcher(string);
        if (email.matches()) {
            String prefix = email.group(1);
            String at = email.group(2);
            String suffix = email.group(3);
            return hiddenAscii(prefix, ahide) + at + suffix;
        }

        if (isAscii(string)) {
            return hiddenAscii(string, ahide);
        } else {
            if (string.length() == 1) {
                return uhide + string;
            }
            if (string.length() == 2) {
                return uhide + string.substring(string.length() - 1);
            } else if (string.length() == 3) {
                return uhide + uhide + string.substring(string.length() - 1);
            } else if (string.length() == 4) {
                return uhide + uhide + string.substring(string.length() - 2);
            } else if (string.length() == 5) {
                return uhide + uhide + string.substring(string.length() - 3);
            } else {
                return uhide + uhide + string.substring(string.length() - 4);
            }
        }
    }

    private static String hiddenAscii(String string, String hide) {
        if (string.length() >= 4) {
            return string.substring(0, 2) + hide + string.substring(string.length() - 2);
        } else if (string.length() >= 2) {
            return string.charAt(0) + hide + string.substring(1);
        } else {
            return string + hide + string;
        }
    }

    /**
     * 获取UTF8编码格式的长度<br>
     * 0-127长度为1, 如英文字符; 128~2047长度为2, 如ð; emoji为4, 如😎; 其他为3, 如中文字符
     *
     * @param string 字符串
     * @return 长度
     */
    public static int getUtf8Length(CharSequence string) {
        int count = 0;
        for (int i = 0, length = string.length(); i < length; i++) {
            char c = string.charAt(i);
            if (c <= 0x7F) {
                count++;
            } else if (c <= 0x7FF) {
                count += 2;
            } else if (Character.isHighSurrogate(c)) {
                count += 4;
                i++;
            } else {
                count += 3;
            }
        }
        return count;
    }

    /**
     * 如果全是大写字母, 则转换为小写字母
     *
     * @param name 待转换的名称
     * @return 转换后的名称
     * @deprecated 改为 {@link NamingTools#toLowerCaseIfAllUpperCase(String)}
     */
    @Deprecated
    public static String toLowerCaseIfAllUpperCase(String name) {
        return NamingTools.toLowerCaseIfAllUpperCase(name);
    }

    /**
     * 转换为驼峰命名法格式<br>
     * 如: user_name = userName, iuser_service = iuserService, i_user_service = iUserService
     *
     * @param name 待转换的名称
     * @return 驼峰命名法名称
     * @deprecated 改为 {@link NamingTools#toCamelString(String)}
     */
    @Deprecated
    public static String toCamelNaming(String name) {
        return NamingTools.toCamelString(name);
    }

    /**
     * 转换为驼峰命名法格式<br>
     * 如startsWithUpperCase=true时:<br>
     * user_name = UserName, iuser_service = IuserService, i_user_service = IUserService
     *
     * @param name 待转换的名称
     * @param startsWithUpperCase 是否以大写字母开头
     * @return 驼峰命名法名称
     * @deprecated 改为 {@link NamingTools#toCamelString(String, boolean)}
     */
    @Deprecated
    public static String toCamelNaming(String name, boolean startsWithUpperCase) {
        return NamingTools.toCamelString(name, startsWithUpperCase);
    }

    /**
     * 转换为下划线命名法格式<br>
     * 如: userName = user_name, SiteURL = site_url, IUserService = iuser_service<br>
     * user$Name = user$name, user_Name = user_name, user name = user_name, md5String = md5_string
     *
     * @param name 待转换的名称
     * @return 下划线命名法名称
     * @deprecated 改为 {@link NamingTools#toUnderlineString(String)}
     */
    @Deprecated
    public static String toUnderlineNaming(String name) {
        return NamingTools.toUnderlineString(name);
    }

    /**
     * <p>
     * Capitalizes a String changing the first letter to title case as per {@link Character#toTitleCase(char)}. No other
     * letters are changed.
     * </p>
     *
     * <p>
     * For a word based algorithm, see org.apache.commons.lang3.text.WordUtils.capitalize(String). A
     * {@code null} input String returns {@code null}.
     * </p>
     *
     * <pre>
     * StringTools.capitalize(null)  = null
     * StringTools.capitalize("")    = ""
     * StringTools.capitalize("cat") = "Cat"
     * StringTools.capitalize("cAt") = "CAt"
     * </pre>
     *
     * @param string the String to capitalize, may be null
     * @return the capitalized String, {@code null} if null String input
     * @since 2.0
     * @deprecated 改为 {@link NamingTools#capitalize(String)}
     */
    @Deprecated
    public static String capitalize(final String string) {
        return NamingTools.capitalize(string);
    }
}
