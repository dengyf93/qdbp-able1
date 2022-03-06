package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.able.model.reusable.ExtraData;
import com.gitee.qdbp.tools.compare.CompareTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 带有位置描述信息的子字符串
 *
 * @author zhaohuihua
 * @version 20220306
 */
public class LocatedSubString extends ExtraData implements Comparable<com.gitee.qdbp.able.beans.SubString> {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 提取项内容 **/
    private String groupContent;
    /** 提取项在原文本的开始位置 **/
    private int groupStartIndex;
    /** 提取项在原文本的结束位置 **/
    private int groupEndIndex;
    /** 子文本内容[即group(0)] **/
    private String textContent;
    /** 子文本在原文本的开始位置 **/
    private int textStartIndex;
    /** 子文本在原文本的结束位置 **/
    private int textEndIndex;

    public LocatedSubString() {
    }

    /** 提取项内容 **/
    public String getGroupContent() {
        return groupContent;
    }

    /** 提取项内容 **/
    public void setGroupContent(String groupContent) {
        this.groupContent = groupContent;
    }

    /** 提取项在原文本的开始位置 **/
    public int getGroupStartIndex() {
        return groupStartIndex;
    }

    /** 提取项在原文本的结束位置 **/
    public void setGroupStartIndex(int groupStartIndex) {
        this.groupStartIndex = groupStartIndex;
    }

    /** 提取项在原文本的结束位置 **/
    public int getGroupEndIndex() {
        return groupEndIndex;
    }

    /** 提取项在原文本的结束位置 **/
    public void setGroupEndIndex(int groupEndIndex) {
        this.groupEndIndex = groupEndIndex;
    }

    /** 子文本内容[即group(0)] **/
    public String getTextContent() {
        return textContent;
    }

    /** 子文本内容[即group(0)] **/
    public void setTextContent(String textContent) {
        this.textContent = textContent;
    }

    /** 子文本在原文本的开始位置 **/
    public int getTextStartIndex() {
        return textStartIndex;
    }

    /** 子文本在原文本的开始位置 **/
    public void setTextStartIndex(int textStartIndex) {
        this.textStartIndex = textStartIndex;
    }

    /** 子文本在原文本的结束位置 **/
    public int getTextEndIndex() {
        return textEndIndex;
    }

    /** 子文本在原文本的结束位置 **/
    public void setTextEndIndex(int textEndIndex) {
        this.textEndIndex = textEndIndex;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(StringTools.pad(groupStartIndex, 3));
        buffer.append(':').append(StringTools.pad(groupEndIndex, 3));
        buffer.append("    ").append(groupContent);
        return buffer.toString();
    }

    @Override
    public int compareTo(com.gitee.qdbp.able.beans.SubString o) {
        if (o == null) {
            return -1;
        }
        return CompareTools.stream()
                .asc(groupStartIndex, o.getStartIndex())
                .asc(groupEndIndex, o.getEndIndex())
                .compare();
    }
}
