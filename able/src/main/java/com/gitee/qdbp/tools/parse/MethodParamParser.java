package com.gitee.qdbp.tools.parse;

import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 方法的参数解析器
 *
 * @author zhaohuihua
 * @version 20210424
 */
class MethodParamParser {

    public static MethodParamItems parse(String string, int index) {
        if (string == null) {
            return null;
        }
        // 跳过空格
        int currIndex = StringParser.skipWhitespaceChars(string, index);
        if (currIndex >= string.length()) {
            return null;
        }
        // 下一个字符应该是左括号
        char startChar = string.charAt(currIndex);
        if (startChar == '(') {
            currIndex++;
        } else {
            return null;
        }

        String leftBracket = string.substring(index, currIndex);

        List<String> items = new ArrayList<>();
        // 取括号中间的部分
        // (user.name, 'yyy', 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)')
        MethodParamCollector collector = new MethodParamCollector();
        for (; currIndex < string.length(); currIndex++) {
            char c = string.charAt(currIndex);
            if (collector.parse(c)) {
                continue;
            } else {
                // 遇到意外情况: 1.逗号;2.右括号;3.字符串中间的换行符
                if (c == ',') { // 1.逗号
                    items.add(StringTools.trim(collector.getContent()));
                    collector.clear();
                    continue;
                } else if (c == ')') { // 2.右括号
                    items.add(StringTools.trim(collector.getContent()));
                    collector.clear();
                    break;
                } else { // 3.字符串中间的换行符
                    break;
                }
            }
        }

        if (!collector.isDone()) {
            // 一直到字符串结束, 表达式都没有结束
            // 如 (Math.round(user.height) // 漏写右括号
            // 如 ('user.name) // 漏写单引号
            // 如 ('user.name // 字符串中间遇到换行符
            return null;
        }

        // 下一个字符应该是右括号
        char endChar = string.charAt(currIndex);
        if (endChar == ')') {
            currIndex++;
        } else {
            return null;
        }
        
        if (items.size() == 1 && items.get(0).length() == 0) {
            // 没有逗号, 且参数值为空, 则说明没有参数. 如 method( )
            items.clear();
        }

        MethodParamItems container = new MethodParamItems();
        container.setLeftBracket(leftBracket);
        container.setRightBracket(")");
        container.setStartIndex(index);
        container.setEndIndex(currIndex);
        container.setItems(items);
        return container;
    }
}
