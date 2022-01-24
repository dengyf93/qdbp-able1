package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.exception.FormatException;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式字符串提取实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class RegexpStringExtractor implements StringExtractor {
    private final Pattern pattern;
    private final int group;

    public RegexpStringExtractor(String pattern, int group) {
        this(pattern == null ? null : Pattern.compile(pattern), group);
    }

    public RegexpStringExtractor(Pattern pattern, int group) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        this.pattern = pattern;
        this.group = group;
    }

    @Override
    public SubString extractFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        if (!matcher.find()) {
            return null;
        } else {
            String content = matcher.group(group);
            int start = matcher.start(group);
            int end = matcher.end(group);
            return new SubString(content, start, end);
        }
    }

    @Override
    public List<SubString> extractAll(String string) {
        List<SubString> list = new ArrayList<>();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            String content = matcher.group(group);
            int start = matcher.start(group);
            int end = matcher.end(group);
            list.add(new SubString(content, start, end));
        }
        return list.isEmpty() ? null : list;
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param string 字符串, 格式为: [1] regexp
     * @return RegexpGroupExtractor对象
     */
    public static RegexpStringExtractor parse(String string) {
        VerifyTools.requireNotBlank(string, "string");
        StringAccess sa = new StringAccess(string);
        sa.skipWhitespace();
        String g = sa.readInBracket('[', ']');
        if (!sa.isLastReadSuccess()) {
            throw new FormatException("Group format error, The correct format is [1] regexp, --> " + string);
        }
        if (!StringTools.isDigit(g)) {
            throw new FormatException("Group must be digits: " + g + " --> " + string);
        }
        int group = Integer.parseInt(g);
        sa.skipWhitespace();
        String regexp = sa.readToEnd();
        try {
            Pattern pattern = Pattern.compile(regexp);
            return new RegexpStringExtractor(pattern, group);
        } catch (PatternSyntaxException e) {
            throw new FormatException("Regexp format error, --> " + regexp, e);
        }
    }

    /**
     * 根据字符串参数解析成StringExtractors对象
     *
     * @param strings 字符串数组, 格式为: [1] regexp
     * @return StringExtractors对象
     */
    public static StringExtractors parse(List<String> strings) {
        VerifyTools.requireNotBlank(strings, "strings");
        List<RegexpStringExtractor> extractors = new ArrayList<>();
        for (String string : strings) {
            if (VerifyTools.isNotBlank(string)) {
                extractors.add(parse(string));
            }
        }
        return new StringExtractors(extractors);
    }
}
