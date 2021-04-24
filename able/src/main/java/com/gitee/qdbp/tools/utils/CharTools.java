package com.gitee.qdbp.tools.utils;

/**
 * 字符工具类
 *
 * @author zhaohuihua
 * @version 140521
 */
public class CharTools {

    private CharTools() {
    }

    /**
     * 合并两个字符串数组
     * 
     * @param one 字符串数组1
     * @param two 字符串数组2
     * @return 合并后的数组
     */
    public static char[] concat(char[] one, char[] two) {
        char[] result;
        if (one == null || one.length == 0) {
            result = new char[two.length];
            System.arraycopy(two, 0, result, 0, two.length);
        } else if (two == null || two.length == 0) {
            result = new char[one.length];
            System.arraycopy(one, 0, result, 0, one.length);
        } else {
            result = new char[one.length + two.length];
            System.arraycopy(one, 0, result, 0, one.length);
            System.arraycopy(two, 0, result, one.length, two.length);
        }
        return result;
    }

    /**
     * 截取子字符串
     * 
     * @param src 原字符串
     * @param start 开始位置
     * @param end 结束位置
     * @return 子字符串
     */
    public static char[] subarray(char[] src, int start, int end) {
        if (end > src.length) {
            end = src.length;
        }
        if (start >= end) {
            return null;
        }
        int length = end - start;
        char[] dest = new char[length];
        System.arraycopy(src, start, dest, 0, length);
        return dest;
    }

    public static boolean isBlank(char c) {
        return c == ' ' || c == '\t' || c == '\r' || c == '\n';
    }

    public static boolean isTagName(char c) {
        return isWord(c) || inArray(c, "_-:");
    }

    public static boolean isAttrName(char c) {
        return isWord(c) || c == '-' || c == '_';
    }

    public static boolean isQuotes(char c) {
        return c == '\"' || c == '\'';
    }

    public static boolean isNewLine(char c) {
        return c == '\r' || c == '\n';
    }

    private static boolean isWord(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9';
    }

    private static boolean inArray(char c, String string) {
        char[] array = string.toCharArray();
        for (char i : array) {
            if (c == i) {
                return true;
            }
        }
        return false;
    }
}
