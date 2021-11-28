package com.gitee.qdbp.able.matches;

/**
 * 引号替换处理类, 英文引号替换为中文引号<br>
 * 按序号, 奇数位替换为左引号, 偶数位替换为右引号<br>
 * new QuotationReplacer('"', '“', '”');<br>
 * new QuotationReplacer('\'', '‘', '’');<br>
 *
 * @author zhaohuihua
 * @version 20211123
 */
public class QuotationReplacer implements StringReplacer {

    private final char source;
    private final char[] targets;

    public QuotationReplacer(char sourceQuotation, char leftQuotation, char rightQuotation) {
        this.source = sourceQuotation;
        this.targets = new char[] {leftQuotation, rightQuotation};
    }

    @Override
    public String replace(String string) {
        if (string == null || string.length() == 0) {
            return string;
        }
        char[] buffer = string.toCharArray();
        int count = 0;
        for (int i = 0; i < buffer.length; i++) {
            if (buffer[i] == source) {
                buffer[i] = targets[count % targets.length];
                count++;
            }
        }
        return new String(buffer);
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append("quotation: ").append(source).append(" -->");
        for (char c : targets) {
            buffer.append(' ').append(c);
        }
        return buffer.toString();
    }
}