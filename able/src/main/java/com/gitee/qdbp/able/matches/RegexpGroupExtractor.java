package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式字符串组提取实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class RegexpGroupExtractor implements GroupExtractor {
    private final Pattern pattern;
    private final List<Integer> groups;

    public RegexpGroupExtractor(String pattern, int... groups) {
        this(pattern == null ? null : Pattern.compile(pattern), groups);
    }

    public RegexpGroupExtractor(Pattern pattern, int... groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");

        this.pattern = pattern;
        this.groups = new ArrayList<>();
        for (int group : groups) {
            this.groups.add(group);
        }
    }

    public RegexpGroupExtractor(String pattern, List<Integer> groups) {
        this(pattern == null ? null : Pattern.compile(pattern), groups);
    }

    public RegexpGroupExtractor(Pattern pattern, List<Integer> groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");

        this.pattern = pattern;
        this.groups = groups;
    }

    @Override
    public Map<Integer, SubString> extractFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        if (!matcher.find()) {
            return null;
        } else {
            Map<Integer, SubString> result = new HashMap<>();
            for (int group : groups) {
                String content = matcher.group(group);
                int start = matcher.start(group);
                int end = matcher.end(group);
                result.put(group, new SubString(content, start, end));
            }
            return result;
        }
    }

    @Override
    public List<Map<Integer, SubString>> extractAll(String string) {
        List<Map<Integer, SubString>> list = new ArrayList<>();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            Map<Integer, SubString> map = new HashMap<>();
            list.add(map);
            for (int group : groups) {
                String content = matcher.group(group);
                int start = matcher.start(group);
                int end = matcher.end(group);
                map.put(group, new SubString(content, start, end));
            }
        }
        return list.isEmpty() ? null : list;
    }

    /**
     * 根据字符串参数解析成RegexpGroupExtractor对象
     *
     * @param string 字符串, 格式为: [1,2] regexp
     * @return RegexpGroupExtractor对象
     * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
     */
    public static RegexpGroupExtractor parse(String string) {
        VerifyTools.requireNotBlank(string, "string");
        StringAccess sa = new StringAccess(string);
        sa.skipWhitespace();
        String g = sa.readInBracket('[', ']');
        if (!sa.isLastReadSuccess()) {
            String desc = "Group format error:  " + string + "  , The correct format is [1,2] regexp";
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, desc);
        }
        List<Integer> groups = new ArrayList<>();
        for (String group : StringTools.splits(g, ',')) {
            if (StringTools.isDigit(group)) {
                groups.add(Integer.parseInt(group));
            } else {
                String desc = "Group must be digits: " + group + " --> " + sa.peekFrom(0);
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, desc);
            }
        }
        sa.skipWhitespace();
        String regexp = sa.readToEnd();
        try {
            Pattern pattern = Pattern.compile(regexp);
            return new RegexpGroupExtractor(pattern, groups);
        } catch (PatternSyntaxException e) {
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR, "Regexp format error, --> " + regexp, e);
        }
    }

    /**
     * 根据字符串参数解析成GroupExtractors对象
     *
     * @param strings 字符串数组, 格式为: [1,2] regexp
     * @return GroupExtractors对象
     * @throws ServiceException PARAMETER_FORMAT_ERROR, 参数格式错误
     */
    public static GroupExtractors parse(List<String> strings) {
        VerifyTools.requireNotBlank(strings, "strings");
        List<RegexpGroupExtractor> extractors = new ArrayList<>();
        for (String string : strings) {
            if (VerifyTools.isNotBlank(string)) {
                extractors.add(RegexpGroupExtractor.parse(string));
            }
        }
        return new GroupExtractors(extractors);
    }
}
