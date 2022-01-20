package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * StringMatcher多规则的包装类
 *
 * @author zhaohuihua
 * @version 20200229
 */
public class WrapStringMatcher implements StringMatcher {

    private List<StringMatcher> matchers;
    /** 多个匹配规则使用and还是or关联 **/
    private LogicType logicType;

    public WrapStringMatcher(String... patterns) {
        this.logicType = LogicType.AND;
        this.addMatchers(patterns);
    }

    public WrapStringMatcher(LogicType logicType, String... patterns) {
        this.logicType = logicType;
        this.addMatchers(patterns);
    }

    public WrapStringMatcher(StringMatcher... matchers) {
        this.logicType = LogicType.AND;
        this.addMatcher(matchers);
    }

    public WrapStringMatcher(LogicType logicType, StringMatcher... matchers) {
        this.logicType = logicType;
        this.addMatcher(matchers);
    }

    @Override
    public boolean matches(String source) {
        if (this.matchers == null) {
            // matchers=null和matchers是空数组效果一致
            return this.logicType == LogicType.AND;
        }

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
        if (this.matchers == null || this.matchers.isEmpty()) {
            return "NULL";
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
        this.matchers = matchers;
    }

    /** 增加匹配规则 **/
    public void addMatchers(String... patterns) {
        if (this.matchers == null) {
            this.matchers = new ArrayList<>();
        }
        if (patterns != null && patterns.length > 0) {
            for (String pattern : patterns) {
                this.matchers.add(parseMatcher(pattern, true));
            }
        }
    }

    /** 增加匹配规则 **/
    public void addMatcher(StringMatcher... matchers) {
        if (this.matchers == null) {
            this.matchers = new ArrayList<>();
        }
        if (matchers != null && matchers.length > 0) {
            Collections.addAll(this.matchers, matchers);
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

    private static final Map<String, List<Parser>> MATCHER_PARSER = new HashMap<>();

    static {
        addMatcherParser(new SimpleStringMatcherParser());
    }

    /** 增加字符串匹配规则解析器 **/
    public static void addMatcherParser(Parser parser) {
        String[] supports = parser.supportTypes();
        for (String support : supports) {
            if (MATCHER_PARSER.containsKey(support)) {
                MATCHER_PARSER.get(support).add(parser);
            } else {
                List<Parser> parsers = new ArrayList<>();
                parsers.add(parser);
                MATCHER_PARSER.put(support, parsers);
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
     * @param pattern 匹配规则
     * @return StringMatcher
     */
    public static StringMatcher parseMatcher(String pattern) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        return parseMatcher(pattern, "equals");
    }

    /**
     * 解析StringMatcher规则<br>
     * rgp:或regexp:开头的解析为RegexpStringMatcher<br>
     * ant:开头的解析为AntStringMatcher<br>
     * eq:或equals:开头的解析为EqualsStringMatcher<br>
     * ctn:或contains:开头的解析为ContainsStringMatcher<br>
     * srt:或starts:开头的解析为StartsStringMatcher<br>
     * end:或ends:开头的解析为EndsStringMatcher<br>
     * 其余的, 严格模式下解析为EqualsStringMatcher, 否则解析为ContainsStringMatcher<br>
     *
     * @param pattern 匹配规则
     * @param strict 是否使用严格格式
     * @return StringMatcher
     */
    public static StringMatcher parseMatcher(String pattern, boolean strict) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        return parseMatcher(pattern, strict ? "equals" : "contains");
    }

    private static StringMatcher doParseMatcher(String pattern, String type, Matches matchType) {
        if (type == null || !MATCHER_PARSER.containsKey(type)) {
            return new EqualsStringMatcher(pattern, matchType);
        }
        List<Parser> parsers = MATCHER_PARSER.get(type);
        // 从后往前匹配, 后加入的优先级最高
        for (int i = parsers.size() - 1; i >= 0; i--) {
            Parser parser = parsers.get(i);
            StringMatcher matcher = parser.parse(pattern, type, matchType);
            if (matcher != null) {
                return matcher;
            }
        }
        return new EqualsStringMatcher(pattern, matchType);
    }

    /**
     * 解析StringMatcher规则<br>
     * rgp:或regexp:开头的解析为RegexpStringMatcher<br>
     * ant:开头的解析为AntStringMatcher<br>
     * eq:或equals:开头的解析为EqualsStringMatcher<br>
     * ctn:或contains:开头的解析为ContainsStringMatcher<br>
     * srt:或starts:开头的解析为StartsStringMatcher<br>
     * end:或ends:开头的解析为EndsStringMatcher<br>
     * 其余的, 使用defaultMode指定的匹配方式<br>
     *
     * @param pattern 匹配规则
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @since 5.2.0
     */
    public static StringMatcher parseMatcher(String pattern, String defaultMode) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        StringAccess sa = new StringAccess(pattern);
        String type = sa.skipWhitespace().readAscii();
        if (type == null) {
            return doParseMatcher(pattern, defaultMode, Matches.Positive);
        }
        Matches matchType = Matches.Positive;
        char next = sa.skipWhitespace().readChar();
        if (next == '!') {
            matchType = Matches.Negative;
            next = sa.skipWhitespace().readChar();
        }
        if (next != ':') {
            return doParseMatcher(pattern, defaultMode, Matches.Positive);
        }
        sa.skipWhitespace();
        String realPattern = sa.readToEnd();
        return doParseMatcher(realPattern, type, matchType);
    }

    /**
     * 解析StringMatcher规则列表, 以逗号或换行符分隔<br>
     * rgp:或regexp:开头的解析为RegexpStringMatcher<br>
     * ant:开头的解析为AntStringMatcher<br>
     * eq:或equals:开头的解析为EqualsStringMatcher<br>
     * ctn:或contains:开头的解析为ContainsStringMatcher<br>
     * srt:或starts:开头的解析为StartsStringMatcher<br>
     * end:或ends:开头的解析为EndsStringMatcher<br>
     * 其余的解析为EqualsStringMatcher<br>
     *
     * @param patterns 匹配规则列表
     * @param logicType 多个匹配规则使用and还是or关联
     * @return StringMatcher
     * @see WrapStringMatcher#parseMatcher(String, String)
     * @since 5.2.0
     */
    public static StringMatcher parseMatchers(String patterns, LogicType logicType) {
        VerifyTools.requireNotBlank(patterns, "patterns");
        return parseMatchers(patterns, logicType, "equals", ',', '\n');
    }

    /**
     * 解析StringMatcher规则列表<br>
     * 如: parseMatchers(pattern, Logic.OR, "ant", ',', '\n'); // 默认以ant规则匹配<br>
     * rgp:或regexp:开头的解析为RegexpStringMatcher<br>
     * ant:开头的解析为AntStringMatcher<br>
     * eq:或equals:开头的解析为EqualsStringMatcher<br>
     * ctn:或contains:开头的解析为ContainsStringMatcher<br>
     * srt:或starts:开头的解析为StartsStringMatcher<br>
     * end:或ends:开头的解析为EndsStringMatcher<br>
     * 其余的, 使用defaultMode指定的匹配方式<br>
     *
     * @param patterns 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @param chars 分隔符
     * @return StringMatcher
     * @see WrapStringMatcher#parseMatcher(String, String)
     * @since 5.2.0
     */
    public static StringMatcher parseMatchers(String patterns, LogicType logicType, String defaultMode, char... chars) {
        VerifyTools.requireNotBlank(patterns, "patterns");
        if (chars == null || chars.length == 0) {
            chars = new char[] {',', '\n'};
        }
        String[] array = StringTools.split(patterns, chars);
        List<StringMatcher> matchers = new ArrayList<>();
        for (String pattern : array) {
            if (VerifyTools.isNotBlank(pattern)) {
                matchers.add(parseMatcher(pattern, defaultMode));
            }
        }
        if (matchers.size() == 0) {
            return null;
        } else if (matchers.size() == 1) {
            return matchers.get(0);
        } else {
            return new WrapStringMatcher(logicType, ConvertTools.toArray(matchers, StringMatcher.class));
        }
    }

    /**
     * 基础字符串匹配规则解析器
     *
     * @author zhaohuihua
     * @version 20220120
     */
    private static class SimpleStringMatcherParser implements StringMatcher.Parser {

        public String[] supportTypes() {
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
        public StringMatcher parse(String pattern, String type, StringMatcher.Matches matchType) {
            VerifyTools.requireNotBlank(pattern, "pattern");
            if ("ant".equals(type)) {
                return new AntStringMatcher(pattern, true, matchType);
            } else if ("rgp".equals(type) || "regexp".equals(type)) {
                return new RegexpStringMatcher(pattern, matchType);
            } else if ("eq".equals(type) || "equals".equals(type)) {
                return new EqualsStringMatcher(pattern, matchType);
            } else if ("ctn".equals(type) || "contains".equals(type)) {
                return new ContainsStringMatcher(pattern, matchType);
            } else if ("srt".equals(type) || "starts".equals(type)) {
                return new StartsStringMatcher(pattern, matchType);
            } else if ("end".equals(type) || "ends".equals(type)) {
                return new EndsStringMatcher(pattern, matchType);
            } else {
                return null;
            }
        }
    }
}
