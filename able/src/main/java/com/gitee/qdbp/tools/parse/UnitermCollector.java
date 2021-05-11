package com.gitee.qdbp.tools.parse;

import com.gitee.qdbp.tools.utils.CharTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 单项内容收集器
 *
 * @author zhaohuihua
 * @version 20210424
 */
// user.name, 'xxx', 'xxx,yyy', [ 'aaa', 'bbb' ]
// user.name + ', hello!', 'Hello ' + user.name + ', welcome!',
// 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'
// Math.round(user.height), Math.round( Math.abs(user.height) )
// StringTools.removeChars('8,000.00(元)', ',')
// {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }
// 详见MethodParamTest测试用例
class UnitermCollector {

    /** 单项内容 **/
    private StringBuilder buffer = new StringBuilder();
    /** 是否支持多行模式 **/
    private final boolean multiline;
    /** 停止符 **/
    private final char[] stopChars;
    /** 最后一个字符 **/
    private char lastChar = 0;
    /** 引号, 用来记录是单引号还是双引号 **/
    private char quotation = 0;

    /** 括号层级 **/
    private int bracketLevel = 0;
    /** 括号堆栈最小容量 **/
    // 最少为1, 设置为11时超过10级才需要扩容
    private int minBracketCapacity = 11;
    /** 括号堆栈 **/
    // 第1个字符始终为空,以保证bracketStack[0]不会报错,扩容依次+10,即21,31
    private char[] bracketStack = new char[minBracketCapacity];

    /**
     * 构造函数
     * 
     * @param stopChar 停止符
     * @param multiline 是否支持多行模式
     * @deprecated 改为{@link UnitermCollector#UnitermCollector(boolean multiline, char... stopChars)}
     */
    @Deprecated
    public UnitermCollector(char stopChar, boolean multiline) {
        this(multiline, stopChar);
    }

    /**
     * 构造函数
     * 
     * @param stopChar 停止符<br>
     *            如 readUniterms(' ', ';')表示读取至空格或分号结束
     * @param multiline 是否支持多行模式: false=最多读取至行尾; true=最多读取至文本结束<br>
     *            如 (1\n2) 在多行模式下正确; 在单行模式下会报错(因为读取到行尾都没找到结束的括号)
     */
    public UnitermCollector(boolean multiline, char... stopChars) {
        VerifyTools.requireNotBlank(stopChars, "stopChars");
        checkStopChars(multiline, stopChars);
        this.multiline = multiline;
        this.stopChars = stopChars;
    }

    private static void checkStopChars(boolean multiline, char... stopChars) {
        if (multiline) {
            return;
        }
        // 从后向前检查, 这样下例就会优先报\n的错, 更符合习惯
        // new UnitermCollector(false, ' ', '\t', '\r', '\n')
        for (int i = stopChars.length - 1; i >= 0; i--) {
            char c = stopChars[i];
            if (c == '\r') {
                throw new IllegalArgumentException("StopChar '\\r' is not allowed in singleline mode.");
            }
            if (c == '\n') {
                throw new IllegalArgumentException("StopChar '\\n' is not allowed in singleline mode.");
            }
        }
    }

    /** 判断单项内容是否已完整 (未停留在字符串中间,括号也完整配对了) **/
    public boolean isCompleted() {
        return quotation == 0 && bracketLevel == 0;
    }

    /** 判断是不是遇到停止符了 **/
    public boolean lastIsStopChar() {
        return isStopChar(lastChar);
    }

    /** 获取单项内容 **/
    public String getContent() {
        return buffer.toString();
    }

    /** 判断有没有内容 **/
    public boolean isEmpty() {
        return buffer.length() == 0;
    }

    /** 清空收集器 **/
    public void clear() {
        this.buffer.setLength(0);
        this.quotation = 0;
        this.bracketLevel = 0;
        this.lastChar = 0;
        this.bracketStack = new char[minBracketCapacity];
    }

    /**
     * 解析单项内容, 每次传过来一个字符<br>
     * 有三种情况不予接受:<br>
     * 1.遇到停止符<br>
     * 2.遇到意外字符, 如 Math.round(user.height)) // 第二个右括号<br>
     * 3.字符串中间遇到换行符
     *
     * @param c 属性字符
     * @return 是否已接受 (返回false表示该字符不可接受)
     */
    public boolean parse(char c) {
        boolean accepted = doParse(c);
        if (accepted) {
            buffer.append(c);
        }
        lastChar = c;
        return accepted;
    }

    public boolean isStopChar(char c) {
        for (char stopChar : this.stopChars) {
            if (c == stopChar) {
                return true;
            }
        }
        return false;
    }

    private boolean doParse(char c) {
        if (!multiline && (c == '\r' || c == '\n')) {
            return false;
        }
        if (quotation != 0) { // 正在获取字符串
            if (CharTools.isNewLine(c)) {
                return false; // 字符串中间不允许换行
            }
            if (c == quotation && lastChar != '\\') {
                quotation = 0;
            }
            return true;
        }

        if (c == '"' || c == '\'') {
            quotation = c;
            return true;
        }

        if (isStopChar(c)) {
            if (bracketLevel == 0) {
                return false; // 表达式结束
            }
            return true;
        }

        if (c == '(' || c == '[' || c == '{') {
            bracketLevel++;
            ensureCapacity();
            bracketStack[bracketLevel] = c == '(' ? ')' : c == '[' ? ']' : '}';
            return true;
        }

        if (c == ')' || c == ']' || c == '}') {
            if (bracketLevel == 0 || c != bracketStack[bracketLevel]) {
                // user) 意外的右括号
                // Math.round(user.height)) // 第二个右括号
                return false; // 表达式结束
            } else {
                // 匹配的右括号
                bracketLevel--;
                ensureCapacity();
                return true;
            }
        }

        return true;
    }

    // 括号堆栈管理, 扩容和缩容
    // 超过10级才需要扩容, 少于10级执行不到这个方法中的代码
    private void ensureCapacity() {
        if (bracketLevel >= bracketStack.length) {
            // 扩容
            char[] temp = new char[bracketLevel + 10];
            System.arraycopy(bracketStack, 0, temp, 0, bracketStack.length);
            bracketStack = temp;
        } else if (bracketStack.length > minBracketCapacity && bracketStack.length - bracketLevel > 10) {
            // 缩容
            char[] temp = new char[bracketStack.length - 10];
            System.arraycopy(bracketStack, 0, temp, 0, bracketLevel);
            bracketStack = temp;
        }
    }
}
