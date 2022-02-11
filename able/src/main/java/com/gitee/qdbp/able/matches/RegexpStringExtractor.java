package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.beans.SubStrings;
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
    private final Pattern pattern;
    private final Integer digitGroup;
    private final String namedGroup;

    public RegexpStringExtractor(String pattern, int group) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        this.pattern = Pattern.compile(pattern);
        this.digitGroup = group;
        this.namedGroup = null;
    }

    public RegexpStringExtractor(Pattern pattern, int group) {
        VerifyTools.requireNonNull(pattern, "pattern");
        this.pattern = pattern;
        this.digitGroup = group;
        this.namedGroup = null;
    }

    public RegexpStringExtractor(String pattern, String group) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        this.pattern = Pattern.compile(pattern);
        this.digitGroup = null;
        this.namedGroup = group;
    }

    public RegexpStringExtractor(Pattern pattern, String group) {
        VerifyTools.requireNonNull(pattern, "pattern");
        this.pattern = pattern;
        this.digitGroup = null;
        this.namedGroup = group;
    }

    @Override
    public SubString extractFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        if (!matcher.find()) {
            return null;
        } else {
            SubString result = newSubString(matcher);
            result.putExtra(this.getExtra());
            return result;
        }
    }

    @Override
    public SubStrings extractAll(String string) {
        SubStrings result = new SubStrings();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            result.add(newSubString(matcher));
        }
        if (result.isEmpty()) {
            return null;
        }
        result.putExtra(this.getExtra());
        return result;
    }

    private SubString newSubString(Matcher matcher) {
        if (this.digitGroup != null) {
            String content = matcher.group(this.digitGroup);
            int start = matcher.start(this.digitGroup);
            int end = matcher.end(this.digitGroup);
            return new SubString(content, start, end);
        } else {
            String content = matcher.group(this.namedGroup);
            int start = matcher.start(this.namedGroup);
            int end = matcher.end(this.namedGroup);
            return new SubString(content, start, end);
        }
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1] regexp
     * @return RegexpGroupExtractor对象
     */
    public static RegexpStringExtractor parseExtractor(String rule) {
        return parseExtractor(rule, null);
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param rule 规则字符串, 格式为: [1] regexp
     * @param extras 附加参数
     * @return RegexpGroupExtractor对象
     */
    public static RegexpStringExtractor parseExtractor(String rule, Map<String, Object> extras) {
        VerifyTools.requireNotBlank(rule, "rule");
        StringAccess sa = new StringAccess(rule);
        sa.skipWhitespace();
        String group = sa.readInBracket('[', ']');
        if (!sa.isLastReadSuccess()) {
            String msg = "Group format error, The correct format is [1] regexp, --> " + rule;
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, msg);
        }
        group = group.trim();
        if (group.length() == 0) {
            String msg = "Group must must not be empty, --> " + rule;
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, msg);
        }
        Integer digitGroup = null;
        String namedGroup = null;
        if (StringTools.isDigit(group)) {
            digitGroup = Integer.parseInt(group);
        } else if (group.indexOf('$') < 0 && StringTools.isWordString(group)) {
            namedGroup = group;
        } else {
            String msg = "Group must be digit or word characters: " + group + " --> " + rule;
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, msg);
        }
        sa.skipWhitespace();
        String regexp = sa.readToEnd();
        Pattern pattern;
        try {
            pattern = Pattern.compile(regexp);
        } catch (PatternSyntaxException e) {
            String msg = "Regexp format error, --> " + regexp;
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, msg, e);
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
     * </pre>
     *
     * @param rules 字符串数组
     * @return StringExtractors对象
     */
    public static StringExtractors parseExtractors(List<String> rules) {
        VerifyTools.requireNotBlank(rules, "rules");
        List<RegexpStringExtractor> extractors = new ArrayList<>();
        List<String> cleared = RuleTools.clearCommentLines(rules);
        for (int i = 0, z = cleared.size(); i < z; i++) {
            String string = cleared.get(0);
            String trimmed = string.trim();
            if (extractors.isEmpty()) {
                // 第1个正则之前的行, 判断是否缩进
                int indent = IndentTools.countLeadingIndentSize(string);
                if (indent > 0) {
                    // 第1个正则之前的带缩进的行, 跳过
                    continue;
                }
            }
            // 解析正则表达式提取规则
            RegexpStringExtractor extractor = parseExtractor(trimmed);
            extractors.add(extractor);
            // 解析附加属性
            List<String> extraLines = new ArrayList<>();
            i += RuleTools.collectNextIndentLines(cleared, i + 1, extraLines);
            if (!extraLines.isEmpty()) {
                List<KeyString> keyStrings = RuleTools.splitRuleKeyValues(extraLines);
                Map<String, Object> maps = KeyString.toMap(keyStrings);
                extractor.putExtra(maps);
            }
        }
        return new StringExtractors(extractors);
    }
}
