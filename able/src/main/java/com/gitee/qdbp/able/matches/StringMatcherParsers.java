package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.able.matches.StringMatcher.LogicType;
import com.gitee.qdbp.able.matches.StringMatcher.Matches;
import com.gitee.qdbp.able.matches.StringMatcher.Parser;
import com.gitee.qdbp.able.matches.StringMatcher.ParserByBase;
import com.gitee.qdbp.able.matches.StringMatcher.ParserByMode;
import com.gitee.qdbp.able.matches.WrapStringMatcher.FixedStringMatcher;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * StringMatcher规则解析类
 *
 * @author zhaohuihua
 * @version 20220206
 */
public class StringMatcherParsers {

    /** 基础规则解析器实例 **/
    public static StringMatcherParsers base() {
        return Instance.base();
    }

    /** 简单解析器实例, 仅支持可由逗号分隔的简单规则 **/
    public static StringMatcherParsers simple() {
        return Instance.simple();
    }

    /** 基础的规则解析处理类 **/
    private final List<ParserByBase> baseParsers = new ArrayList<>();
    /** 按匹配模式解析的规则解析处理类 **/
    private final Map<String, List<ParserByMode>> modeParsers = new HashMap<>();
    /** 修改状态 **/
    private final ModifyStatus modifyStatus = new ModifyStatus();

    /** 构造函数 **/
    public StringMatcherParsers() {
        this(true, true);
    }

    /** 构造函数 **/
    public StringMatcherParsers(boolean addBaseParsers) {
        this(addBaseParsers, addBaseParsers);
    }

    /** 构造函数 **/
    public StringMatcherParsers(boolean addBaseParsers, boolean addAndParsers) {
        if (addBaseParsers) {
            addParser(new BaseParser());
        }
        if (addAndParsers) {
            addParser(new AndMatcherParser());
        }
    }

    /** 设置修改状态 **/
    public StringMatcherParsers setModifiable(boolean modifiable) {
        this.modifyStatus.setModifiable(modifiable);
        return this;
    }

    /** 增加规则解析处理类 **/
    public StringMatcherParsers addParser(ParserByBase parser) {
        this.modifyStatus.checkModifiable();
        this.baseParsers.add(parser);
        if (parser instanceof RecursiveParser) {
            ((RecursiveParser) parser).parsers = this;
        }
        return this;
    }

