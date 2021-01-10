package com.gitee.qdbp.tools.utils;

import java.util.LinkedList;
import java.util.List;
import com.gitee.qdbp.able.matches.StringMatcher;

/**
 * copy form ch.qos.logback.core.helpers.ThrowableToStringArray<br>
 * 增加按类名过滤的功能:<br>
 * ThrowableToStrings.convert(e, new StartsStringMatcher("com.gitee.qdbp"));<br>
 *
 * @author zhaohuihua
 * @version 20200428
 */
public class ThrowableToStrings {

    private static final String CAUSED_BY = "Caused by: ";

    public static List<String> convert(Throwable t) {
        return convert(t, null);
    }

    public static List<String> convert(Throwable t, StringMatcher matcher) {
        List<String> strList = new LinkedList<String>();
        extract(strList, t, null, matcher);
        return strList;
    }

    private static void extract(List<String> strList, Throwable t, StackTraceElement[] parentSTE, 
            StringMatcher matcher) {

        StackTraceElement[] ste = t.getStackTrace();
        final int numberOfcommonFrames = findNumberOfCommonFrames(ste, parentSTE);

        strList.add(formatFirstLine(t, parentSTE));
        int size = 0;
        for (int i = 0; i < (ste.length - numberOfcommonFrames); i++) {
            // size<1, 保留报错的那一行信息
            if (matcher == null || size < 1 || matcher.matches(ste[i].getClassName())) {
                strList.add("\tat " + ste[i].toString());
                size++;
            }
        }

        // if (numberOfcommonFrames != 0) {
        //     strList.add("\t... " + numberOfcommonFrames + " common frames omitted");
        // }

        Throwable cause = t.getCause();
        if (cause != null) {
            extract(strList, cause, ste, matcher);
        }
    }

    private static String formatFirstLine(Throwable t, StackTraceElement[] parentSTE) {
        String prefix = "";
        if (parentSTE != null) {
            prefix = CAUSED_BY;
        }

        String result = prefix + t.getClass().getName();
        if (t.getMessage() != null) {
            result += ": " + t.getMessage();
        }
        return result;
    }

    private static int findNumberOfCommonFrames(StackTraceElement[] ste, StackTraceElement[] parentSTE) {
        if (parentSTE == null) {
            return 0;
        }

        int steIndex = ste.length - 1;
        int parentIndex = parentSTE.length - 1;
        int count = 0;
        while (steIndex >= 0 && parentIndex >= 0) {
            if (ste[steIndex].equals(parentSTE[parentIndex])) {
                count++;
            } else {
                break;
            }
            steIndex--;
            parentIndex--;
        }
        return count;
    }

}
