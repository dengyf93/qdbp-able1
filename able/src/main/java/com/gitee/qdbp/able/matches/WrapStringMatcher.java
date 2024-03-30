package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * StringMatcher多规则的包装类
 *
 * @author zhaohuihua
 * @version 20200229
 */
public class WrapStringMatcher implements StringMatcher {

    /** 多个匹配规则使用and还是or关联 **/
    private LogicType logicType;
    private final List<StringMatcher> matchers = new ArrayList<>();

    public WrapStringMatcher(String... rules) {
        this.logicType = LogicType.AND;
        this.addMatchers(rules);
    }

    public WrapStringMatcher(LogicType logicType, String... rules) {
        this.logicType = logicType;
        this.addMatchers(rules);
    }

    public WrapStringMatcher(StringMatcher... matchers) {
        this.logicType = LogicType.AND;
        this.addMatchers(matchers);
    }

    public WrapStringMatcher(LogicType logicType, StringMatcher... matchers) {
        this.logicType = logicType;
        this.addMatchers(matchers);
    }

    public WrapStringMatcher(List<StringMatcher> matchers) {
        this.logicType = LogicType.AND;
        this.addMatchers(matchers);
    }

    public WrapStringMatcher(LogicType logicType, List<StringMatcher> matchers) {
        this.logicType = logicType;
        this.addMatchers(matchers);
    }

    @Override
    public boolean matches(String source) {
        for (StringMatcher matcher : this.matchers) {
            boolean matches = matcher.matches(source);
            if (this.logicType == LogicType.AND) {
                if (!matches) {
                    // AND说明必须所有的全部匹配才返回true, 那么遇到不匹配的就直接返回false
                    return false;
                }
            } else {
                if (matches) {
                    // OR说明只要有一个匹配就直接返回false
                    return true;
                }
            }
        }
        // 走到这里, 如果是AND, 说明全部匹配了; 如果是OR, 说明全部未匹配
        return this.logicType == LogicType.AND;
    }

    @Override
    public String toString() {
        if (this.matchers.isEmpty()) {
            return "{null}";
        }
        StringBuilder buffer = new StringBuilder();
        String logicType = this.logicType == null ? "OR" : this.logicType.name();
        for (StringMatcher matcher : this.matchers) {
            if (buffer.length() > 0) {
                buffer.append(' ').append(logicType).append(' ');
            }
            if (matcher instanceof WrapStringMatcher) {
                buffer.append(" ( ").append(matcher).append(" ) ");
            } else {
                buffer.append(matcher.toString());
            }
        }
        return buffer.toString();
    }

    /** 获取匹配规则 **/
    public List<StringMatcher> getMatchers() {
        return matchers;
    }

    /** 设置匹配规则 **/
    public void setMatchers(List<StringMatcher> matchers) {
        this.matchers.clear();
        this.addMatchers(matchers);
    }

    /** 增加匹配规则 **/
    private void addMatchers(String... rules) {
        if (rules != null) {
            for (String rule : rules) {
                this.matchers.add(StringMatcherParsers.base().parseMatcher(rule, true));
            }
        }
    }

    /** 增加匹配规则 **/
    public void addMatchers(StringMatcher... matchers) {
        if (matchers != null && matchers.length > 0) {
            Collections.addAll(this.matchers, matchers);
        }
    }

    /** 增加匹配规则 **/
    public void addMatchers(List<StringMatcher> matchers) {
        if (matchers != null && matchers.size() > 0) {
            this.matchers.addAll(matchers);
        }
    }

    /** 多个匹配规则使用and还是or关联 **/
    public LogicType getLogicType() {
        return logicType;
    }

    /** 多个匹配规则使用and还是or关联 **/
    public void setLogicType(LogicType logicType) {
        this.logicType = logicType;
    }

    private static final StringMatcherParsers BASE_PARSER = new StringMatcherParsers(true, false);
    private static final StringMatcherParsers SIMPLE_PARSER = new StringMatcherParsers.SimpleParsers(true, false);

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatcher(String)
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatcher(String rule) {
        return BASE_PARSER.parseMatcher(rule, "equals");
    }

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @param strict 是否使用严格格式
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatcher(String, boolean)
     * @see StringMatcherParsers#parseMatcher(String)
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatcher(String rule, boolean strict) {
        VerifyTools.requireNotBlank(rule, "rule");
        return BASE_PARSER.parseMatcher(rule, strict);
    }

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatcher(String, String)
     * @see StringMatcherParsers#parseMatcher(String)
     * @since 5.2.0
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatcher(String rule, String defaultMode) {
        VerifyTools.requireNotBlank(rule, "rule");
        return BASE_PARSER.parseMatcher(rule, defaultMode);
    }

    /**
     * 解析StringMatcher规则列表, 以逗号或换行符分隔
     *
     * @param rules 匹配规则列表
     * @param logicType 多个匹配规则使用and还是or关联
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatchers(String, LogicType)
     * @see StringMatcherParsers#parseMatcher(String)
     * @since 5.2.0
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatchers(String rules, LogicType logicType) {
        VerifyTools.requireNotBlank(rules, "rules");
        // 兼容以前的逻辑, SIMPLE以逗号或换行符分隔
        return SIMPLE_PARSER.parseMatchers(rules, logicType);
    }

    /**
     * 解析StringMatcher规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @param chars 分隔符
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatchers(String, LogicType, String, char...)
     * @see StringMatcherParsers#parseMatcher(String)
     * @since 5.2.0
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatchers(String rules, LogicType logicType, String defaultMode, char... chars) {
        return BASE_PARSER.parseMatchers(rules, logicType, defaultMode, chars);
    }

    /**
     * 解析StringMatcher规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see StringMatcherParsers#parseMatchers(List, LogicType, String)
     * @see StringMatcherParsers#parseMatcher(String)
     * @since 5.4.10
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static StringMatcher parseMatchers(List<String> rules, StringMatcher.LogicType logicType,
            String defaultMode) {
        return BASE_PARSER.parseMatchers(rules, logicType, defaultMode);
    }

    /**
     * StringMatcher规则解析类
     *
     * @author zhaohuihua
     * @version 20220206
     * @deprecated 改为 {@linkplain StringMatcherParsers}
     */
    @Deprecated
    public static class Parsers extends StringMatcherParsers {

        public Parsers() {
            super(true, false);
        }

        public Parsers(boolean addDefaultParsers) {
            super(addDefaultParsers, false);
        }

        /**
         * 解析StringMatcher规则列表, 以逗号或换行符分隔
         *
         * @param rules 匹配规则列表
         * @param logicType 多个匹配规则使用and还是or关联
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(String rules, LogicType logicType) {
            VerifyTools.requireNotBlank(rules, "rules");
            return parseMatchers(rules, logicType, "equals", ',', '\n');
        }
    }

    /** 固定返回成功或失败的匹配器 **/
    public static class FixedStringMatcher implements StringMatcher {

        private final boolean result;

        public FixedStringMatcher(boolean result) {
            this.result = result;
        }

        @Override
        public boolean matches(String source) {
            return result;
        }

        @Override
        public String toString() {
            return "Always" + (result ? "True" : "False");
        }
    }

    /**
     * StringMatcher规则解析类
     *
     * @author zhaohuihua
     * @version 20220206
     * @deprecated 改为 {@linkplain StringMatcherParsers.RecursiveParser}
     */
    @Deprecated
    public static abstract class RecursiveParser extends StringMatcherParsers.RecursiveParser {
    }
}