    /** 增加规则解析处理类 **/
    public StringMatcherParsers addParser(ParserByMode parser) {
        this.modifyStatus.checkModifiable();
        String[] supports = parser.supportModes();
        if (supports == null || supports.length == 0) {
            return this;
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
        return this;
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

    protected StringMatcher parseMatcherWithExcludeParser(String rule, String defaultMode, Parser excludeParser) {
        StringMatcher matcher = doParseMatcherWithExcludeParser(rule, defaultMode, excludeParser);
        return matcher != null ? matcher : new FixedStringMatcher(false);
    }

    private StringMatcher doParseMatcherWithExcludeParser(String rule, String defaultMode, Parser excludeParser) {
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
     * 解析StringMatcher规则列表, 以换行符分隔
     *
     * @param rules 匹配规则列表
     * @param logicType 多个匹配规则使用AND还是OR关联
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseMatchers(String rules, LogicType logicType) {
        VerifyTools.requireNotBlank(rules, "rules");
        return parseMatchers(rules, logicType, "equals", '\n');
    }

    /**
     * 解析StringMatcher规则列表<br>
     * 如: parseMatchers(rule, Logic.OR, "ant", '\n'); // 默认以ant规则匹配
     *
     * @param rules 匹配规则列表
     * @param logicType 多个匹配规则使用AND还是OR关联
     * @param defaultMode 默认匹配方式
     * @param chars 分隔符
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseMatchers(String rules, LogicType logicType, String defaultMode,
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
     * 如: parseMatchers(rules, Logic.OR, "ant"); // 默认以ant规则匹配
     *
     * @param rules 匹配规则列表
     * @param logicType 多个匹配规则使用AND还是OR关联
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseMatchers(List<String> rules, LogicType logicType, String defaultMode) {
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

    /**
     * 解析StringMatcher规则列表, 以换行符分隔, 多个匹配规则使用OR关联
     *
     * @param rules 匹配规则列表
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseOrMatchers(String rules) {
        VerifyTools.requireNotBlank(rules, "rules");
        return parseMatchers(rules, LogicType.OR, "equals", '\n');
    }

    /**
     * 解析StringMatcher规则列表<br>
     * 如: parseMatchers(rule, "ant", '\n'); // 默认以ant规则匹配
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @param chars 分隔符
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseOrMatchers(String rules, String defaultMode, char... chars) {
        VerifyTools.requireNotBlank(rules, "rules");
        return parseMatchers(rules, LogicType.OR, defaultMode, chars);
    }

    /**
     * 解析StringMatcher规则列表<br>
     * 如: parseMatchers(rule, "ant", '\n'); // 默认以ant规则匹配
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认匹配方式
     * @return StringMatcher
     * @see #parseMatcher(String)
     */
    public StringMatcher parseOrMatchers(List<String> rules, String defaultMode) {
        return parseMatchers(rules, LogicType.OR, defaultMode);
    }

    /**
     * 简单解析器, 仅支持可由逗号分隔的简单规则
     *
     * @author zhaohuihua
     * @version 20240324
     */
    public static class SimpleParsers extends StringMatcherParsers {

        /** 构造函数 **/
        public SimpleParsers() {
            super(true, true);
        }

        /** 构造函数 **/
        public SimpleParsers(boolean addBaseParsers) {
            super(addBaseParsers, addBaseParsers);
        }

        /** 构造函数 **/
        public SimpleParsers(boolean addBaseParsers, boolean addAndParsers) {
            super(addBaseParsers, addAndParsers);
        }

        protected List<String> parseSimpleValues(Collection<String> rules) {
            Set<String> temp = new LinkedHashSet<>();
            for (String item : rules) {
                if (VerifyTools.isNoneBlank(item)) {
                    temp.addAll(StringTools.splits(item, ',', '\n'));
                }
            }
            return new ArrayList<>(temp);
        }

        /**
         * 解析StringMatcher规则列表, 以逗号或换行符分隔
         *
         * @param rules 匹配规则列表
         * @param logicType 多个匹配规则使用AND还是OR关联
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(String rules, LogicType logicType) {
            VerifyTools.requireNotBlank(rules, "rules");
            return super.parseMatchers(rules, logicType, "equals", ',', '\n');
        }

        /**
         * 解析StringMatcher规则列表<br>
         * 如: parseMatchers(rule, Logic.OR, "ant", '\n'); // 默认以ant规则匹配
         *
         * @param rules 匹配规则列表
         * @param logicType 多个匹配规则使用AND还是OR关联
         * @param defaultMode 默认匹配方式
         * @param chars 分隔符
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(String rules, LogicType logicType, String defaultMode,
                char... chars) {
            VerifyTools.requireNotBlank(rules, "rules");
            if (chars == null || chars.length == 0) {
                chars = new char[] {',', '\n'};
            }
            return super.parseMatchers(rules, logicType, defaultMode, chars);
        }

        /**
         * 解析StringMatcher规则列表<br>
         * 如: parseMatchers(rule, Logic.OR, "ant", '\n'); // 默认以ant规则匹配
         *
         * @param rules 匹配规则列表
         * @param logicType 多个匹配规则使用AND还是OR关联
         * @param defaultMode 默认匹配方式
         * @return StringMatcher
         * @see #parseMatcher(String)
         */
        public StringMatcher parseMatchers(List<String> rules, LogicType logicType, String defaultMode) {
            List<String> splits = parseSimpleValues(rules);
            return super.parseMatchers(splits, logicType, defaultMode);
        }

        /** 设置修改状态 **/
        public SimpleParsers setModifiable(boolean modifiable) {
            super.setModifiable(modifiable);
            return this;
        }

        /** 增加规则解析处理类 **/
        public SimpleParsers addParser(ParserByBase parser) {
            super.addParser(parser);
            return this;
        }

        /** 增加规则解析处理类 **/
        public SimpleParsers addParser(ParserByMode parser) {
            super.addParser(parser);
            return this;
        }
    }


    /**
     * 可递归的解析器
     *
     * @author zhaohuihua
     * @version 20220120
     */
    public static abstract class RecursiveParser implements Parser {
        private StringMatcherParsers parsers;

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
     * 支持使用&&表示且关系的解析器
     *
     * @author zhaohuihua
     * @version 20240322
     */
    public static class AndMatcherParser extends RecursiveParser implements ParserByBase {

        @Override
        public boolean supports(String rule) {
            return rule.contains("&&");
        }

        @Override
        public StringMatcher parse(String rule, String defaultMode) {
            List<String> rules = StringTools.splits(rule, "&&");
            List<StringMatcher> matchers = recursiveParse(rules, defaultMode);
            if (matchers.size() == 0) {
                return null;
            } else if (matchers.size() == 1) {
                return matchers.get(0);
            } else {
                return new WrapStringMatcher(StringMatcher.LogicType.AND, matchers);
            }
        }
    }

    /**
     * 字符串匹配规则基础解析器
     *
     * @author zhaohuihua
     * @version 20220120
     */
    private static class BaseParser implements ParserByMode {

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

    /**
     * StringMatcher规则解析器实例
     *
     * @author zhaohuihua
     * @version 20240324
     */
    private static class Instance {

        /** 基础解析器 **/
        private static StringMatcherParsers BASE;

        /** 基础解析器 **/
        public static StringMatcherParsers base() {
            if (BASE == null) {
                BASE = BaseInstanceFactory.INSTANCE;
            }
            return BASE;
        }

        /** 简单解析器, 仅支持可由逗号分隔的简单规则 **/
        private static SimpleParsers SIMPLE;

        /** 基础解析器 **/
        public static SimpleParsers simple() {
            if (SIMPLE == null) {
                SIMPLE = SimpleInstanceFactory.INSTANCE;
            }
            return SIMPLE;
        }
    }

    private static class BaseInstanceFactory {
        private static final StringMatcherParsers INSTANCE = new StringMatcherParsers().setModifiable(false);
    }

    private static class SimpleInstanceFactory {
        private static final SimpleParsers INSTANCE = new SimpleParsers().setModifiable(false);
    }
}