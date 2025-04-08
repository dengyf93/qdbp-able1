package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.IndentTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * StringReplacer多规则的包装类
 *
 * @author zhaohuihua
 * @version 20220206
 * @since 5.4.10
 */
public class WrapStringReplacer implements StringReplacer {

    private final List<StringReplacer> replacers = new ArrayList<>();

    public WrapStringReplacer(List<StringReplacer> replacers) {
        this.addReplacers(replacers);
    }

    public WrapStringReplacer(StringReplacer... replacers) {
        this.addReplacers(replacers);
    }

    @Override
    public String replace(String string) {
        String target = string;
        for (StringReplacer replacer : replacers) {
            if (replacer != null) {
                target = replacer.replace(target);
            }
        }
        return target;
    }

    @Override
    public String toString() {
        if (this.replacers.isEmpty()) {
            return "{null}";
        }
        StringBuilder buffer = new StringBuilder();
        for (StringReplacer matcher : this.replacers) {
            if (buffer.length() > 0) {
                buffer.append('\n');
            }
            if (matcher instanceof WrapStringReplacer) {
                String inner = IndentTools.space.tabAll(matcher.toString(), 1);
                buffer.append("(\n").append(inner).append("\n)");
            } else {
                buffer.append(matcher.toString());
            }
        }
        return buffer.toString();
    }

    /** 获取替换规则 **/
    public List<StringReplacer> getReplacers() {
        return replacers;
    }

    /** 设置替换规则 **/
    public void setReplacers(List<StringReplacer> replacers) {
        this.replacers.clear();
        this.addReplacers(replacers);
    }

    /** 增加替换规则 **/
    public void addReplacers(String... rules) {
        if (rules != null) {
            for (String rule : rules) {
                this.replacers.add(parseReplacer(rule));
            }
        }
    }

    /** 增加替换规则 **/
    public void addReplacers(StringReplacer... replacers) {
        if (replacers != null && replacers.length > 0) {
            Collections.addAll(this.replacers, replacers);
        }
    }

    /** 增加替换规则 **/
    public void addReplacers(List<StringReplacer> replacers) {
        if (replacers != null && replacers.size() > 0) {
            this.replacers.addAll(replacers);
        }
    }

    /** 解析成对的替换规则集合 **/
    // source -- target
    public static KeyString parseReplaceKeyValue(String rule, String delimiter) {
        int index = rule.indexOf(delimiter);
        if (index <= 0) {
            return null;
        }
        String source = StringTools.trimRight(rule.substring(0, index));
        String target = StringTools.trimLeft(rule.substring(index + delimiter.length()));
        if ("{null}".equals(target)) {
            target = "";
        } else if ("{space}".equals(target)) {
            target = " ";
        }
        return new KeyString(source, target);
    }

    /** 解析成对的替换规则集合 **/
    // source -- target
    public static Map<String, String> parseReplacePairs(String rules, char... chars) {
        VerifyTools.requireNotBlank(rules, "rules");
        if (chars == null || chars.length == 0) {
            chars = new char[] {'\n'};
        }
        Map<String, String> maps = new LinkedHashMap<>();
        List<String> lines = StringTools.splits(rules, chars);
        String delimiter = "--";
        for (String line : lines) {
            KeyString item = parseReplaceKeyValue(line, delimiter);
            if (item != null) {
                maps.put(item.getKey(), item.getValue());
            }
        }
        return maps;
    }

    private static final Parsers REPLACER_PARSER = new Parsers();

