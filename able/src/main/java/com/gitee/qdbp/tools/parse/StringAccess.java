package com.gitee.qdbp.tools.parse;

import java.util.ArrayList;
import java.util.List;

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
    /** 最后一次操作是否成功 **/
    // 遇到结尾导致没读取到内容也算成功(因为结尾可以通过isReadable判断)
    // 只有想读数字却不是数字这种类型的失败才算失败
    private boolean lastReadSuccess;

    public StringAccess(String string) {
        this(string, 0);
    }

    public StringAccess(String string, int index) {
        this.string = string;
        this.length = string.length();
        this.index = index;
        this.lastReadSuccess = true;
    }

    /**
     * 最后一次操作是否成功<br>
     * 遇到结尾导致没读取到内容也算成功(因为结尾可以通过isReadable判断)<br>
     * 只有想读数字却不是数字这种类型的失败才算失败<br>
     * 
     * @return 是否成功
     */
    public boolean isLastReadSuccess() {
        return lastReadSuccess;
    }

    public boolean isReadable() {
        return index < length;
    }

    public boolean isReadable(int size) {
        return index + size < length;
    }

    /**
     * 获取当前位置
     * 
     * @return 当前位置
     */
    public int readerIndex() {
        return index;
    }

    /**
     * 设置当前位置
     * 
     * @param index 指定位置
     * @return 当前对象
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public StringAccess readerIndex(int index) {
        if (index < 0 || index > length) {
            throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (0, " + length + ")");
        }
        this.index = index;
        return this;
    }

    public char readChar() {
        if (index >= length) {
            this.lastReadSuccess = true;
            return 0;
        } else {
            this.lastReadSuccess = true;
            return string.charAt(index++);
        }
    }

    public char peekChar() {
        if (index >= length) {
            this.lastReadSuccess = true;
            return 0;
        } else {
            this.lastReadSuccess = true;
            return string.charAt(index);
        }
    }

    public StringAccess skipChar() {
        return skipChars(1);
    }

    public StringAccess skipChars(int size) {
        if (index < length) {
            index += size;
        }
        this.lastReadSuccess = true;
        return this;
    }

    /** 跳过空白字符 (空格/TAB/换行) **/
    public StringAccess skipWhitespace() {
        return this.doSkipWhitespace(true);
    }

    /** 跳过空格和TAB字符 **/
    public StringAccess skipSpaceChars() {
        return this.doSkipWhitespace(false);
    }

    protected StringAccess doSkipWhitespace(boolean multiline) {
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (multiline) {
                if (c != ' ' && c != '\t' && c != '\r' && c != '\n') {
                    break;
                }
            } else {
                if (c != ' ' && c != '\t') {
                    break;
                }
            }
        }
        this.lastReadSuccess = true;
        return this;
    }

    protected boolean isWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\r' || c == '\n';
    }

    protected boolean isNewlineChar(char c) {
        return c == '\r' || c == '\n';
    }

    /** 读取数字, acceptSigns=是否允许正负号 **/
    public String readNumber() {
        return readNumber(false);
    }

    /** 读取数字, acceptSigns=是否允许正负号 **/
    public String readNumber(boolean acceptSigns) {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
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
        // 想要读取数字, 却不是数字, 则为读取失败
        this.lastReadSuccess = index > originIndex;
        return originIndex == index ? null : string.substring(originIndex, index);
    }

    /** 读取数字 (不允许正负号和小数点) **/
    public String readDigit() {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (c < '0' || c > '9') {
                break;
            }
        }

        // 想要读取数字, 却不是数字, 则为读取失败
        this.lastReadSuccess = index > originIndex;
        return originIndex == index ? null : string.substring(originIndex, index);
    }

    /** 读取单词 (数字字母下划线美元符) **/
    public String readWord() {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '$') {
                continue;
            } else {
                break;
            }
        }

        // 想要读取单词, 却不是单词, 则为读取失败
        this.lastReadSuccess = index > originIndex;
        return originIndex == index ? null : string.substring(originIndex, index);
    }

    /** 从当前位置读取到最后 (如果当前位置已在最后将返回null) **/
    public String readToEnd() {
        return doReadToEnd(this.index);
    }

    /** 从指定位置读取到最后 (如果指定位置已在最后将返回null) **/
    public String readToEnd(int index) {
        if (index < 0 || index > length) {
            throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (0, " + length + ")");
        }
        return doReadToEnd(index);
    }

    private String doReadToEnd(int index) {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        } else {
            this.lastReadSuccess = true;
            return string.substring(index);
        }
    }

    /**
     * 从指定位置读取到当前位置
     * 
     * @param startIndex 开始位置
     * @return 子字符串
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public String readFrom(int startIndex) {
        if (startIndex < 0 || startIndex > index) {
            throw new IndexOutOfBoundsException("StartIndex[" + startIndex + "] out of bounds (0, " + index + ")");
        }
        this.lastReadSuccess = true;
        return string.substring(startIndex, index);
    }

    /**
     * 读取子字符串
     * 
     * @param startIndex 开始位置
     * @param endIndex 结束位置
     * @return 子字符串
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public String readSubstring(int startIndex, int endIndex) {
        if (startIndex < 0 || startIndex > length) {
            throw new IndexOutOfBoundsException("StartIndex[" + startIndex + "] out of bounds (0, " + length + ")");
        }
        if (endIndex < 0 || endIndex > length) {
            throw new IndexOutOfBoundsException("EndIndex[" + endIndex + "] out of bounds (0, " + length + ")");
        }
        this.lastReadSuccess = true;
        if (startIndex <= endIndex) {
            return string.substring(startIndex, endIndex);
        } else {
            return string.substring(endIndex, startIndex);
        }
    }

    /**
     * 读取一个单项内容<br>
     * 支持以下这些单项:<br>
     * user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb']<br>
     * user.name+', hello!', 'Hello '+user.name+', welcome!'<br>
     * -- (如果停止符是空格,则+号前后不能有空格,即字符串或括号外面不能有空格)<br>
     * 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'<br>
     * Math.round(user.height), Math.round( Math.abs(user.height) )<br>
     * StringTools.removeChars('8,000.00(元)', ',')<br>
     * {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }
     * 
     * @param stopChar 停止符, 如果以空白字符(空格\t\r\n)作为停止符, 则传入空格
     * @param multiline 是否支持多行: false=读取至行尾; true=读取至文本结束
     * @return 单项内容
     */
    public String readUniterm(char stopChar, boolean multiline) {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        }
        UnitermCollector collector = new UnitermCollector(stopChar, false);
        // 记录原始位置 (读取失败时用于还原位置)
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < length; index++) {
            char c = string.charAt(index);
            if (!collector.parse(c)) {
                break;
            }
        }
        if (collector.isCompleted() && !collector.isEmpty()) {
            this.lastReadSuccess = true;
            return collector.getContent();
        } else { // 读取失败
            // 还原位置
            this.index = originIndex;
            this.lastReadSuccess = false;
            return null;
        }
    }

    /**
     * 读取后续所有的单项内容 ( 如果不允许多行将读取至行尾; 如果允许多行将读取至文本结束 )<br>
     * 调这个方法应该是期望到行尾或文尾, 都是单项内容<br>
     * 如果读取到部分内容但未到结尾就遇到失败了, 将返回null, 同时lastReadSuccess=false<br>
     * 支持以下这些单项:<br>
     * user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb']<br>
     * user.name+', hello!', 'Hello '+user.name+', welcome!'<br>
     * -- (如果分隔符是空格,则+号前后不能有空格,即字符串或括号外面不能有空格)<br>
     * 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'<br>
     * Math.round(user.height), Math.round( Math.abs(user.height) )<br>
     * StringTools.removeChars('8,000.00(元)', ',')<br>
     * {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }
     * 
     * @param separator 分隔符, 如果以空白字符(空格\t\r\n)作为分隔符, 则传入空格
     * @param multiline 是否支持多行: false=读取至行尾; true=读取至文本结束
     * @return 多个单项内容列表
     */
    public List<String> readUniterms(char separator, boolean multiline) {
        if (index >= length) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置 (读取失败时用于还原位置)
        int originIndex = index;
        this.doSkipWhitespace(multiline);
        if (index >= length || !multiline && isNewlineChar(peekChar())) {
            // 跳过空白以后, 下一字符已经是文尾或行尾了
            this.lastReadSuccess = true;
            this.index = originIndex;
            return null;
        }
        // 记录开始位置
        int startIndex = index;
        // 遍历获取结束位置
        List<String> uiterms = new ArrayList<>();
        UnitermCollector collector = new UnitermCollector(separator, multiline);
        while (index < length) {
            char c = string.charAt(index);
            if (collector.parse(c)) {
                index++;
                continue;
            } else {
                if (collector.isCompleted() && collector.lastIsStopChar()) { // 遇到分隔符
                    uiterms.add(collector.getContent().trim());
                    collector.clear();
                    this.skipChar().doSkipWhitespace(multiline); // 跳过分隔符, 再跳过空白
                    if (index >= length || (!multiline && isNewlineChar(peekChar()))) {
                        if (!isWhitespace(separator)) {
                            // 最后一个有效字符是分隔符, 如: 1,2,3,
                            uiterms.add("");
                        }
                        break; // 分隔符之后已到结束符
                    }
                } else if (collector.isCompleted() && !multiline && isNewlineChar(peekChar())) { // 遇到结束符
                    uiterms.add(collector.getContent().trim());
                    break;
                } else { // 意外结束
                    break;
                }
            }
        }
        if (index >= length && collector.isCompleted() && !collector.isEmpty()) {
            // 走到最后一个字符的正常结束
            uiterms.add(collector.getContent().trim());
        }
        // 调这个方法应该是期望到行尾或文尾, 都是单项内容
        // 如果读取到部分内容但未到结尾就遇到失败了, 则判定为整体失败, 返回null
        this.lastReadSuccess = collector.isCompleted() && index > startIndex
                && (index >= length || !multiline && isNewlineChar(peekChar()));
        if (this.lastReadSuccess) {
            return uiterms;
        } else {
            this.index = originIndex; // 还原位置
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
     * @return 方法参数列表
     */
    public List<String> readMethodParams() {
        return readMethodParams(',');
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
     * @param separator 分隔符, 如果以空白字符(空格\t\r\n)作为分隔符, 则传入空格
     * @return 方法参数列表
     */
    public List<String> readMethodParams(char separator) {
        MethodParamItems result = MethodParamParser.parse(string, separator, index);
        if (result != null) {
            index = result.getEndIndex();
        }
        return result == null ? null : result.getItems();
    }

    // protected final void checkReaderIndex() {
    //     if (index >= length) {
    //         throw new IndexOutOfBoundsException("index is in the end position");
    //     }
    // }
}
