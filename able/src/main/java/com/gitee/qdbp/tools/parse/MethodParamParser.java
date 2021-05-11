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

    /**
     * 解析方法参数
     * 
     * @param string 源字符串
     * @param index 开始位置
     * @return 方法参数列表
     */
    public static MethodParamItems parse(String string, int index) {
        return parse(string, index, ',');
    }

    /**
     * 解析方法参数
     * 
     * @param string 源字符串
     * @param index 开始位置
     * @param separator 分隔符
     * @return 方法参数列表
     * @deprecated 改为{@link #parse(String, int, char...)}
     */
    @Deprecated
    public static MethodParamItems parse(String string, char separator, int index) {
        return parse(string, index, separator);
    }

    /**
     * 解析方法参数
     * 
     * @param string 源字符串
     * @param index 开始位置
     * @param separators 分隔符
     * @return 方法参数列表
     */
    public static MethodParamItems parse(String string, int index, char... separators) {
        if (string == null) {
            return null;
        }
        // 跳过空格
        int currIndex = skipWhitespace(string, index);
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
        UnitermCollector collector = new UnitermCollector(true, separators);
        for (; currIndex < string.length(); currIndex++) {
            char c = string.charAt(currIndex);
            if (collector.parse(c)) {
                continue;
            } else {
                // 遇到意外情况:  1.遇到停止符;2.意外的右侧括号;3.字符串中间的换行符
                if (collector.isCompleted() && collector.lastIsStopChar()) { // 1.遇到停止符
                    items.add(collector.getContent().trim());
                    collector.clear();
                    continue;
                } else if (collector.isCompleted() && c == ')') { // 2.右括号
                    items.add(collector.getContent().trim());
                    collector.clear();
                    break;
                } else { // 2.右则括号]或} | 3.字符串中间的换行符
                    break;
                }
            }
        }

        if (!collector.isCompleted()) {
            // 一直到字符串结束, 表达式都没有结束
            // 如 (Math.round(user.height) // 漏写右括号
            // 如 ('user.name) // 漏写单引号
            // 如 ('user.name // 字符串中间遇到换行符
            return null;
        }
        if (currIndex >= string.length()) {
            // 一直读取到了字符串结束, 还没遇到右括号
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

    /** 跳过空白字符 **/
    private static int skipWhitespace(String string, int index) {
        for (int i = index; i < string.length(); i++) {
            char c = string.charAt(i);
            if (StringTools.isAsciiWhitespace(c)) {
                index++;
            } else {
                break;
            }
        }
        return index;
    }
}
