package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;

/** 简单字符串替换处理类 **/
public class SimpleStringReplacer implements StringReplacer {
    private final String[] rules;

    public SimpleStringReplacer(String... rules) {
        this.rules = rules;
    }

    @Override
    public String replace(String source) {
        return StringTools.replace(source, rules);
    }

    @Override
    public String toString() {
        return "simple:" + ConvertTools.joinToString(rules, '|');
    }


    /**
     * 解析文本替换规则<br>
     * 格式: AA -- BB<br>
     *
     * @param pattern 规则内容
     * @return 规则对象
     */
    public static StringReplacer parseReplacer(String pattern) {
        return parseReplacer(pattern, " -- ");
    }

    /**
     * 解析文本替换规则<br>
     * 格式: AA -- BB<br>
     *
     * @param pattern 规则内容
     * @param delimiter 分隔符
     * @return 规则对象
     */
    public static StringReplacer parseReplacer(String pattern, String delimiter) {
        int splitIndex = pattern.indexOf(delimiter);
        if (splitIndex < 0) {
            return null;
        }
        String source = StringTools.trimRight(pattern.substring(0, splitIndex));
        String target = StringTools.trimLeft(pattern.substring(splitIndex + delimiter.length()));
        if ("{null}".equals(target)) {
            target = "";
        }
        return new SimpleStringReplacer(source, target);
    }
}