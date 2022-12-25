package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.StringWithAttrs;

/**
 * 规则配置解析工具类
 *
 * @author zhaohuihua
 * @version 20220129
 */
public class RuleTools {

    private RuleTools() {
    }

    /**
     * 按换行拆分字符串, 并清除注释行
     *
     * @param string 原字符串
     * @return 拆分后的字符串数组
     */
    public static List<String> splitRuleLines(String string) {
        if (string == null) {
            return null;
        }
        List<String> list = StringTools.splits(string, false, '\n');
        return clearCommentLines(list);
    }

    /**
     * 清除注释行
     *
     * @param strings 原字符串数组
     * @return 清除后的字符串数组
     */
    public static List<String> clearCommentLines(List<String> strings) {
        if (strings == null) {
            return null;
        }
        List<String> list = new ArrayList<>();
        for (String string : strings) {
            if (string == null || string.length() == 0) {
                continue;
            }
            String trimmed = string.trim();
            if (trimmed.length() == 0 || trimmed.charAt(0) == '#' || trimmed.startsWith("//")) {
                // 遇到注释行, 跳过
                continue;
            }
            list.add(string);
        }
        return list;
    }

    /**
     * 按指定的分隔符将字符串拆分为片段<br>
     * 例如: 将一大段带换行的文本按######拆分成多个小段<pre>
     * |######
     * |aaa
     * |bbb
     * |######
     * |ccc
     * |######
     * </pre>
     *
     * @param rules 规则字符串
     * @return 拆分后的字符串数组
     */
    public static List<String> splitRuleFragments(String rules) {
        return splitRuleFragments(rules, '#');
    }

    /**
     * 按指定的分隔符将字符串拆分为片段<br>
     * 例如: 将一大段带换行的文本按######拆分成多个小段<pre>
     * |######
     * |aaa
     * |bbb
     * |######
     * |ccc
     * |######
     * </pre>
     *
     * @param rules 规则字符串
     * @param delimiter 分隔符
     * @return 拆分后的字符串数组
     */
    public static List<String> splitRuleFragments(String rules, char delimiter) {
        List<String> strings = StringTools.splits(rules, false, '\n');
        List<String> results = new ArrayList<>();
        List<String> buffer = new ArrayList<>();
        for (int i = 0, z = strings.size() - 1; i <= z; i++) {
            String string = strings.get(i);
            if (isRuleLineDelimiter(string, delimiter)) {
                // 遇到分隔符
                results.add(ConvertTools.joinToString(buffer, '\n'));
                buffer.clear();
            } else {
                buffer.add(string);
            }
        }
        if (!buffer.isEmpty()) {
            results.add(ConvertTools.joinToString(buffer, '\n'));
        }
        return results;
    }

    private static boolean isRuleLineDelimiter(String string, char delimiter) {
        String t = string.trim();
        int len = t.length();
        int min = 6;
        if (len > min && t.charAt(0) == delimiter && t.charAt(1) == delimiter && t.charAt(len - 1) == delimiter) {
            if (StringTools.countCharacter(t, delimiter) >= min) {
                return true;
            }
        }
        return false;
    }

    public static Map<String, Object> splitRuleMaps(String rules) {
        List<KeyString> values = splitRuleKeyValues(rules);
        Map<String, Object> map = new HashMap<>();
        for (KeyString item : values) {
            String key = item.getKey();
            if (key == null) {
                continue;
            }
            String value = item.getValue();
            if (value == null) {
                map.put(key, null);
                continue;
            }
            if (key.endsWith("OfMinDay")) {
                try {
                    Date date = DateTools.parse(value);
                    map.put(key, DateTools.toStartTime(date));
                } catch (IllegalArgumentException e) {
                    map.put(key, value);
                }
            } else if (key.endsWith("OfMaxDay")) {
                try {
                    Date date = DateTools.parse(value);
                    map.put(key, DateTools.toEndTime(date));
                } catch (IllegalArgumentException e) {
                    map.put(key, value);
                }
            } else if (key.endsWith("Date") || key.endsWith("Time")) {
                try {
                    map.put(key, DateTools.parse(value));
                } catch (IllegalArgumentException e) {
                    map.put(key, value);
                }
            } else if (StringTools.isNumber(value)) {
                if (value.startsWith("0") && !value.startsWith("0.")) {
                    // 0开头的数字, 不能解析为Number对象
                    map.put(key, value);
                } else {
                    try {
                        map.put(key, ConvertTools.toNumber(value));
                    } catch (NumberFormatException e) {
                        map.put(key, value);
                    }
                }
            } else {
                map.put(key, value);
            }
        }
        return map;
    }

    /**
     * 按指定的分隔符将字符串拆分为键值对, 且按缩进合并行 (缩进的行与其上一行合并)<br>
     * 如下文本, 返回三项, 分别为 [ name, class, params ], 其中 params = Value1\nValue2\nValue3
     * <pre>
     * |name = 披露渠道检查
     * |class = StringMatcherExecutor
     * |params =
     * |    Value1
     * |    Value2
     * |    Value3
     * </pre>
     *
     * @param rules 规则字符串
     * @return 拆分后的字符串数组
     */
    public static List<KeyString> splitRuleKeyValues(String rules) {
        List<String> strings = StringTools.splits(rules, false, '\n');
        return splitRuleKeyValues(strings);
    }