    /**
     * 解析文本替换规则
     *
     * @param rule 匹配规则
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacer(String rule) {
        VerifyTools.requireNotBlank(rule, "rule");
        return parseReplacer(rule, "regexp");
    }

    /**
     * 解析文本替换规则
     *
     * @param rule 匹配规则
     * @param defaultMode 默认替换方式
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacer(String, String)
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacer(String rule, String defaultMode) {
        VerifyTools.requireNotBlank(rule, "rule");
        return REPLACER_PARSER.parseReplacer(rule, defaultMode);
    }

    /**
     * 解析文本替换规则列表, 以逗号或换行符分隔
     *
     * @param rules 匹配规则列表
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacers(String)
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacers(String rules) {
        VerifyTools.requireNotBlank(rules, "rules");
        return REPLACER_PARSER.parseReplacers(rules);
    }

    /**
     * 解析文本替换规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认替换方式
     * @param chars 分隔符
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacers(String, String, char...)
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacers(String rules, String defaultMode, char... chars) {
        return REPLACER_PARSER.parseReplacers(rules, defaultMode, chars);
    }

    /**
     * 解析文本替换规则列表
     *
     * @param rules 匹配规则列表
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacers(List)
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacers(List<String> rules) {
        return REPLACER_PARSER.parseReplacers(rules);
    }

    /**
     * 解析文本替换规则列表
     *
     * @param rules 匹配规则列表
     * @param defaultMode 默认替换方式
     * @return StringReplacer
     * @see WrapStringReplacer.Parsers#parseReplacers(List, String)
     * @see WrapStringReplacer.Parsers#parseReplacer(String)
     */
    public static StringReplacer parseReplacers(List<String> rules, String defaultMode) {
        return REPLACER_PARSER.parseReplacers(rules, defaultMode);
    }

    /**
     * StringReplacer规则解析类
     *
     * @author zhaohuihua
     * @version 20220206
     */
    public static class Parsers {

        /** 按mode解析的规则解析处理类 **/
        private final Map<String, List<ParserByMode>> modeParsers = new HashMap<>();
        /** 基础的规则解析处理类 **/
        private final List<ParserByBase> baseParsers = new ArrayList<>();

        public Parsers() {
            this(true);
        }

