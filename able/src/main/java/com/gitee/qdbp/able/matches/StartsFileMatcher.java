package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.able.matches.StringMatcher.Matches;

/**
 * 是否以指定字符串开头的匹配规则
 *
 * @author zhaohuihua
 * @version 20200830
 * @since 5.2.0
 */
public class StartsFileMatcher extends BaseFileMatcher {

    /**
     * 构造函数
     * 
     * @param pattern 匹配规则
     * @param target 匹配目标, 是根据文件名还是文件路径进行比对
     */
    public StartsFileMatcher(String pattern, Target target) {
        this(pattern, target, Matches.Positive);
    }

    /**
     * 构造函数
     * 
     * @param pattern 匹配规则
     * @param target 匹配目标, 是根据文件名还是文件路径进行比对
     * @param mode 匹配模式: Positive=肯定模式, 符合条件为匹配; Negative=否定模式, 不符合条件为匹配
     */
    public StartsFileMatcher(String pattern, Target target, Matches mode) {
        super(new StartsStringMatcher(pattern, mode), target);
    }

    public static StartsFileMatcher ofNameMatches(String pattern) {
        return new StartsFileMatcher(pattern, Target.FileName, Matches.Positive);
    }

    public static StartsFileMatcher ofPathMatches(String pattern) {
        return new StartsFileMatcher(pattern, Target.FilePath, Matches.Positive);
    }

    public static StartsFileMatcher ofNameNotMatches(String pattern) {
        return new StartsFileMatcher(pattern, Target.FileName, Matches.Negative);
    }

    public static StartsFileMatcher ofPathNotMatches(String pattern) {
        return new StartsFileMatcher(pattern, Target.FilePath, Matches.Negative);
    }
}
