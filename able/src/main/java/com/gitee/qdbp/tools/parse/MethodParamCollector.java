package com.gitee.qdbp.tools.parse;

import com.gitee.qdbp.tools.utils.CharTools;

/**
 * 方法参数收集器
 *
 * @author zhaohuihua
 * @version 20210424
 */
// user.name, 'xxx', 'xxx,yyy'
// user.name + ', hello!', 'Hello ' + user.name + ', welcome!',
// 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'
// Math.round(user.height), Math.round( Math.abs(user.height) )
// StringTools.removeChars('8,000.00(元)', ',')
class MethodParamCollector {

    /** 表达式内容 **/
    private StringBuilder buffer = new StringBuilder();
    /** 最后一个字符 **/
    private char lastChar = 0;
    /** 引号, 用来记录是单引号还是双引号 **/
    private char quotation = 0;
    /** 括号层级 **/
    private int bracketLevel = 0;

    /** 判断表达式是否结束 **/
    public boolean isDone() {
        return quotation == 0 && bracketLevel == 0;
    }

    /** 获取表达式内容 **/
    public String getContent() {
        return buffer.toString();
    }

    /** 清空收集器 **/
    public void clear() {
        this.buffer.setLength(0);
        this.quotation = 0;
        this.bracketLevel = 0;
        this.lastChar = 0;
    }

    /**
     * 解析表达式内容, 每次传过来一个字符
     *
     * @param c 属性字符
     * @return 是否已接受 (返回false表示该字符不可接受)
     */
    public boolean parse(char c) {
        boolean accepted = doParse(c);
        if (accepted) {
            buffer.append(c);
            lastChar = c;
        } else {
            lastChar = 0;
        }
        return accepted;
    }

    private boolean doParse(char c) {
        if (quotation != 0) { // 正在获取字符串
            if (CharTools.isNewLine(c)) {
                return false; // 字符串中间不允许换行
            }
            if (c == quotation && lastChar != '\\') {
                quotation = 0;
            }
            return true;
        }
        
        if (CharTools.isQuotes(c)) {
            quotation = c;
            return true;
        }

        if (c == ',') {
            if (bracketLevel == 0) {
                return false; // 表达式结束
            }
            return true;
        }

        if (c == '(') {
            bracketLevel++;
            return true;
        }

        if (c == ')') {
            // user) 意外的右括号
            // Math.round(user.height)) // 第二个右括号
            if (bracketLevel == 0) {
                return false; // 表达式结束
            }
            bracketLevel--;
            return true;
        }

        return true;
    }
}