    /**
     * 按指定的分隔符将字符串拆分为键值对, 且按缩进合并行 (缩进的行与其上一行合并)<br>
     * 如下文本, 返回三项, 分别为 [ name, class, params ], 其中 params = Value1\nValue2\nValue3
     * <pre>
     * |name = 披露渠道检查
     * |class = StringMatcherExecutor
     * |params =
     * |    Value1
     * |    Value2
     * |    Value3
     * </pre>
     *
     * @param rules 规则字符串
     * @return 拆分后的字符串数组
     */
    public static List<KeyString> splitRuleKeyValues(List<String> rules) {
        List<KeyString> results = new ArrayList<>();
        for (int i = 0, z = rules.size(); i < z; i++) {
            String string = rules.get(i);
            String trimmed = string.trim();
            if (trimmed.length() == 0) {
                continue;
            }
            if (trimmed.charAt(0) == '#' || trimmed.startsWith("//")) {
                // 遇到注释行, 跳过
                continue;
            }
            int index = trimmed.indexOf('=');
            String key = null;
            List<String> values = new ArrayList<>();
            if (index < 0) {
                values.add(trimmed);
            } else {
                if (index > 0) {
                    key = StringTools.trimRight(trimmed.substring(0, index));
                }
                String value = StringTools.trimLeft(trimmed.substring(index + 1));
                if (value.length() > 0) {
                    values.add(value);
                }
            }
            i += collectNextIndentLines(rules, i + 1, values);
            results.add(new KeyString(key, ConvertTools.joinToString(values, '\n')));
        }
        return results;
    }

    /**
     * 拆分一行文本多行属性的格式, 属性必须带缩进<br>
     * 如下文本, 返回2项, 分别为<br>
     * { test1, attrs:{ attr11:"value11", attr12:"value12" } }<br>
     * { test2, attrs:{ attr21:"value21", attr22:"value22", attr23:"value23" } }
     * <pre>
     * |test1
     * |    attr11 = value11
     * |    attr12 = value12
     * |test2
     * |    attr21 = value21
     * |    attr22 = value22
     * |    attr23 = value23
     * </pre>
     *
     * @param rules 规则字符串
     * @return 拆分后的字符串数组
     */
    public static List<StringWithAttrs> splitRuleWithAttrs(String rules) {
        List<String> strings = StringTools.splits(rules, false, '\n');
        return splitRuleWithAttrs(strings);
    }

    /**
     * 拆分一行文本多行属性的格式, 属性必须带缩进<br>
     * 如下文本, 返回2项, 分别为<br>
     * { test1, attrs:{ attr11:"value11", attr12:"value12" } }<br>
     * { test2, attrs:{ attr21:"value21", attr22:"value22", attr23:"value23" } }
     * <pre>
     * |test1
     * |    attr11 = value11
     * |    attr12 = value12
     * |test2
     * |    attr21 = value21
     * |    attr22 = value22
     * |    attr23 = value23
     * </pre>
     *
     * @param rules 规则字符串
     * @return 拆分后的字符串数组
     */
    public static List<StringWithAttrs> splitRuleWithAttrs(List<String> rules) {
        List<StringWithAttrs> results = new ArrayList<>();
        for (int i = 0, z = rules.size(); i < z; i++) {
            String string = rules.get(i);
            String trimmed = string.trim();
            if (trimmed.length() == 0) {
                continue;
            }
            if (trimmed.charAt(0) == '#' || trimmed.startsWith("//")) {
                // 遇到注释行, 跳过
                continue;
            }
            List<KeyString> attrs = new ArrayList<>();
            i += collectNextIndentAttrs(rules, i + 1, attrs);
            results.add(new StringWithAttrs(trimmed, attrs));
        }
        return results;
    }

    public static int collectNextIndentAttrs(List<String> rules, int start, List<KeyString> collectors) {
        List<String> lines = new ArrayList<>();
        int lineIndex = collectNextIndentLines(rules, start, lines);
        for (String line : lines) {
            String trimmed = line.trim();
            int index = trimmed.indexOf('=');
            String key = null;
            String value = trimmed;
            if (index > 0) {
                key = StringTools.trimRight(trimmed.substring(0, index));
            }
            if (index >= 0) {
                value = StringTools.trimLeft(trimmed.substring(index + 1));
            }
            collectors.add(new KeyString(key, value));
        }
        return lineIndex;
    }

    public static int collectNextIndentLines(List<String> rules, int start, List<String> collectors) {
        int count = 0;
        for (int i = start, z = rules.size(); i < z; i++, count++) {
            String next = rules.get(i);
            String trimmed = next.trim();
            if (trimmed.length() == 0) {
                continue;
            }
            if (trimmed.charAt(0) == '#' || trimmed.startsWith("//")) {
                // 遇到注释行, 跳过
                continue;
            }
            // 不是缩进, 但是以右括号开头, 也与上一行合并
            char first = next.charAt(0);
            if (first == '}' || first == ']' || first == ')') {
                collectors.add(next);
                // 遇到未缩进的行, 说明已经结束了
                break;
            }
            // 计算缩进量
            int indent = IndentTools.countLeadingIndentSize(next);
            if (indent > 0) {
                collectors.add(IndentTools.tabs.tabAll(next, -1));
            } else {
                // 遇到未缩进的行, 说明已经结束了
                break;
            }
        }
        return count;
    }
}
