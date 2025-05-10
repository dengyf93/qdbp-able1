package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.KeyStrings;
import com.gitee.qdbp.able.beans.StringWithAttrs;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.parse.StringParser;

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
        KeyStrings values = splitRuleKeyValues(rules);
        Map<String, Object> map = new HashMap<>();
        for (KeyString item : values) {
            String key = item.getKey();
            if (key == null) {
                continue;
            }
            String value = item.getValue();
            if (value == null) {
                map.put(key, null);
            } else {
                map.put(key, ConvertTools.tryParsePrimitiveValue(key, value));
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
    public static KeyStrings splitRuleKeyValues(String rules) {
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
    public static KeyStrings splitRuleKeyValues(List<String> rules) {
        KeyStrings results = new KeyStrings();
        if (rules == null) {
            return results;
        }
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
            int index = StringTools.charIndex(trimmed, '=', ':');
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
            String trimmed = StringTools.trimRight(string.trim(), '=', ':', ' ');
            if (trimmed.length() == 0) {
                continue;
            }
            if (trimmed.charAt(0) == '#' || trimmed.startsWith("//")) {
                // 遇到注释行, 跳过
                continue;
            }
            KeyStrings attrs = new KeyStrings();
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
            int index = StringTools.charIndex(trimmed, '=', ':');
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
        int firstLeadingSpaceSize = -1;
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
            int leadingSpaceSize = IndentTools.countLeadingSpaceSize(next);
            if (leadingSpaceSize < 2) {
                // 遇到未缩进的行, 说明已经结束了
                break;
            }
            if (firstLeadingSpaceSize < 0) {
                // 遇到第1个有效行, 记录缩进数量
                firstLeadingSpaceSize = leadingSpaceSize;
                collectors.add(StringTools.trimLeft(next));
            } else if (leadingSpaceSize <= firstLeadingSpaceSize) {
                // 比第1行缩进还少, 只能清除左侧缩进, 与第1行对齐
                collectors.add(StringTools.trimLeft(next));
            } else {
                // 比第1行缩进更多的, 保留多出部分的缩进空格
                char[] indentSpaces = new char[leadingSpaceSize - firstLeadingSpaceSize];
                Arrays.fill(indentSpaces, ' ');
                collectors.add(new String(indentSpaces) + StringTools.trimLeft(next));
            }
        }
        return count;
    }

    /**
     * 清除字段表达式的左右符号<br>
     * 表达式只有是字段名才符合要求, 如:<br>
     * ${../phoneNumber} 或 {{../phoneNumber}} 或 {../phoneNumber}<br>
     * { fieldName:'phoneNumber' } 这种json格式不符合要求, 会返回null<br>
     *
     * @param field 字段名
     * @return 如果是表达式, 返回解析后的表达式; 如果不是表达式, 返回null
     */
    public static String unwrapFieldExpression(String field) {
        String fieldKey = null;
        if (field.startsWith("${") && field.endsWith("}")) {
            fieldKey = StringTools.removeLeftRight(field, 2, 1).trim();
        } else if (field.startsWith("{{") && field.endsWith("}}")) {
            fieldKey = StringTools.removeLeftRight(field, 2, 2).trim();
        } else if (field.startsWith("{") && field.endsWith("}")) {
            fieldKey = StringTools.removeLeftRight(field, 1, 1).trim();
        }
        if (VerifyTools.isBlank(fieldKey)) {
            return null;
        }
        if (StringTools.isWordString(fieldKey, '$', '_', '.', '/', ':')) {
            return fieldKey;
        }
        return null;
    }

    /**
     * 替换相对路径 (替换../和./等特殊路径)<br>
     * basePath=a1.b1.c1, fieldPath=../b2, return=a1.b2
     *
     * @param basePath 基准路径
     * @param fieldPath 相对路径
     * @return 替换后的路径
     */
    public static String resolveRelativePath(String basePath, String fieldPath) {
        // 只需要按点拆分, 数组[]作为一个整体
        String[] fieldPaths = StringTools.split(basePath, '.');
        // 替换../
        for (int i = 5; i > 0; i--) {
            String path = concatRelativePath(i);
            String field = concatFieldPath(fieldPaths, fieldPaths.length - i);
            fieldPath = StringTools.replace(fieldPath, path, field);
        }
        // 替换./
        fieldPath = StringTools.replace(fieldPath, "./", concatFieldPath(fieldPaths, fieldPaths.length));
        return fieldPath;
    }

    private static String concatRelativePath(int size) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            sb.append("../");
        }
        return sb.toString();
    }

    private static String concatFieldPath(String[] fieldPaths, int max) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < max - 1 && i < fieldPaths.length; i++) {
            sb.append(fieldPaths[i]).append('.');
        }
        return sb.toString();
    }

    /** 解析类似JSON的字符串 **/
    // rule = { 1:男,2:女,else:未知 }
    // rule = { 1:男;2:女;else:未知 }
    // rule = { 01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年 }
    // rule = { '01,02,03,04,05,06':上半年, '07,08,09,10,11,12':下半年 }
    // rule = { 'null':'${xxxField}', 'else':'${yyyField}' }
    public static Map<String, Object> parseJsonLikeness(String configKey, String ruleString) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (ruleString == null || ruleString.isEmpty()) {
            return result;
        }
        ruleString = ruleString.trim();
        StringAccess sa = new StringAccess(ruleString);
        sa.skipWhitespace();
        if (!sa.isReadable()) {
            return result;
        }
        if (sa.peekChar() == '{' && sa.charAt(-1) == '}') {
            sa.skipChar().skipWhitespace();
            sa.endIndex(-1); // 截断至最后一个字符
        }
        while (sa.isReadable()) {
            // 读取冒号前面的单词
            String prefix = sa.readUniterm(':');
            if (!sa.isLastReadSuccess()) {
                String msg = "rule string format error," +
                        "expected ':' but not found: configKey={}, parameter={}, index={}";
                // 解析失败(期望冒号而未找到)
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                        .setDetails(msg, configKey, ruleString, sa.readerIndex());
            }
            // 跳过冒号
            sa.skipChar();
            // 读取冒号后面的单词
            String suffix = sa.readUniterm(',', ';');

            String keys = StringParser.unwrapQuotationMark(prefix.trim());
            String value = suffix == null ? null : StringParser.unwrapQuotationMark(suffix.trim());
            for (String key : StringTools.splits(keys)) {
                result.put(key, ConvertTools.tryParsePrimitiveValue(key, value));
            }
            if (sa.isReadable()) {
                // 跳过逗号或分号
                sa.skipChar().skipWhitespace();
            }
        }
        sa.skipWhitespace();
        if (sa.isReadable()) {
            // 解析失败(末尾存在多余字符)
            String msg = "rule string format error, " +
                    "redundant characters at the end: configKey={}, parameter={}, index={}";
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails(msg, configKey, ruleString, sa.readerIndex());
        }
        return result;
    }
}
