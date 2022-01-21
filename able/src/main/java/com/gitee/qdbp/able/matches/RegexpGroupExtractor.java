package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式字符串组提取实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class RegexpGroupExtractor implements GroupExtractor {
    private final Pattern pattern;
    private final int[] groups;

    public RegexpGroupExtractor(String pattern, int... groups) {
        this(pattern == null ? null : Pattern.compile(pattern), groups);
    }

    public RegexpGroupExtractor(Pattern pattern, int... groups) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNotBlank(groups, "groups");

        this.pattern = pattern;
        this.groups = groups;
    }

    @Override
    public Map<Integer, SubString> catchFirst(String string) {
        Matcher matcher = pattern.matcher(string);
        Map<Integer, SubString> result = new HashMap<>();
        if (matcher.find()) {
            for (int group : groups) {
                String content = matcher.group(group);
                int start = matcher.start(group);
                int end = matcher.end(group);
                result.put(group, new SubString(content, start, end));
            }
        }
        return result;
    }

    @Override
    public List<Map<Integer, SubString>> catchAll(String string) {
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
        return list;
    }
}
