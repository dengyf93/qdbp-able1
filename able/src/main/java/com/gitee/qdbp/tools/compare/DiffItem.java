package com.gitee.qdbp.tools.compare;

import java.io.Serializable;

/**
 * 差异项
 *
 * @author zhaohuihua
 * @version 20211128
 */
public class DiffItem implements Serializable {
    private static final long serialVersionUID = 4729863198430200231L;
    /** 差异类型 **/
    private DiffType type;
    /** 原始文本 **/
    private String text;
    /** 替换文本 **/
    private String replacement;

    public DiffItem(DiffType type, String text) {
        this.type = type;
        this.text = text;
    }

    public DiffItem(DiffType type, String text, String replacement) {
        this.type = type;
        this.text = text;
        this.replacement = replacement;
    }

    /** 差异类型 **/
    public DiffType getType() {
        return type;
    }

    /** 差异类型 **/
    public void setType(DiffType type) {
        this.type = type;
    }

    /** 原始文本 **/
    public String getText() {
        return text;
    }

    /** 原始文本 **/
    public void setText(String text) {
        this.text = text;
    }

    /** 替换文本 **/
    public String getReplacement() {
        return replacement;
    }

    /** 替换文本 **/
    public void setReplacement(String replacement) {
        this.replacement = replacement;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append('{').append(type.name().charAt(0)).append(':');
        if (text == null || text.length() == 0) {
            buffer.append(' ');
        } else {
            buffer.append(text);
        }
        if (replacement != null && replacement.length() > 0) {
            buffer.append('|').append(replacement);
        }
        buffer.append('}');
        return buffer.toString();
    }
}