package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.able.matches.StringMatcher.Matches;

/**
 * 相等匹配
 *
 * @author zhaohuihua
 * @version 190601
 * @since 5.1.0
 */
public class EqualsFileMatcher extends BaseFileMatcher {

    /**
     * 构造函数
     * 
     * @param pattern 匹配规则
     * @param target 匹配目标, 是根据文件名还是文件路径进行比对
     */
    public EqualsFileMatcher(String pattern, Target target) {
        this(pattern, target, Matches.Positive);
    }

    /**
     * 构造函数
     * 
     * @param pattern 匹配规则
     * @param target 匹配目标, 是根据文件名还是文件路径进行比对
     * @param mode 匹配模式: Positive=肯定模式, 符合条件为匹配; Negative=否定模式, 不符合条件为匹配
     */
    public EqualsFileMatcher(String pattern, Target target, Matches mode) {
        super(new EqualsStringMatcher(pattern, mode), target);
    }

    public static EqualsFileMatcher ofNameMatches(String pattern) {
        return new EqualsFileMatcher(pattern, Target.FileName, Matches.Positive);
    }

    public static EqualsFileMatcher ofPathMatches(String pattern) {
        return new EqualsFileMatcher(pattern, Target.FilePath, Matches.Positive);
    }

    public static EqualsFileMatcher ofNameNotMatches(String pattern) {
        return new EqualsFileMatcher(pattern, Target.FileName, Matches.Negative);
    }

    public static EqualsFileMatcher ofPathNotMatches(String pattern) {
        return new EqualsFileMatcher(pattern, Target.FilePath, Matches.Negative);
    }
}
