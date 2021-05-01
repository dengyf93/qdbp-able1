package com.gitee.qdbp.tools.parse;

/**
 * 字符串访问工具类
 *
 * @author zhaohuihua
 * @version 20210430
 */
public class StringAccess {

    private int index;
    private int length;
    private String string;

    public StringAccess(String string) {
        this(string, 0);
    }

    public StringAccess(String string, int index) {
        this.string = string;
        this.length = string.length();
        this.index = index;
    }

    public boolean isReadable() {
        return index < length;
    }

    public boolean isReadable(int size) {
        return index + size < length;
    }

    public char readChar() {
        if (index >= length) {
            return 0;
        } else {
            return string.charAt(index++);
        }
    }

    public char peekChar() {
        if (index >= length) {
            return 0;
        } else {
            return string.charAt(index);
        }
    }

    public StringAccess skipChar() {
        return skipChar(1);
    }

    public StringAccess skipChar(int size) {
        if (index < length) {
            index += size;
        }
        return this;
    }

    /** 跳过空白 **/
    public StringAccess skipWhitespace() {
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (c != ' ' && c != '\t' && c != '\r' && c != '\n') {
                break;
            }
        }
        return this;
    }

    /** 读取数字, acceptSigns=是否允许正负号 **/
    public String readNumber() {
        return readNumber(false);
    }

    /** 读取数字, acceptSigns=是否允许正负号 **/
    public String readNumber(boolean acceptSigns) {
        if (index >= length) {
            return null;
        }
        // 记录开始位置
        int startIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (acceptSigns && (c == '+' || c == '-')) {
                continue;
            }
            if (c == '.') {
                continue;
            }
            if (c < '0' || c > '9') {
                break;
            }
        }

        return startIndex == index ? null : string.substring(startIndex, index);
    }

    /** 读取数字 (不允许正负号和小数点) **/
    public String readDigit() {
        if (index >= length) {
            return null;
        }
        // 记录开始位置
        int startIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (c < '0' || c > '9') {
                break;
            }
        }

        return startIndex == index ? null : string.substring(startIndex, index);
    }

    /** 读取单词 (数字字母下划线美元符) **/
    public String readWord() {
        if (index >= length) {
            return null;
        }
        // 记录开始位置
        int startIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '$') {
                continue;
            } else {
                break;
            }
        }

        return startIndex == index ? null : string.substring(startIndex, index);
    }

    /**
     * 读取一个单项内容<br>
     * 支持以下这些单项:<br>
     * user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb']<br>
     * user.name+', hello!', 'Hello '+user.name+', welcome!'<br>
     * -- (如果分隔符是空格,则+号前后不能有空格,即字符串或括号外不能有空格)<br>
     * 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'<br>
     * Math.round(user.height), Math.round( Math.abs(user.height) )<br>
     * StringTools.removeChars('8,000.00(元)', ',')<br>
     * {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }
     * 
     * @param stopChar 停止字符, 如果以空白字符作为停止字符, 则传入空格
     * @return 单项内容
     */
    public String readUniterm(char stopChar) {
        UnitermCollector collector = new UnitermCollector(stopChar);
        // 记录开始位置 (读取失败时用于还原位置)
        int startIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (!collector.parse(c)) {
                index--;
                break;
            }
        }
        if (collector.isCompleted()) {
            return collector.getContent();
        } else { // 读取失败
            // 还原位置
            this.index = startIndex;
            return null;
        }
    }

    /**
     * 读取方法参数 (如果下一字符不是左括号, 将返回null)<br>
     * 支持的参数形式如下:<br>
     * ( user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb'] )<br>
     * ( user.name + ', hello!', 'Hello ' + user.name + ', welcome!' )<br>
     * ( 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)' )<br>
     * ( Math.round(user.height), Math.round( Math.abs(user.height) ) )<br>
     * ( StringTools.removeChars('8,000.00(元)', ',') )<br>
     * ( {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } )
     * 
     * @return MethodParamItems
     */
    public MethodParamItems readMethodParams() {
        MethodParamItems result = MethodParamParser.parse(string, index);
        if (result != null) {
            index = result.getEndIndex();
        }
        return result;
    }

    protected final void checkReaderIndex() {
        if (index >= length) {
            throw new IndexOutOfBoundsException("index is in the end position");
        }
    }
}
