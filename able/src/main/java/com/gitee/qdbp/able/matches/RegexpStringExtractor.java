package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.model.reusable.ExtraData;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.IndentTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式字符串提取实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class RegexpStringExtractor extends ExtraData implements StringExtractor {

    private static final long serialVersionUID = 6340075034069358703L;
    /** 提取规则 **/
    private Pattern pattern;
    /** 排除规则 **/
    private StringMatcher exclude;
    /** 提取组序号 **/
    private Integer digitGroup;
    /** 提取组名称 **/
    private String namedGroup;

    public RegexpStringExtractor() {
    }

    public RegexpStringExtractor(String pattern, int group) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        this.pattern = Pattern.compile(pattern);
        this.exclude = null;
        this.digitGroup = group;
        this.namedGroup = null;
    }

    public RegexpStringExtractor(Pattern pattern, int group) {
        VerifyTools.requireNonNull(pattern, "pattern");
        this.pattern = pattern;
        this.exclude = null;
        this.digitGroup = group;
        this.namedGroup = null;
    }

    public RegexpStringExtractor(String pattern, String group) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        this.pattern = Pattern.compile(pattern);
        this.exclude = null;
        this.digitGroup = null;
        this.namedGroup = group;
    }

    public RegexpStringExtractor(Pattern pattern, String group) {
        VerifyTools.requireNonNull(pattern, "pattern");
        this.pattern = pattern;
        this.exclude = null;
        this.digitGroup = null;
        this.namedGroup = group;
    }

    /** 提取规则 **/
    public Pattern getPattern() {
        return pattern;
    }

    /** 提取规则 **/
    public void setPattern(Pattern pattern) {
        this.pattern = pattern;
    }

    /** 提取规则 **/
    public void setPattern(String pattern) {
        this.pattern = Pattern.compile(pattern);
    }

    /** 排除规则 **/
    public StringMatcher getExclude() {
        return exclude;
    }

    /** 排除规则 **/
    public void setExclude(StringMatcher exclude) {
        this.exclude = exclude;
    }

    /** 提取组序号 **/
    public Integer getDigitGroup() {
        return digitGroup;
    }

    /** 提取组序号 **/
    public void setDigitGroup(Integer digitGroup) {
        this.digitGroup = digitGroup;
    }

    /** 提取组名称 **/
    public String getNamedGroup() {
        return namedGroup;
    }

    /** 提取组名称 **/
    public void setNamedGroup(String namedGroup) {
        this.namedGroup = namedGroup;
    }

    @Override
    public LocatedSubString extractFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        if (matcher.find()) {
            LocatedSubString result = newLocationString(matcher);
            if (exclude == null || !exclude.matches(matcher.group())) {
                result.putExtra(this.getExtra());
                return result;
            }
        }
        return null;
    }

    @Override
    public LocatedSubStrings extractAll(String string) {
        LocatedSubStrings result = new LocatedSubStrings();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            if (exclude == null || !exclude.matches(matcher.group())) {
                result.add(newLocationString(matcher));
            }
        }
        if (result.isEmpty()) {
            return null;
        }
        result.putExtra(this.getExtra());
        return result;
    }

    private LocatedSubString newLocationString(Matcher matcher) {
        LocatedSubString result = new LocatedSubString();
        result.setMatchContent(matcher.group());
        result.setMatchStartIndex(matcher.start());
        result.setMatchEndIndex(matcher.end());
        if (this.digitGroup != null) {
            result.setGroupContent(matcher.group(this.digitGroup));
            result.setGroupStartIndex(matcher.start(this.digitGroup));
            result.setGroupEndIndex(matcher.end(this.digitGroup));
        } else {
            result.setGroupContent(matcher.group(this.namedGroup));
            result.setGroupStartIndex(matcher.start(this.namedGroup));
            result.setGroupEndIndex(matcher.end(this.namedGroup));
        }
        return result;
    }

    private static final Parsers PARSER = new Parsers();

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1] regexp
     * @see Parsers#parseExtractor(String, Map)
     * @return RegexpGroupExtractor对象
     */
    public RegexpStringExtractor parseExtractor(String rule) {
        return PARSER.parseExtractor(rule, null);
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1] regexp
     * @param extras 附加参数
     * @see Parsers#parseExtractor(String, Map)
     * @return RegexpGroupExtractor对象
     */
    public RegexpStringExtractor parseExtractor(String rule, Map<String, Object> extras) {
        return PARSER.parseExtractor(rule, extras);
    }

    /**
     * 根据字符串参数解析成StringExtractors对象
     *
     * @param rules 字符串数组
     * @see Parsers#parseExtractors(List)
     * @return StringExtractors对象
     */
    public static StringExtractors parseExtractors(List<String> rules) {
        return PARSER.parseExtractors(rules);
    }

    public static class Parsers {

        /**
         * 根据字符串参数解析成RegexpGroupExtractor对象
         *
         * @param rule 规则字符串, 格式为: [1] regexp
         * @param extras 附加参数
         * @return RegexpGroupExtractor对象
         */
        public RegexpStringExtractor parseExtractor(String rule, Map<String, Object> extras) {
            VerifyTools.requireNotBlank(rule, "rule");
            StringAccess sa = new StringAccess(rule);
            sa.skipWhitespace();
            String group = sa.readInBracket('[', ']');
            if (!sa.isLastReadSuccess()) {
                String msg = "Group format error, The correct format is [1] regexp, --> " + rule;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
            group = group.trim();
            if (group.length() == 0) {
                String msg = "Group must must not be empty, --> " + rule;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
            Integer digitGroup = null;
            String namedGroup = null;
            if (StringTools.isDigit(group)) {
                digitGroup = Integer.parseInt(group);
            } else if (group.indexOf('$') < 0 && StringTools.isWordString(group)) {
                namedGroup = group;
            } else {
                String msg = "Group must be digit or word characters: " + group + " --> " + rule;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
            sa.skipWhitespace();
            String regexp = sa.readToEnd();
            Pattern pattern;
            try {
                pattern = Pattern.compile(regexp);
            } catch (PatternSyntaxException e) {
                String msg = "Regexp format error, --> " + regexp;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, e).setDetails(msg);
            }
            RegexpStringExtractor extractor;
            if (digitGroup != null) {
                extractor = new RegexpStringExtractor(pattern, digitGroup);
            } else {
                extractor = new RegexpStringExtractor(pattern, namedGroup);
            }
            if (extras != null) {
                extractor.putExtra(extras);
            }
            return extractor;
        }

        /**
         * 根据字符串参数解析成StringExtractors对象<br>
         * 参数格式为: [1] regexp<br>
         * 如果配置带额外属性的正则, 其格式为:
         * <pre>
         * |[1] regexp
         * |    extraKey1 = extraValue1
         * |    extraKey2 = extraValue2
         * |    exclude = 排除规则
         * </pre>
         *
         * @param rules 字符串数组
         * @return StringExtractors对象
         */
        public StringExtractors parseExtractors(List<String> rules) {
            VerifyTools.requireNotBlank(rules, "rules");
            List<RegexpStringExtractor> extractors = new ArrayList<>();
            List<String> cleared = RuleTools.clearCommentLines(rules);
            for (int i = 0, z = cleared.size(); i < z; i++) {
                String string = cleared.get(i);
                String trimmed = string.trim();
                if (extractors.isEmpty()) {
                    // 第1个正则之前的行, 判断是否缩进
                    int indent = IndentTools.countLeadingIndentSize(string);
                    if (indent > 0) {
                        // 第1个正则之前的带缩进的行, 跳过
                        continue;
                    }
                }
                // 解析附加属性
                List<String> extraLines = new ArrayList<>();
                i += RuleTools.collectNextIndentLines(cleared, i + 1, extraLines);
                Map<String, Object> extras = null;
                if (!extraLines.isEmpty()) {
                    List<KeyString> keyStrings = RuleTools.splitRuleKeyValues(extraLines);
                    extras = KeyString.toMap(keyStrings);
                }
                // 解析正则表达式提取规则
                List<RegexpStringExtractor> list = doParseExtractors(trimmed, extras);
                if (list != null) {
                    for (RegexpStringExtractor item : list) {
                        doHandleExcludeMatcher(item);
                        extractors.add(item);
                    }
                }
            }
            return new StringExtractors(extractors);
        }

        protected List<RegexpStringExtractor> doParseExtractors(String rule, Map<String, Object> extras) {
            // 解析正则表达式提取规则
            RegexpStringExtractor extractor = parseExtractor(rule, extras);
            return Collections.singletonList(extractor);
        }

        protected StringMatcher doParseExcludeMatcher(String exclude) {
            return StringMatcherParsers.base().parseMatcher(exclude, "regexp");
        }

        protected void doHandleExcludeMatcher(RegexpStringExtractor extractor) {
            if (extractor.containsExtra("exclude")) {
                Object exclude = extractor.getExtra("exclude");
                if (exclude instanceof String) {
                    extractor.setExclude(doParseExcludeMatcher((String) exclude));
                } else if (exclude instanceof StringMatcher) {
                    extractor.setExclude((StringMatcher) exclude);
                }
            }
        }
    }
}
