package com.gitee.qdbp.able.beans;

import com.gitee.qdbp.able.model.reusable.ExtraData;
import com.gitee.qdbp.tools.compare.CompareTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 子文本信息
 *
 * @author zhaohuihua
 * @version 20210727
 */
public class SubString extends ExtraData implements Comparable<SubString> {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 子文本内容 **/
    private String content;
    /** 子文本在原文本的开始位置 **/
    private int startIndex;
    /** 子文本在原文本的结束位置 **/
    private int endIndex;

    public SubString() {
    }

    public SubString(String content, int start, int end) {
        this.content = content;
        this.startIndex = start;
        this.endIndex = end;
    }

    /** 子文本内容 **/
    public String getContent() {
        return content;
    }

    /** 子文本内容 **/
    public void setContent(String content) {
        this.content = content;
    }

    /** 子文本在原文本的开始位置 **/
    public int getStartIndex() {
        return startIndex;
    }

    /** 子文本在原文本的开始位置 **/
    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    /** 子文本在原文本的结束位置 **/
    public int getEndIndex() {
        return endIndex;
    }

    /** 子文本在原文本的结束位置 **/
    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(StringTools.pad(startIndex, 3));
        buffer.append(':').append(StringTools.pad(endIndex, 3));
        buffer.append("    ").append(content);
        return buffer.toString();
    }

    @Override
    public int compareTo(SubString o) {
        if (o == null) {
            return -1;
        }
        return CompareTools.stream()
                .asc(startIndex, o.getStartIndex())
                .asc(endIndex, o.getEndIndex())
                .compare();
    }
}