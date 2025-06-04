package com.gitee.qdbp.tools.parse;

import java.util.ArrayList;
import java.util.List;

/**
 * 字符串访问工具类<br>
 * 总规则: <br>
 * -- peekXxx不会移动index; readXxx会移动index<br>
 * -- 如果已到最后, 将设置lastReadSuccess=true并返回null<br>
 *
 * @author zhaohuihua
 * @version 20210430
 */
public class StringAccess {

    private int index;
    private int endIndex;
    private final int length;
    private final String string;
    /** 是否支持多行模式 **/
    private boolean multiline;
    /** 最后一次操作是否成功 **/
    // 遇到结尾导致没读取到内容也算成功(因为结尾可以通过isReadable判断)
    // 只有想读数字却不是数字这种类型的失败才算失败
    private boolean lastReadSuccess;

    public StringAccess(String string) {
        this(string, 0);
    }

    public StringAccess(String string, int index) {
        this(string, index, true);
    }

    /**
     * 构造函数
     *
     * @param string 源字符串
     * @param index 开始位置
     * @param multiline 是否支持多行模式: false=最多读取至行尾; true=最多读取至文本结束<br>
     * 如 读取括号中的内容, (1\n2) 在多行模式下正确; 在单行模式下会报错(因为读取到行尾都没找到结束的括号)
     */
    public StringAccess(String string, int index, boolean multiline) {
        this.string = string;
        this.index = index;
        this.endIndex = string.length();
        this.length = string.length();
        this.multiline = multiline;
        this.lastReadSuccess = true;
    }

    /** 原始字符串 **/
    public String original() {
        return this.string;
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
        return index < endIndex;
    }

    public boolean isReadable(int size) {
        return index + size < endIndex;
    }

    /**
     * 获取当前位置
     *
     * @return 当前位置
     */
    public int readerIndex() {
        return index;
    }

    /** 是否支持多行模式 **/
    public boolean multiline() {
        return multiline;
    }

    /** 切换单行多行模式 **/
    public StringAccess multiline(boolean multiline) {
        this.multiline = multiline;
        return this;
    }

    /**
     * 设置当前位置
     *
     * @param index 指定位置
     * @return 当前对象
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public StringAccess readerIndex(int index) {
        if (index < 0 || index > endIndex) {
            throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (0, " + endIndex + ")");
        }
        this.index = index;
        return this;
    }

    /** 获取结束位置 **/
    public int endIndex() {
        return this.endIndex;
    }

    /**
     * 设置结束位置
     *
     * @param offset 如果大于0就是设置绝对位置; 如果小于0, 就是设置相对位置; 如果等于0就是还原至末尾
     * @return 当前对象
     */
    public StringAccess endIndex(int offset) {
        int target;
        if (offset > 0) {
            target = offset;
        } else if (offset < 0) {
            target = length + offset;
        } else {
            target = length;
        }
        if (target == endIndex) {
            return this;
        }
        if (index >= target || target > length) {
            String msg = "Index[" + target + "] out of bounds (" + (index + 1) + ", " + length + ")";
            throw new IndexOutOfBoundsException(msg);
        }
        this.endIndex = target;
        return this;
    }

