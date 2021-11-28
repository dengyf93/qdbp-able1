package com.gitee.qdbp.tools.compare;

import java.io.Serializable;
import java.util.List;

/**
 * 差异信息
 *
 * @author zhaohuihua
 * @version 20211128
 */
public class DiffInfo implements Serializable {
    private static final long serialVersionUID = -8238586400129445352L;
    /** 目标文本在原文本的开始位置 **/
    private Integer startIndex;
    /** 目标文本在原文本的结束位置 **/
    private Integer endIndex;
    /** 是否匹配 **/
    private boolean matched;
    /** 匹配度 (相等部分的长度占目标文本长度的比率, 数值范围为0.0至1.0) **/
    private double score;
    /** 差异项 **/
    private List<DiffItem> details;

    /** 目标文本在原文本的开始位置 **/
    public Integer getStartIndex() {
        return startIndex;
    }

    /** 目标文本在原文本的开始位置 **/
    public void setStartIndex(Integer startIndex) {
        this.startIndex = startIndex;
    }

    /** 目标文本在原文本的结束位置 **/
    public Integer getEndIndex() {
        return endIndex;
    }

    /** 目标文本在原文本的结束位置 **/
    public void setEndIndex(Integer endIndex) {
        this.endIndex = endIndex;
    }

    /** 是否匹配 **/
    public boolean isMatched() {
        return matched;
    }

    /** 是否匹配 **/
    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    /** 匹配度 (相等部分的长度占目标文本长度的比率, 数值范围为0.0至1.0) **/
    public double getScore() {
        return score;
    }

    /** 匹配度 (相等部分的长度占目标文本长度的比率, 数值范围为0.0至1.0) **/
    public void setScore(double score) {
        this.score = score;
    }

    /** 差异项 **/
    public List<DiffItem> getDetails() {
        return details;
    }

    /** 差异项 **/
    public void setDetails(List<DiffItem> details) {
        this.details = details;
    }
}