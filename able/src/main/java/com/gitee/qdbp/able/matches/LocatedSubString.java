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
public class LocatedSubString extends ExtraData implements Comparable<LocatedSubString> {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 提取项内容 **/
    private String groupContent;
    /** 提取项在原文本的开始位置 **/
    private int groupStartIndex;
    /** 提取项在原文本的结束位置 **/
    private int groupEndIndex;
    /** 匹配项内容[即group(0)] **/
    private String matchContent;
    /** 匹配项在原文本的开始位置 **/
    private int matchStartIndex;
    /** 匹配项在原文本的结束位置 **/
    private int matchEndIndex;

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

    /** 提取项在原文本的开始位置 **/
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
    public String getMatchContent() {
        return matchContent;
    }

    /** 匹配项内容[即group(0)] **/
    public void setMatchContent(String matchContent) {
        this.matchContent = matchContent;
    }

    /** 匹配项在原文本的开始位置 **/
    public int getMatchStartIndex() {
        return matchStartIndex;
    }

    /** 匹配项在原文本的开始位置 **/
    public void setMatchStartIndex(int matchStartIndex) {
        this.matchStartIndex = matchStartIndex;
    }

    /** 匹配项在原文本的结束位置 **/
    public int getMatchEndIndex() {
        return matchEndIndex;
    }

    /** 匹配项在原文本的结束位置 **/
    public void setMatchEndIndex(int matchEndIndex) {
        this.matchEndIndex = matchEndIndex;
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
    public int compareTo(LocatedSubString o) {
        if (o == null) {
            return -1;
        }
        return CompareTools.stream()
                .asc(groupStartIndex, o.getGroupEndIndex())
                .asc(groupEndIndex, o.getGroupEndIndex())
                .asc(matchStartIndex, o.getMatchStartIndex())
                .asc(matchEndIndex, o.getMatchEndIndex())
                .compare();
    }
}
