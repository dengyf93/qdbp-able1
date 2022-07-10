package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.model.reusable.ExtraData;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.IndentTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式字符串组提取实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class RegexpGroupExtractor extends ExtraData implements GroupExtractor {

    private static final long serialVersionUID = 2523069377411632793L;
    /** 提取规则 **/
    private Pattern pattern;
    /** 排除规则 **/
    private StringMatcher exclude;
    /** 提取组序号 **/
    private List<Integer> digitGroups;
    /** 提取组名称 **/
    private List<String> namedGroups;

    public RegexpGroupExtractor() {
    }

    public RegexpGroupExtractor(String pattern, int... groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = Pattern.compile(pattern);
        this.namedGroups = null;
        this.digitGroups = toIntegerList(groups);
    }

    public RegexpGroupExtractor(Pattern pattern, int... groups) {
        VerifyTools.requireNonNull(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = pattern;
        this.namedGroups = null;
        this.digitGroups = toIntegerList(groups);
    }

    public RegexpGroupExtractor(String pattern, String... groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = Pattern.compile(pattern);
        this.digitGroups = null;
        this.namedGroups = Arrays.asList(groups);
    }

    public RegexpGroupExtractor(Pattern pattern, String... groups) {
        VerifyTools.requireNonNull(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = pattern;
        this.digitGroups = null;
        this.namedGroups = Arrays.asList(groups);
    }

    public RegexpGroupExtractor(String pattern, List<?> groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = Pattern.compile(pattern);

        List<Integer> digitGroups = new ArrayList<>();
        List<String> namedGroups = new ArrayList<>();
        parseGroups(groups, digitGroups, namedGroups);
        this.digitGroups = digitGroups.isEmpty() ? null : digitGroups;
        this.namedGroups = namedGroups.isEmpty() ? null : namedGroups;
    }

    public RegexpGroupExtractor(Pattern pattern, List<?> groups) {
        VerifyTools.requireNonNull(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");
        this.pattern = pattern;
        List<Integer> digitGroups = new ArrayList<>();
        List<String> namedGroups = new ArrayList<>();
        parseGroups(groups, digitGroups, namedGroups);
        this.digitGroups = digitGroups.isEmpty() ? null : digitGroups;
        this.namedGroups = namedGroups.isEmpty() ? null : namedGroups;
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
    public List<Integer> getDigitGroups() {
        return digitGroups;
    }

    /** 提取组序号 **/
    public void setDigitGroups(List<Integer> digitGroups) {
        this.digitGroups = digitGroups;
    }

    /** 提取组名称 **/
    public List<String> getNamedGroups() {
        return namedGroups;
    }

    /** 提取组名称 **/
    public void setNamedGroups(List<String> namedGroups) {
        this.namedGroups = namedGroups;
    }

    @Override
    public GroupSubString extractFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        if (matcher.find()) {
            if (exclude == null || !exclude.matches(matcher.group())) {
                GroupSubString result = newGroupSubString(matcher);
                result.putExtra(this.getExtra());
                return result;
            }
        }
        return null;
    }

    @Override
    public GroupSubStrings extractAll(String string) {
        GroupSubStrings result = new GroupSubStrings();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            if (exclude == null || !exclude.matches(matcher.group())) {
                result.add(newGroupSubString(matcher));
            }
        }
        if (result.isEmpty()) {
            return null;
        }
        result.putExtra(this.getExtra());
        return result;
    }

    private GroupSubString newGroupSubString(Matcher matcher) {
        GroupSubString result = new GroupSubString();
        result.setMatchContent(matcher.group());
        result.setMatchStartIndex(matcher.start());
        result.setMatchEndIndex(matcher.end());
        if (digitGroups != null) {
            for (int group : digitGroups) {
                String content = matcher.group(group);
                int start = matcher.start(group);
                int end = matcher.end(group);
                result.put(String.valueOf(group), new SubString(content, start, end));
            }
        }
        if (namedGroups != null) {
            for (String group : namedGroups) {
                String content = matcher.group(group);
                int start = matcher.start(group);
                int end = matcher.end(group);
                result.put(group, new SubString(content, start, end));
            }
        }
        return result;
    }

    private static List<Integer> toIntegerList(int... numbers) {
        List<Integer> list = new ArrayList<>();
        for (int number : numbers) {
            list.add(number);
        }
        return list;
    }

    private static void parseGroups(List<?> groups, List<Integer> digitGroups, List<String> namedGroups) {
        for (int i = 0; i < groups.size(); i++) {
            Object group = groups.get(i);
            if (group instanceof Integer) {
                digitGroups.add((Integer) group);
            } else if (group instanceof String) {
                namedGroups.add((String) group);
            } else {
                String type = group == null ? "null" : group.getClass().getSimpleName();
                String msg = "Group must be integer or string, but type of groups[" + i + "] is " + type;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
        }
    }

    private static final Parsers PARSER = new Parsers();

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1,2] regexp
     * @return RegexpGroupExtractor对象
     * @see Parsers#parseExtractor(String, Map)
     * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
     */
    public static RegexpGroupExtractor parseExtractor(String rule) {
        return PARSER.parseExtractor(rule, null);
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1,2] regexp
     * @param extras 附加参数
     * @return RegexpGroupExtractor对象
     * @see Parsers#parseExtractor(String, Map)
     * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
     */
    public static RegexpGroupExtractor parseExtractor(String rule, Map<String, Object> extras) {
        return PARSER.parseExtractor(rule, extras);
    }

    /**
     * 根据字符串参数解析成GroupExtractors对象
     *
     * @param rules 规则字符串数组
     * @return GroupExtractors对象
     * @see Parsers#parseExtractors(List)
     * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
     */
    public static GroupExtractors parseExtractors(List<String> rules) {
        return PARSER.parseExtractors(rules);
    }

    public static class Parsers {

        /**
         * 根据字符串参数解析成RegexpGroupExtractor对象
         *
         * @param rule 规则字符串, 格式为: [1,2] regexp
         * @param extras 附加参数
         * @return RegexpGroupExtractor对象
         * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
         */
        public RegexpGroupExtractor parseExtractor(String rule, Map<String, Object> extras) {
            VerifyTools.requireNotBlank(rule, "rule");
            StringAccess sa = new StringAccess(rule);
            sa.skipWhitespace();
            String g = sa.readInBracket('[', ']');
            if (!sa.isLastReadSuccess()) {
                String msg = "Group format error:  " + rule + "  , The correct format is [1,2] regexp";
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
            g = g.trim();
            if (g.length() == 0) {
                String msg = "Group must must not be empty, --> " + rule;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
            }
            List<Object> groups = new ArrayList<>();
            for (String group : StringTools.splits(g, ',')) {
                if (StringTools.isDigit(group)) {
                    groups.add(Integer.parseInt(group));
                } else if (group.indexOf('$') < 0 && StringTools.isWordString(group)) {
                    groups.add(group);
                } else {
                    String msg = "Group must be digit or word characters: " + g + " --> " + rule;
                    throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR).setDetails(msg);
                }
            }
            sa.skipWhitespace();
            String regexp = sa.readToEnd();
            try {
                Pattern pattern = Pattern.compile(regexp);
                RegexpGroupExtractor extractor = new RegexpGroupExtractor(pattern, groups);
                if (extras != null) {
                    extractor.putExtra(extras);
                }
                return extractor;
            } catch (PatternSyntaxException e) {
                String msg = "Regexp format error, --> " + regexp;
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, e).setDetails(msg);
            }
        }

        /**
         * 根据字符串参数解析成GroupExtractors对象<br>
         * 参数格式为: [1,2] regexp<br>
         * 如果配置带额外属性的正则, 其格式为:
         * <pre>
         * |[1,2] regexp
         * |    extraKey1 = extraValue1
         * |    extraKey2 = extraValue2
         * |    exclude = 排除规则
         * </pre>
         *
         * @param rules 规则字符串数组
         * @return GroupExtractors对象
         * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
         */
        public GroupExtractors parseExtractors(List<String> rules) {
            VerifyTools.requireNotBlank(rules, "rules");
            List<RegexpGroupExtractor> extractors = new ArrayList<>();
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
                List<RegexpGroupExtractor> list = doParseExtractors(trimmed, extras);
                if (list != null) {
                    for (RegexpGroupExtractor item : list) {
                        doHandleExcludeMatcher(item);
                        extractors.add(item);
                    }
                }
            }
            return new GroupExtractors(extractors);
        }

        protected List<RegexpGroupExtractor> doParseExtractors(String rule, Map<String, Object> extras) {
            // 解析正则表达式提取规则
            RegexpGroupExtractor extractor = parseExtractor(rule, extras);
            doHandleExcludeMatcher(extractor);
            return Collections.singletonList(extractor);
        }

        protected void doHandleExcludeMatcher(RegexpGroupExtractor extractor) {
            if (extractor.containsExtra("exclude")) {
                Object exclude = extractor.getExtra("exclude");
                if (exclude instanceof String) {
                    extractor.setExclude(doParseExcludeMatcher((String) exclude));
                } else if (exclude instanceof StringMatcher) {
                    extractor.setExclude((StringMatcher) exclude);
                }
            }
        }

        protected StringMatcher doParseExcludeMatcher(String exclude) {
            return WrapStringMatcher.parseMatcher(exclude, "regexp");
        }
    }
}
