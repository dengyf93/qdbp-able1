package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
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
        if (rules != null && rules.length > 0) {
            for (String rule : rules) {
                this.matchers.add(parseMatcher(rule, true));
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

    private static final Parsers MATCHER_PARSER = new Parsers();

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @return StringMatcher
     * @see Parsers#parseMatcher(String)
     */
    public static StringMatcher parseMatcher(String rule) {
        VerifyTools.requireNotBlank(rule, "rule");
        return parseMatcher(rule, "equals");
    }

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @param strict 是否使用严格格式
     * @return StringMatcher
     * @see Parsers#parseMatcher(String, boolean)
     * @see Parsers#parseMatcher(String)
     */
    public static StringMatcher parseMatcher(String rule, boolean strict) {
        VerifyTools.requireNotBlank(rule, "rule");
        return MATCHER_PARSER.parseMatcher(rule, strict);
    }

    /**
     * 解析StringMatcher规则
     *
     * @param rule 匹配规则
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see Parsers#parseMatcher(String, String)
     * @see Parsers#parseMatcher(String)
     * @since 5.2.0
     */
    public static StringMatcher parseMatcher(String rule, String defaultMode) {
        VerifyTools.requireNotBlank(rule, "rule");
        return MATCHER_PARSER.parseMatcher(rule, defaultMode);
    }

    /**
     * 解析StringMatcher规则列表, 以逗号或换行符分隔
     *
     * @param rules 匹配规则列表
     * @param logicType 多个匹配规则使用and还是or关联
     * @return StringMatcher
     * @see Parsers#parseMatchers(String, LogicType)
     * @see Parsers#parseMatcher(String)
     * @since 5.2.0
     */
    public static StringMatcher parseMatchers(String rules, LogicType logicType) {
        VerifyTools.requireNotBlank(rules, "rules");
        return MATCHER_PARSER.parseMatchers(rules, logicType);
    }

    /**
     * 解析StringMatcher规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @param chars 分隔符
     * @return StringMatcher
     * @see Parsers#parseMatchers(String, LogicType, String, char...)
     * @see Parsers#parseMatcher(String)
     * @since 5.2.0
     */
    public static StringMatcher parseMatchers(String rules, LogicType logicType, String defaultMode, char... chars) {
        return MATCHER_PARSER.parseMatchers(rules, logicType, defaultMode, chars);
    }

    /**
     * 解析StringMatcher规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see Parsers#parseMatchers(List, LogicType, String)
     * @see Parsers#parseMatcher(String)
     * @since 5.4.10
     */
    public static StringMatcher parseMatchers(List<String> rules, StringMatcher.LogicType logicType,
            String defaultMode) {
        return MATCHER_PARSER.parseMatchers(rules, logicType, defaultMode);
    }

    /**
     * StringMatcher规则解析类
     *
     * @author zhaohuihua
     * @version 20220206
     */
    public static class Parsers {

        /** 按匹配模式解析的规则解析处理类 **/
        private final Map<String, List<ParserByMode>> modeParsers = new HashMap<>();
        /** 基础的规则解析处理类 **/
        private final List<ParserByBase> baseParsers = new ArrayList<>();

        public Parsers() {
            this(true);
        }

        public Parsers(boolean addDefaultParsers) {
            if (addDefaultParsers) {
                addParser(new SimpleParser());
            }
        }

        /** 增加规则解析处理类 **/
        public void addParser(ParserByBase parser) {
            this.baseParsers.add(parser);
            if (parser instanceof RecursiveParser) {
                ((RecursiveParser) parser).parsers = this;
            }
        }

        /** 增加规则解析处理类 **/
        public void addParser(ParserByMode parser) {
            String[] supports = parser.supportModes();
            if (supports == null || supports.length == 0) {
                return;
            }
            if (parser instanceof RecursiveParser) {
                ((RecursiveParser) parser).parsers = this;
            }
            for (String support : supports) {
                if (this.modeParsers.containsKey(support)) {
                    this.modeParsers.get(support).add(parser);
                } else {
                    List<ParserByMode> parsers = new ArrayList<>();
                    parsers.add(parser);
                    this.modeParsers.put(support, parsers);
                }
            }
        }

        /**
         * 解析StringMatcher规则<br>
         * rgp:或regexp:开头的解析为RegexpStringMatcher<br>
         * ant:开头的解析为AntStringMatcher<br>
         * eq:或equals:开头的解析为EqualsStringMatcher<br>
         * ctn:或contains:开头的解析为ContainsStringMatcher<br>
         * srt:或starts:开头的解析为StartsStringMatcher<br>
         * end:或ends:开头的解析为EndsStringMatcher<br>
         * 其余的解析为EqualsStringMatcher<br>
         *
         * @param rule 匹配规则
         * @return StringMatcher
         */
        public StringMatcher parseMatcher(String rule) {
            VerifyTools.requireNotBlank(rule, "rule");
            return parseMatcher(rule, "equals");
        }

        /**
         * 解析StringMatcher规则
         *
         * @param rule 匹配规则
         * @param strict 是否使用严格格式
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatcher(String rule, boolean strict) {
            VerifyTools.requireNotBlank(rule, "rule");
            return parseMatcher(rule, strict ? "equals" : "contains");
        }

        /**
         * 解析StringMatcher规则
         *
         * @param rule 匹配规则
         * @param defaultMode 默认匹配方式
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatcher(String rule, String defaultMode) {
            VerifyTools.requireNotBlank(rule, "rule");
            return parseMatcherWithExcludeParser(rule, defaultMode, null);
        }

        protected StringMatcher parseMatcherWithExcludeParser(String rule, String defaultMode, Object excludeParser) {
            StringMatcher matcher = doParseMatcherWithExcludeParser(rule, defaultMode, excludeParser);
            return matcher != null ? matcher : new FixedStringMatcher(false);
        }

        private StringMatcher doParseMatcherWithExcludeParser(String rule, String defaultMode, Object excludeParser) {
            // 先遍历判断解析器是否支持
            for (ParserByBase parser : this.baseParsers) {
                if (parser != null && parser != excludeParser && parser.supports(rule)) {
                    return parser.parse(rule, defaultMode);
                }
            }

            // 再按mode遍历解析器
            RuleInfo ruleInfo = parseRuleInfo(rule, defaultMode);
            String realRule = ruleInfo.rule;
            String realMode = ruleInfo.mode;
            Matches matchType = ruleInfo.matchType;
            if (realMode != null && modeParsers.containsKey(realMode)) {
                List<ParserByMode> parsers = modeParsers.get(realMode);
                // 从后往前匹配, 同一类型下, 后加入的优先级最高
                for (int i = parsers.size() - 1; i >= 0; i--) {
                    ParserByMode parser = parsers.get(i);
                    if (parser != null && parser != excludeParser) {
                        StringMatcher matcher = parser.parse(realRule, realMode, defaultMode, matchType);
                        if (matcher != null) {
                            return matcher;
                        }
                    }
                }
            }

            // 未找到解析器, 按EqualsStringMatcher处理
            return new EqualsStringMatcher(rule);
        }

        private RuleInfo parseRuleInfo(String rule, String defaultMode) {
            StringMatcher.Matches matchType = StringMatcher.Matches.Positive;
            StringAccess sa = new StringAccess(rule);
            String realMode = sa.skipWhitespace().readAscii();
            if (realMode == null) {
                return new RuleInfo(rule, defaultMode, matchType);
            }
            sa.skipWhitespace();
            if (!sa.isReadable()) {
                // 只有一个单词就到结尾了
                if (modeParsers.containsKey(realMode)) {
                    // 按无参数规则解析
                    return new RuleInfo(null, realMode, matchType);
                } else {
                    // realMode作为参数解析
                    return new RuleInfo(rule, defaultMode, matchType);
                }
            }
            char next = sa.readChar();
            if (next == '!') {
                matchType = StringMatcher.Matches.Negative;
                next = sa.skipWhitespace().readChar();
            }
            if (next != ':') {
                return new RuleInfo(rule, defaultMode, matchType);
            }
            sa.skipWhitespace();
            String realRule = sa.readToEnd();
            return new RuleInfo(realRule, realMode, matchType);
        }

        /**
         * 解析StringMatcher规则列表, 以逗号或换行符分隔
         *
         * @param rules 匹配规则列表
         * @param logicType 多个匹配规则使用and还是or关联
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(String rules, StringMatcher.LogicType logicType) {
            VerifyTools.requireNotBlank(rules, "rules");
            return parseMatchers(rules, logicType, "equals", ',', '\n');
        }

        /**
         * 解析StringMatcher规则列表<br>
         * 如: parseMatchers(rule, Logic.OR, "ant", '\n'); // 默认以ant规则匹配
         *
         * @param rules 匹配规则列表
         * @param defaultMode 默认匹配方式
         * @param chars 分隔符
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(String rules, StringMatcher.LogicType logicType, String defaultMode,
                char... chars) {
            VerifyTools.requireNotBlank(rules, "rules");
            if (chars == null || chars.length == 0) {
                chars = new char[] {'\n'};
            }
            List<String> list = StringTools.splits(rules, chars);
            return parseMatchers(list, logicType, defaultMode);
        }

        /**
         * 解析StringMatcher规则列表<br>
         * 如: parseMatchers(rule, Logic.OR, "ant", '\n'); // 默认以ant规则匹配
         *
         * @param rules 匹配规则列表
         * @param defaultMode 默认匹配方式
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(List<String> rules, StringMatcher.LogicType logicType,
                String defaultMode) {
            List<StringMatcher> matchers = new ArrayList<>();
            List<String> cleared = RuleTools.clearCommentLines(rules);
            for (String rule : cleared) {
                StringMatcher matcher = parseMatcher(rule, defaultMode);
                if (matcher != null) {
                    matchers.add(matcher);
                }
            }
            if (matchers.size() == 0) {
                return null;
            } else if (matchers.size() == 1) {
                return matchers.get(0);
            } else {
                return new WrapStringMatcher(logicType, matchers);
            }
        }
    }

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

    public static abstract class RecursiveParser {
        private Parsers parsers;

        public StringMatcher recursiveParse(String rule, String defaultMode) {
            return parsers.parseMatcherWithExcludeParser(rule, defaultMode, this);
        }

        public List<StringMatcher> recursiveParse(List<String> rules, String defaultMode) {
            List<StringMatcher> matchers = new ArrayList<>();
            for (String item : rules) {
                StringMatcher matcher = recursiveParse(item, defaultMode);
                if (matcher != null) {
                    matchers.add(matcher);
                }
            }
            return matchers;
        }
    }

    /**
     * 字符串匹配规则基础解析器
     *
     * @author zhaohuihua
     * @version 20220120
     */
    private static class SimpleParser implements ParserByMode {

        @Override
        public String[] supportModes() {
            List<String> types = new ArrayList<>();
            types.add("regexp");
            types.add("ant");
            types.add("equals");
            types.add("contains");
            types.add("starts");
            types.add("ends");

            types.add("rgp");
            types.add("eq");
            types.add("ctn");
            types.add("srt");
            types.add("end");
            return types.toArray(new String[] {});
        }

        @Override
        public StringMatcher parse(String rule, String mode, String defaultMode, Matches matchType) {
            if ("ant".equals(mode)) {
                return new AntStringMatcher(rule, true, matchType);
            } else if ("rgp".equals(mode) || "regexp".equals(mode)) {
                return new RegexpStringMatcher(rule, matchType);
            } else if ("eq".equals(mode) || "equals".equals(mode)) {
                return new EqualsStringMatcher(rule, matchType);
            } else if ("ctn".equals(mode) || "contains".equals(mode)) {
                return new ContainsStringMatcher(rule, matchType);
            } else if ("srt".equals(mode) || "starts".equals(mode)) {
                return new StartsStringMatcher(rule, matchType);
            } else if ("end".equals(mode) || "ends".equals(mode)) {
                return new EndsStringMatcher(rule, matchType);
            } else {
                return null;
            }
        }
    }

    private static class RuleInfo {
        private final String rule;
        private final String mode;
        private final Matches matchType;

        public RuleInfo(String rule, String mode, Matches matchType) {
            this.rule = rule;
            this.mode = mode;
            this.matchType = matchType;
        }
    }
}
