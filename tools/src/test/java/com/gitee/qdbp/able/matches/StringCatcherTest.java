package com.gitee.qdbp.able.matches;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * StringCatcherTest
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class StringCatcherTest {

    public static void main(String[] args) {
        Pattern pattern = Pattern.compile("(?<number>\\d+)");
        Matcher matcher = pattern.matcher("aabbcc1122ddee33ff44");
        if (matcher.find()) {
            System.out.println(matcher.group("number"));
        }
    }
}
