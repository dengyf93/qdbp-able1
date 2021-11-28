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
}