package com.gitee.qdbp.tools.parse;

import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 内部解析工具类
 *
 * @author zhaohuihua
 * @version 20210502
 */
class ParserUtils {

    public static boolean isWrappedByCharMark(String string, char mark) {
        if (string == null) {
            return false;
        }
        string = string.trim();
        if (string.length() < 2) {
            return false;
        }
        if (string.charAt(0) != mark || string.charAt(string.length() - 1) != mark) {
            return false;
        }
        if (string.charAt(string.length() - 1) == '\\') {
            return false;
        }
        for (int i = 1, z = string.length() - 2; i < z; i++) {
            if (string.charAt(i) == mark && string.charAt(i - 1) != '\\') {
                return false;
            }
        }
        return true;
    }

    public static String unwrapQuotationMark(String string, char mark) {
        if (string == null) {
            return null;
        }
        string = StringTools.removeLeftRight(string.trim(), mark);
        StringBuilder buffer = new StringBuilder();
        for (int i = 0, z = string.length() - 1; i <= z; i++) {
            char c = string.charAt(i);
            if (c == '\\' && i < z) {
                char next = string.charAt(i + 1);
                if (next == '\'') {
                    buffer.append('\'');
                    i++;
                } else if (next == '"') {
                    buffer.append('"');
                    i++;
                } else if (next == '\\') {
                    buffer.append('\\');
                    i++;
                } else if (next == 'n') {
                    buffer.append('\n');
                    i++;
                } else if (next == 'r') {
                    buffer.append('\r');
                    i++;
                } else if (next == 't') {
                    buffer.append('\t');
                    i++;
                }
                continue;
            }
            buffer.append(c);
        }
        return buffer.toString();
    }
}
