package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.gitee.qdbp.able.beans.SubString;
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
    public SubString catchFirst(String string) {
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
    public List<SubString> catchAll(String string) {
        List<SubString> list = new ArrayList<>();
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            String content = matcher.group(group);
            int start = matcher.start(group);
            int end = matcher.end(group);
            list.add(new SubString(content, start, end));
        }
        return list;
    }
}