        public Parsers(boolean addDefaultParsers) {
            if (addDefaultParsers) {
                addParser(new PairParser());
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
         * 解析文本替换规则<br>
         * // 年初现金替换为期初现金<br>
         * 年([初末])现金 -- 期$1现金<br>
         * // 分配股利、利润或偿付利息【所】支付的现金有时缺少“所”字<br>
         * (?<=所)支付的现金 -- 所支付的现金<br>
         *
         * @param rule 规则内容
         * @return 规则对象
         */
        public StringReplacer parseReplacer(String rule) {
            VerifyTools.requireNotBlank(rule, "rule");
            return parseReplacer(rule, "regexp");
        }

        /**
         * 解析文本替换规则
         *
         * @param rule 替换规则
         * @param defaultMode 默认替换方式
         * @return StringReplacer
         * @see #parseReplacer(String)
         */
        public StringReplacer parseReplacer(String rule, String defaultMode) {
            VerifyTools.requireNotBlank(rule, "rule");
            return parseReplacerWithExcludeParser(rule, defaultMode, null);
        }

        protected StringReplacer parseReplacerWithExcludeParser(String rule, String defaultMode, Parser excludeParser) {
            StringReplacer Replacer = doParseReplacerWithExcludeParser(rule, defaultMode, excludeParser);
            return Replacer != null ? Replacer : new NothingStringReplacer();
        }

        private StringReplacer doParseReplacerWithExcludeParser(String rule, String defaultMode, Parser excludeParser) {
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
            if (realMode != null && modeParsers.containsKey(realMode)) {
                List<ParserByMode> parsers = modeParsers.get(realMode);
                // 从后往前匹配, 同一类型下, 后加入的优先级最高
                for (int i = parsers.size() - 1; i >= 0; i--) {
                    ParserByMode parser = parsers.get(i);
                    if (parser != null && parser != excludeParser) {
                        StringReplacer replacer = parser.parse(realRule, realMode, defaultMode);
                        if (replacer != null) {
                            return replacer;
                        }
                    }
                }
            }

            // 未找到解析器, 按RegexpStringReplacer处理
            return RegexpStringReplacer.parseReplacer(rule);
        }

        private RuleInfo parseRuleInfo(String rule, String defaultMode) {
            StringAccess sa = new StringAccess(rule);
            String realMode = sa.skipWhitespace().readAscii();
            if (realMode == null) {
                return new RuleInfo(rule, defaultMode);
            }
            sa.skipWhitespace();
            if (!sa.isReadable()) {
                // 只有一个单词就到结尾了
                if (modeParsers.containsKey(realMode)) {
                    // 按无参数规则解析
                    return new RuleInfo(null, realMode);
                } else {
                    // realMode作为参数解析
                    return new RuleInfo(rule, defaultMode);
                }
            }
            char next = sa.readChar();
            if (next != ':') {
                return new RuleInfo(rule, defaultMode);
            }
            sa.skipWhitespace();
            String realRule = sa.readToEnd();
            return new RuleInfo(realRule, realMode);
        }

        /**
         * 解析文本替换规则列表, 以逗号或换行符分隔
         *
         * @param rules 替换规则列表
         * @return StringReplacer
         * @see #parseReplacer(String)
         */
        public StringReplacer parseReplacers(String rules) {
            VerifyTools.requireNotBlank(rules, "rules");
            return parseReplacers(rules, "regexp", '\n');
        }

        /**
         * 解析文本替换规则列表
         *
         * @param rules 替换规则列表
         * @param defaultMode 默认替换方式
         * @param chars 分隔符
         * @return StringReplacer
         * @see #parseReplacer(String)
         */
        public StringReplacer parseReplacers(String rules, String defaultMode, char... chars) {
            VerifyTools.requireNotBlank(rules, "rules");
            if (chars == null || chars.length == 0) {
                chars = new char[] {'\n'};
            }
            List<String> list = StringTools.splits(rules, chars);
            return parseReplacers(list, defaultMode);
        }

        /**
         * 解析文本替换规则列表
         *
         * @param rules 替换规则列表
         * @return StringReplacer
         * @see #parseReplacer(String)
         */
        public StringReplacer parseReplacers(List<String> rules) {
            return parseReplacers(rules, "regexp");
        }

        /**
         * 解析文本替换规则列表
         *
         * @param rules 替换规则列表
         * @param defaultMode 默认替换方式
         * @return StringReplacer
         * @see #parseReplacer(String)
         */
        public StringReplacer parseReplacers(List<String> rules, String defaultMode) {
            List<StringReplacer> replacers = new ArrayList<>();
            for (String rule : rules) {
                if (VerifyTools.isNotBlank(rule)) {
                    StringReplacer replacer = parseReplacer(rule, defaultMode);
                    if (replacer != null) {
                        replacers.add(replacer);
                    }
                }
            }
            if (replacers.size() == 0) {
                return null;
            } else if (replacers.size() == 1) {
                return replacers.get(0);
            } else {
                return new WrapStringReplacer(replacers);
            }
        }
    }

    public static class NothingStringReplacer implements StringReplacer {

        @Override
        public String replace(String string) {
            return string;
        }

        @Override
        public String toString() {
            return "Nothing";
        }
    }

    public static abstract class RecursiveParser implements Parser {
        private Parsers parsers;

        public StringReplacer recursiveParse(String rule, String defaultMode) {
            return parsers.parseReplacerWithExcludeParser(rule, defaultMode, this);
        }

        public List<StringReplacer> recursiveParse(List<String> rules, String defaultMode) {
            List<StringReplacer> replacers = new ArrayList<>();
            for (String item : rules) {
                StringReplacer replacer = recursiveParse(item, defaultMode);
                if (replacer != null) {
                    replacers.add(replacer);
                }
            }
            return replacers;
        }
    }

    /**
     * 成对的字符串替换规则解析器
     *
     * @author zhaohuihua
     * @version 20231202
     */
    public static class PairParser implements ParserByMode {

        @Override
        public String[] supportModes() {
            return new String[] {"rgp", "regexp", "simple"};
        }

        private final String delimiter;

        public PairParser() {
            this("--");
        }

        public PairParser(String delimiter) {
            this.delimiter = delimiter;
        }

        @Override
        public StringReplacer parse(String rule, String mode, String defaultMode) {
            KeyString pairs = parseReplaceKeyValue(rule, delimiter);
            return pairs == null ? null : create(pairs.getKey(), pairs.getValue(), mode, defaultMode);
        }

        protected StringReplacer create(String source, String target, String mode, String defaultMode) {
            if ("rgp".equals(mode) || "regexp".equals(mode)) {
                return new RegexpStringReplacer(source, target);
            } else if ("simple".equals(mode)) {
                return new SimpleStringReplacer(source, target);
            } else {
                return null;
            }
        }
    }

    private static class RuleInfo {
        private final String rule;
        private final String mode;

        public RuleInfo(String rule, String mode) {
            this.rule = rule;
            this.mode = mode;
        }
    }
}
