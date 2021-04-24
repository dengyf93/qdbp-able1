package com.gitee.qdbp.tools.parse;

import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 拆分字段名
 *
 * @author zhaohuihua
 * @version 20210411
 */
class SplitFields {

    /**
     * 拆分字段名<br>
     * "[0][1][2]text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "[0][1][2].text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "data[1].domain.text" 拆分为 [ "data", "1", "domain", "text" ]<br>
     * "data..domain.text" 拆分为 [ "data", "", "domain", "text" ]<br>
     * "data.''.domain.text" 拆分为 [ "data", "", "domain", "text" ]<br>
     * "data.[1].domain.text" 拆分为 [ "data", "", "1", "domain", "text" ]<br>
     * "'data[1].domain.text'" 拆分为 [ "data[1].domain.text" ]<br>
     * "''data[1].domain.text'" 拆分为 [ "''data", "1", "domain", "text'" ]<br>
     * "'data[1].domain.'text" 拆分为 [ "'data[1].domain.'text" ]<br>
     * "'data[1].domain'.text" 拆分为 [ "data[1].domain", "text" ]<br>
     * "''.data[1].domain'.text" 拆分为 [ "", "data", "1", "domain'", "text" ]<br>
     * "[].data[1].domain.text" 拆分为 [ "", "data", "1", "domain", "text" ]<br>
     * "[]].data[1].domain.text" 拆分为 [ "", "]", "data", "1", "domain", "text" ]<br>
     * "[[].data[1].domain.text" 拆分为 [ "[[].data[1].domain.text" ]<br>
     * "data[[1].domain.text" 拆分为 [ "data", "[[1].domain.text" ]<br>
     * "data[\[1].domain.text" 拆分为 [ "data", "[1", "domain", "text" ]<br>
     * "[[]].data[1].domain.text" 拆分为 [ "[]", "data", "1", "domain", "text" ]<br>
     * "[[ ]].data[1].domain.text" 拆分为 [ "[ ]", "data", "1", "domain", "text" ]<br>
     * "[[']].data[1].domain.text" 拆分为 [ "[']", "data", "1", "domain", "text" ]<br>
     * "data.'xx.yy'.domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data[xx.yy].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data['xx.yy'].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data [ [ xx.yy ] ] . domain . text" 拆分为 [ "data", "[ xx.yy ]", "domain", "text" ]<br>
     * "data [ ' [xx.yy] ' ] . domain . text" 拆分为 [ "data", " [xx.yy] ", "domain", "text" ]<br>
     * "data . let's go . domain . text" 拆分为 [ "data", "let's go", "domain", "text" ]<br>
     * "data . let's go [ domain ] . text" 拆分为 [ "data", "let's go", "domain", "text" ]<br>
     * "data . aa [bb] cc . 'do main' . text" 拆分为 [ "data", "aa", "bb", "cc", "do main", "text" ]<br>
     * "data . aa [bb] cc [ 'do main' ] . text" 拆分为 [ "data", "aa", "bb", "cc", "do main", "text" ]<br>
     * "data . 'aa [bb] cc' . 'do main' . text" 拆分为 [ "data", "aa [bb] cc", "do main", "text" ]<br>
     * "data . 'aa [bb] cc' [ 'do main' ] . text" 拆分为 [ "data", "aa [bb] cc", "do main", "text" ]<br>
     * "data . aa 'bb' 'cc' . 'do main' . text" 拆分为 [ "data", "aa 'bb' 'cc'", "do main", "text" ]<br>
     * "data . 'aa' 'bb' 'cc' . 'do main' . text" 拆分为 [ "data", "'aa' 'bb' 'cc'", "do main", "text" ]<br>
     * "data . 'aa' 'bb' 'cc' [ 'do main' ] . text" 拆分为 [ "data", "'aa' 'bb' 'cc'", "do main", "text" ]<br>
     * "data . 'aa' bb cc . 'do main' . text" 拆分为 [ "data", "'aa' bb cc", "do main", "text" ]<br>
     * "data . 'aa' bb cc [ 'do main' ] . text" 拆分为 [ "data", "'aa' bb cc", "do main", "text" ]<br>
     * "data . aa bb cc [ 'do main' ] . text" 拆分为 [ "data", "aa bb cc", "do main", "text" ]<br>
     * "data . 'aa bb cc' [ 'do main' ] . text" 拆分为 [ "data", "aa bb cc", "do main", "text" ]<br>
     * "data[ aa [ xx.yy ] ].domain.text" 拆分为 [ "data", "aa [ xx.yy ]", "domain", "text" ]<br>
     * "data[ 'aa' [ xx.yy ] ].domain.text" 拆分为 [ "data", "aa [ xx.yy ]", "domain", "text" ]<br>
     * 
     * @param fields 字段名字符串
     * @return 字段名数组
     */
    public static List<String> split(String fields) {
        if (fields == null) {
            return null;
        }
        List<String> result = new ArrayList<>();

        int length = fields.length();
        int index = 0;
        int bracketLevel = 0;
        char quotChar = 0;
        int stringStartPointer = 0;
        int stringEndPointer = 0;
        boolean onEscape = false; // 最后是不是转义斜杠
        boolean hasValidChars = false; // 是否已经出现有效字符
        boolean lastIsArray = false;
        StringBuilder buffer = new StringBuilder();
        StringBuilder quotSuffix = new StringBuilder(); // 引号后的部分
        for (int i = 0; i < length; i++) {
            char c = fields.charAt(i);
            if (onEscape) {
                if (quotChar > 0 && stringEndPointer > stringStartPointer) {
                    quotSuffix.append(c);
                } else {
                    buffer.append(c);
                }
                onEscape = false;
                hasValidChars = true;
            } else if (c == '\'' || c == '"') {
                if (quotChar == 0) { // 遇到字符串开始符
                    if (hasValidChars) { // 在字符串中间出现引号
                        buffer.append(c); // 当作普通字符处理
                    } else { // 在间隙中出现引号
                        quotChar = c; // 标记字符串开始
                        hasValidChars = true; // 字符串中的空格要保留
                        stringStartPointer = stringEndPointer = i;
                    }
                } else if (quotChar == c) { // 遇到字符串结束符
                    if (stringEndPointer <= stringStartPointer) { // 仍在收集
                        // 'aa' // 第2个引号
                        stringEndPointer = i;
                    } else { // 收集已经结束等待后续处理
                        // 'aa' 'bb' 'cc' // 第3个引号
                        quotSuffix.append(c);
                    }
                } else if (hasValidChars) { // 在字符串中间出现引号
                    // aa 'bb'
                    buffer.append(c); // 当作普通字符处理
                } else {
                    // 'aa' 第1个引号
                    stringStartPointer = stringEndPointer = i;
                }
            } else if (c == '[') {
                if (quotChar > 0) { // 正在收集字符串
                    if (stringEndPointer <= stringStartPointer) { // 仍在收集
                        // ' [xx.yy] '
                        buffer.append(c);
                    } else if (bracketLevel > 0) {
                        // [ 'aa' [ xx.yy ] ] // 第2个[
                        bracketLevel++; // [后面又遇到[
                        quotSuffix.append(c);
                    } else { // 收集已经结束等待后续处理
                        if (StringTools.isAsciiWhitespace(quotSuffix)) { // 引号后面是空白字符
                            // 'aa bb cc' [ 'do main' ]
                            // 先处理上一段的缓存
                            result.add(buffer.toString()); // aa bb cc
                        } else {
                            // 'aa' 'bb' 'cc' [ 'do main' ]
                            buffer.insert(0, quotChar).append(quotChar); // aa --> 'aa'
                            buffer.append(StringTools.trimRight(quotSuffix.toString())); // 'aa' 'bb' 'cc'
                            result.add(buffer.toString());
                        }
                        buffer.setLength(0);
                        quotSuffix.setLength(0);
                        quotChar = 0;
                        hasValidChars = false;
                        lastIsArray = false;
                        stringStartPointer = stringEndPointer = 0;
                        index = i;
                        bracketLevel++; // 开始新数组 (bracketLevel=1)
                    }
                } else if (bracketLevel > 0) { // 正在收集数组下标
                    // [ [ xx.yy ] ]
                    bracketLevel++; // [后面又遇到[
                    buffer.append(c);
                    hasValidChars = true;
                } else { // bracketLevel = 0, 在间隙中, 开始新数组
                    // 先处理上一段的缓存
                    if (buffer.length() > 0 || !lastIsArray && !result.isEmpty()) {
                        // lastIsArray && length == 0 时无需添加
                        // 避免 data[1][2] 的数组下标1后面出现空字段名
                        result.add(StringTools.trim(buffer.toString()));
                    }
                    buffer.setLength(0);
                    quotSuffix.setLength(0);
                    hasValidChars = false;
                    lastIsArray = false;
                    stringStartPointer = stringEndPointer = 0;
                    index = i;
                    bracketLevel++; // 开始新数组 (bracketLevel=1)
                }
            } else if (c == ']') {
                if (quotChar > 0) { // 正在收集字符串
                    if (stringEndPointer <= stringStartPointer) { // 仍在收集
                        // ' [xx.yy] '
                        buffer.append(c);
                    } else if (bracketLevel > 1) {
                        // [ 'aa' [ xx.yy ] ] // 第1个]
                        bracketLevel--;
                        quotSuffix.append(c);
                    } else if (bracketLevel <= 0) { // 没有[就遇到], 当作普通字符
                        // 'aa' data]
                        quotSuffix.append(c);
                    } else { // bracketLevel = 1, 收集已经结束等待后续处理
                        if (StringTools.isAsciiWhitespace(quotSuffix)) { // 引号后面是空白字符
                            // [ 'aa' ]
                            // 先处理上一段的缓存
                            result.add(buffer.toString()); // aa
                        } else {
                            // [ 'aa' 'bb' 'cc' ]
                            buffer.insert(0, quotChar).append(quotChar); // aa --> 'aa'
                            buffer.append(StringTools.trimRight(quotSuffix.toString())); // 'aa' 'bb' 'cc'
                            result.add(buffer.toString());
                        }
                        buffer.setLength(0);
                        quotSuffix.setLength(0);
                        quotChar = 0;
                        hasValidChars = false;
                        lastIsArray = true;
                        stringStartPointer = stringEndPointer = 0;
                        index = i + 1;
                        bracketLevel = 0; // 数组结束
                    }
                } else if (bracketLevel > 1) {
                    // [ [ xx.yy ] ] // 第1个]
                    bracketLevel--;
                    buffer.append(c);
                    hasValidChars = true;
                } else if (bracketLevel <= 0) { // 没有[就遇到], 当作普通字符
                    // data]
                    buffer.append(c);
                    hasValidChars = true;
                } else { // bracketLevel == 1
                    // [ xx.yy ] 或 [ [ xx.yy ] ] 的第2个]
                    result.add(StringTools.trim(buffer.toString()));
                    buffer.setLength(0);
                    quotSuffix.setLength(0);
                    hasValidChars = false;
                    lastIsArray = true;
                    stringStartPointer = stringEndPointer = 0;
                    index = i + 1;
                    bracketLevel = 0; // 数组结束
                }
            } else if (c == '.') {
                if (quotChar > 0) { // 正在收集字符串
                    if (stringEndPointer <= stringStartPointer) { // 仍在收集
                        // ' xx.yy '
                        buffer.append(c);
                    } else if (bracketLevel > 0) {
                        // [ 'aa' xx.yy ]
                        quotSuffix.append(c);
                    } else { // 收集已经结束等待后续处理
                        if (StringTools.isAsciiWhitespace(quotSuffix)) { // 引号后面是空白字符
                            // 'aa bb cc' . 'do main'
                            // 先处理上一段的缓存
                            result.add(buffer.toString()); // aa bb cc
                        } else {
                            // 'aa' 'bb' 'cc' . 'do main'
                            buffer.insert(0, quotChar).append(quotChar); // aa --> 'aa'
                            buffer.append(StringTools.trimRight(quotSuffix.toString())); // 'aa' 'bb' 'cc'
                            result.add(buffer.toString());
                        }
                        buffer.setLength(0);
                        quotSuffix.setLength(0);
                        quotChar = 0;
                        hasValidChars = false;
                        lastIsArray = false;
                        stringStartPointer = stringEndPointer = 0;
                        index = i;
                    }
                } else if (bracketLevel > 0) { // 正在收集数组下标
                    // [ xx.yy ]
                    buffer.append(c);
                    hasValidChars = true;
                } else { // bracketLevel = 0, 在间隙中
                    // 先处理上一段的缓存
                    if (!lastIsArray || buffer.length() > 0) {
                        // lastIsArray && length == 0 时无需添加
                        // 避免 data[1].text 的数组下标后面出现空字段名
                        result.add(StringTools.trim(buffer.toString()));
                    }
                    buffer.setLength(0);
                    quotSuffix.setLength(0);
                    hasValidChars = false;
                    lastIsArray = false;
                    stringStartPointer = stringEndPointer = 0;
                    index = i;
                }
            } else if (c == '\\') {
                char next = i >= length - 1 ? 0 : fields.charAt(i + 1);
                if (next == '\\' || next == '\'' || next == '"' || next == '.' || next == '[' || next == ']') {
                    onEscape = true;
                } else {
                    buffer.append(c);
                    hasValidChars = true;
                }
            } else if (StringTools.isAsciiWhitespace(c)) {
                if (quotChar > 0 && stringEndPointer > stringStartPointer) {
                    quotSuffix.append(c);
                } else if (hasValidChars) {
                    buffer.append(c);
                }
            } else {
                hasValidChars = true;
                if (quotChar > 0 && stringEndPointer > stringStartPointer) {
                    quotSuffix.append(c);
                } else {
                    buffer.append(c);
                }
            }
        }

        // 循环结束了
        if (quotChar > 0) { // 正在收集字符串
            if (stringEndPointer <= stringStartPointer) { // 仍在收集
                // 'data[1].domain.text
                if (index < fields.length()) {
                    result.add(StringTools.trim(fields.substring(index)));
                }
            } else if (bracketLevel > 0) {
                // [ 'aa' [ xx.yy ] // 缺少右侧]
                if (index < fields.length()) {
                    result.add(StringTools.trim(fields.substring(index)));
                }
            } else { // 收集已经结束等待后续处理
                if (StringTools.isAsciiWhitespace(quotSuffix)) { // 引号后面是空白字符
                    // 处理最后一段缓存, 'aa bb cc'
                    result.add(buffer.toString()); // aa bb cc
                } else {
                    if (index < fields.length()) {
                        result.add(StringTools.trim(fields.substring(index)));
                    }
                }
            }
        } else if (bracketLevel > 0) { // 正在收集数组下标
            // [ xx.yy // 缺少右侧]
            if (index < fields.length()) {
                result.add(StringTools.trim(fields.substring(index)));
            }
        } else { // bracketLevel = 0, 在间隙中
            if (buffer.length() > 0) {
                // 处理最后一段缓存
                result.add(buffer.toString());
            } else {
                if (index < fields.length()) {
                    String pending = StringTools.trim(fields.substring(index));
                    result.add(pending.equals(".") ? "" : pending);
                }
            }
        }
        buffer.setLength(0);
        quotSuffix.setLength(0);
        hasValidChars = false;
        lastIsArray = false;
        stringStartPointer = stringEndPointer = 0;
        bracketLevel = 0;
        return result;
    }
}