    public char readChar() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return 0;
        } else {
            this.lastReadSuccess = true;
            return string.charAt(index++);
        }
    }

    public char peekChar() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return 0;
        } else {
            this.lastReadSuccess = true;
            return string.charAt(index);
        }
    }

    /**
     * 查看指定位置的字符
     *
     * @param index 如果大于等于0就是从头计算位置; 如果小于0, 就是从末尾计算位置
     * @return 字符
     */
    public char charAt(int index) {
        if (index > 0) {
            if (index >= length) {
                throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (0, " + length + ")");
            }
            return string.charAt(index);
        } else {
            if (length + index < 0) {
                throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (-1, -" + length + ")");
            }
            return string.charAt(length + index);
        }
    }

    /**
     * 跳过1个字符<br>
     * 即使已到末尾没得读取, 也会成功<br>
     * 所有skip操作lastReadSuccess=true, 在这点上与read/peek等读取操作不一样
     *
     * @return 返回对象自身用于链式操作
     */
    public StringAccess skipChar() {
        return skipChars(1);
    }

    /**
     * 跳过n个字符<br>
     * 即使到末尾不够数量, 也会成功, 此时index将停留在最后<br>
     * 所有skip操作lastReadSuccess=true, 在这点上与read/peek等读取操作不一样
     *
     * @return 返回对象自身用于链式操作
     */
    public StringAccess skipChars(int size) {
        this.index = Math.min(index + size, endIndex);
        this.lastReadSuccess = true;
        return this;
    }

    /**
     * 读取几个字符<br>
     * 如果不够读取的数量, 将设置lastReadSuccess=false并返回null
     *
     * @param size 期望读取的数量
     * @return 字符串
     */
    public String readChars(int size) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        } else if (index + size > endIndex) {
            this.lastReadSuccess = false;
            return null;
        } else {
            int endIndex = index + size;
            String substring = string.substring(index, endIndex);
            this.index = endIndex;
            this.lastReadSuccess = true;
            return substring;
        }
    }

    /**
     * 查看几个字符<br>
     * 如果不够查看的数量, 将设置lastReadSuccess=false并返回null
     *
     * @param size 期望查看的数量
     * @return 字符串
     */
    public String peekChars(int size) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        } else if (index + size > endIndex) {
            this.lastReadSuccess = false;
            return null;
        } else {
            int endIndex = index + size;
            this.lastReadSuccess = true;
            return string.substring(index, endIndex);
        }
    }

    /**
     * 读取连续的指定字符<br>
     * 如果一个字符都没有读取到, 将设置lastReadSuccess=false并返回null
     *
     * @param chars 指定字符
     * @return 字符串
     */
    public String readChars(char... chars) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        int originalIndex = this.index;
        for (; index < endIndex; index++) {
            char c = string.charAt(index);
            if (!isInChars(c, chars)) {
                break;
            }
        }
        if (this.index == originalIndex) {
            this.lastReadSuccess = false;
            return null;
        } else {
            this.lastReadSuccess = true;
            return string.substring(originalIndex, index);
        }
    }

    /**
     * 跳过空白字符 (空格/TAB/换行)<br>
     * 所有skip操作lastReadSuccess=true, 在这点上与read/peek等读取操作不一样
     *
     * @return 返回对象自身用于链式操作
     */
    public StringAccess skipWhitespace() {
        return this.doSkipWhitespace(true);
    }

    /**
     * 跳过空格和TAB字符 (不会跳过换行符)<br>
     * 所有skip操作lastReadSuccess=true, 在这点上与read/peek等读取操作不一样
     *
     * @return 返回对象自身用于链式操作
     */
    public StringAccess skipSpaceChars() {
        return this.doSkipWhitespace(false);
    }

    /** 读取空白字符 (空格/TAB/换行) **/
    public String readWhitespace() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        } else {
            int originalIndex = this.index;
            this.doSkipWhitespace(true);
            return string.substring(originalIndex, index);
        }
    }

    /** 读取空格和TAB字符 **/
    public String readSpaceChars() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        } else {
            int originalIndex = this.index;
            this.doSkipWhitespace(false);
            return string.substring(originalIndex, index);
        }
    }

    protected StringAccess doSkipWhitespace(boolean multiline) {
        for (; index < endIndex; index++) {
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
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < endIndex; index++) {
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
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < endIndex; index++) {
            char c = string.charAt(index);
            if (c < '0' || c > '9') {
                break;
            }
        }

        // 想要读取数字, 却不是数字, 则为读取失败
        this.lastReadSuccess = index > originIndex;
        return originIndex == index ? null : string.substring(originIndex, index);
    }

    /** 读取Ascii字符 **/
    public String readAscii() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < endIndex; index++) {
            char c = string.charAt(index);
            if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z') {
                continue;
            } else {
                break;
            }
        }

        // 想要读取单词, 却不是单词, 则为读取失败
        this.lastReadSuccess = index > originIndex;
        return originIndex == index ? null : string.substring(originIndex, index);
    }

    /** 读取单词 (数字字母下划线美元符) **/
    public String readWord() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < endIndex; index++) {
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

    /**
     * 从当前位置开始读取, 直到遇到指定字符<br>
     * 返回字符串不会包含指定字符<br>
     * 如果到最后也没遇到指定字符, 将还原位置/设置lastReadSuccess=false/返回null<br>
     *
     * @param chars 指定字符
     * @return 子字符串
     */
    public String readUntil(char... chars) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        int newIndex = index;
        boolean found = false;
        while (newIndex < endIndex) {
            char c = string.charAt(newIndex);
            if (isInChars(c, chars)) {
                found = true;
                break;
            } else if (!multiline && (c == '\r' || c == '\n')) {
                found = false;
                break; // 单行模式下遇到换行符, 也是结束
            } else {
                newIndex++;
                continue;
            }
        }
        if (!found) {
            this.lastReadSuccess = false;
            return null;
        } else {
            this.lastReadSuccess = true;
            String result = string.substring(index, newIndex);
            this.index = newIndex;
            return result;
        }
    }

    /**
     * 从当前位置开始读取, 直到遇到指定字符串<br>
     * 返回字符串不会包含指定字符串<br>
     * 如果到最后也没遇到指定字符串, 将还原位置/设置lastReadSuccess=false/返回null<br>
     *
     * @param strings 指定字符串
     * @return 子字符串
     */
    public String readUntil(String... strings) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        int newIndex = index;
        boolean found = false;
        while (newIndex < endIndex) {
            if (isStartsWith(string, index, strings)) {
                found = true;
                break;
            }
            char c = string.charAt(newIndex);
            if (!multiline && (c == '\r' || c == '\n')) {
                break; // 单行模式下遇到换行符, 也是结束
            } else {
                newIndex++;
                continue;
            }
        }
        if (!found) {
            this.lastReadSuccess = false;
            return null;
        } else {
            this.lastReadSuccess = true;
            String result = string.substring(index, newIndex);
            this.index = newIndex;
            return result;
        }
    }

    /**
     * 从当前位置开始读取, 直到行尾<br>
     * 返回字符串不会包含指定字符<br>
     * 如果到最后也没遇到换行符, 将读取到最后<br>
     *
     * @return 子字符串
     */
    public String readToLineEnd() {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        String line = this.readUntil('\n');
        if (line != null) {
            return line;
        } else {
            return this.readToEnd();
        }
    }

    private static boolean isInChars(char c, char... chars) {
        for (int i = 0; i < chars.length; i++) {
            if (c == chars[i]) {
                return true;
            }
        }
        if (c == '\r') {
            // 如果是\r, 只要chars中包含\n也返回true
            for (int i = 0; i < chars.length; i++) {
                if (chars[i] == '\n') {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isStartsWith(String string, int index, String... prefixes) {
        for (String prefix : prefixes) {
            if (index + prefix.length() > string.length()) {
                continue;
            }
            if (string.startsWith(prefix, index)) {
                return true;
            }
        }
        return false;
    }

    /** 从当前位置读取到最后 (如果当前位置已在最后将返回null) **/
    public String readToEnd() {
        String substring = doPeekToEnd(this.index);
        this.index = this.endIndex;
        return substring;
    }

    /** 查看从当前位置到最后的字符串 (如果当前位置已在最后将返回null) **/
    public String peekToEnd() {
        return doPeekToEnd(this.index);
    }

    /** 查看从指定位置到最后的字符串 (如果指定位置已在最后将返回null) **/
    public String peekToEnd(int index) {
        if (index < 0 || index > endIndex) {
            throw new IndexOutOfBoundsException("Index[" + index + "] out of bounds (0, " + endIndex + ")");
        }
        return doPeekToEnd(index);
    }

    /** 查看从开始至结束的完整字符串 **/
    public String peekStartToEnd() {
        return doPeekToEnd(0);
    }

    private String doPeekToEnd(int index) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        } else {
            this.lastReadSuccess = true;
            return string.substring(index, endIndex);
        }
    }

    /**
     * 查看从指定位置到当前位置的字符串
     *
     * @param startIndex 开始位置
     * @return 子字符串
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public String peekFrom(int startIndex) {
        if (startIndex < 0 || startIndex > index) {
            throw new IndexOutOfBoundsException("StartIndex[" + startIndex + "] out of bounds (0, " + index + ")");
        }
        this.lastReadSuccess = true;
        return string.substring(startIndex, index);
    }

    /**
     * 查看子字符串
     *
     * @param startIndex 开始位置
     * @param endIndex 结束位置
     * @return 子字符串
     * @throws IndexOutOfBoundsException 位置超出源字符串范围
     */
    public String peekSubstring(int startIndex, int endIndex) {
        if (startIndex < 0 || startIndex > this.endIndex) {
            throw new IndexOutOfBoundsException("StartIndex[" + startIndex + "] out of bounds (0, " + this.endIndex + ")");
        }
        if (endIndex < 0 || endIndex > this.endIndex) {
            throw new IndexOutOfBoundsException("EndIndex[" + endIndex + "] out of bounds (0, " + this.endIndex + ")");
        }
        this.lastReadSuccess = true;
        if (startIndex <= endIndex) {
            return string.substring(startIndex, endIndex);
        } else {
            return string.substring(endIndex, startIndex);
        }
    }

    /**
     * 读取括号中的内容<br>
     * 返回内容不会包含外层括号<br>
     * 如果没有找到匹配的括号, 将还原位置/设置lastReadSuccess=false/返回null<br>
     * 支持括号嵌套, 如 new StringAccess("(1/(a+b))").readInBracket('(', ')')将返回1/(a+b)
     *
     * @param leftBracket 左括号
     * @param rightBracket 右括号
     * @return 括号中的内容
     */
    public String readInBracket(char leftBracket, char rightBracket) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置 (读取失败时用于还原位置)
        int originIndex = index;
        doSkipWhitespace(multiline);
        if (peekChar() != leftBracket) { // 读取失败
            // 还原位置
            this.index = originIndex;
            this.lastReadSuccess = false;
            return null;
        }
        // userName (pinyin)
        char[] stops = multiline ? new char[] {' ', '\t', '\r', '\n', ','} : new char[] {' ', '\t', ','};
        String result = readUniterm(stops); // (pinyin)
        if (!isLastReadSuccess() || result.charAt(0) != leftBracket
                || result.charAt(result.length() - 1) != rightBracket) {
            // 还原位置
            this.index = originIndex;
            this.lastReadSuccess = false;
            return null;
        }
        return result.substring(1, result.length() - 1).trim(); // pinyin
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
     * @param stopChars 停止符<br>
     * 如 readUniterm(' ', '\t', '\r', '\n', ';')表示读取至空白或分号结束
     * @return 单项内容
     */
    public String readUniterm(char... stopChars) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        UnitermCollector collector = new UnitermCollector(multiline, stopChars);
        // 记录原始位置 (读取失败时用于还原位置)
        int originIndex = index;
        // 遍历获取结束位置
        for (; index < endIndex; index++) {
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
     * @param separators 分隔符<br>
     * 如 readUniterms(' ', '\t', '\r', '\n', ';')表示读取至空白或分号结束
     * @return 多个单项内容列表
     */
    public List<String> readUniterms(char... separators) {
        if (index >= endIndex) {
            this.lastReadSuccess = true;
            return null;
        }
        // 记录原始位置 (读取失败时用于还原位置)
        int originIndex = index;
        this.doSkipWhitespace(multiline);
        if (index >= endIndex || !multiline && isNewlineChar(peekChar())) {
            // 跳过空白以后, 下一字符已经是文尾或行尾了
            this.lastReadSuccess = true;
            this.index = originIndex;
            return null;
        }
        // 记录开始位置
        int startIndex = index;
        // 遍历获取结束位置
        List<String> uiterms = new ArrayList<>();
        UnitermCollector collector = new UnitermCollector(multiline, separators);
        while (index < endIndex) {
            char c = string.charAt(index);
            if (collector.parse(c)) {
                index++;
                continue;
            } else if (!collector.isCompleted()) { // 意外停止
                break;
            } else { // 正常停止: 要么是遇到分隔符了, 要么是单行模式遇到换行符了
                if (collector.lastIsStopChar()) { // 遇到分隔符
                    uiterms.add(collector.getContent().trim());
                    collector.clear();
                    this.doSkipWhitespace(multiline); // 跳过空白(停止符就是空白的情况)
                    if (index >= endIndex || isNewlineChar(peekChar())) {
                        break; // 跳过空白就已经结束或单行模式停留在换行符位置
                    }
                    if (collector.isStopChar(peekChar())) {
                        this.skipChar(); // 跳过分隔符 (非空白停止符)
                    }
                    this.doSkipWhitespace(multiline); // 再跳过空白
                    if (index >= endIndex || isNewlineChar(peekChar())) {
                        // 最后一个字符是分隔符, 如: 1,2,3,
                        uiterms.add("");
                        break; // 跳过分隔符就已经结束或单行模式停留在换行符位置
                    }
                } else { // 单行模式遇到换行符了
                    uiterms.add(collector.getContent().trim());
                    collector.clear();
                    break;
                }
            }
        }
        if (index >= endIndex && collector.isCompleted() && !collector.isEmpty()) {
            // 走到最后一个字符的正常结束
            uiterms.add(collector.getContent().trim());
        }
        // 调这个方法应该是期望到行尾或文尾, 都是单项内容
        // 如果读取到部分内容但未到结尾就遇到失败了, 则判定为整体失败, 返回null
        this.lastReadSuccess = collector.isCompleted() && index > startIndex
                && (index >= endIndex || !multiline && isNewlineChar(peekChar()));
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
     * @param separators 分隔符
     * @return 方法参数列表
     */
    public List<String> readMethodParams(char... separators) {
        MethodParamItems result = MethodParamParser.parse(string, index, separators);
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
