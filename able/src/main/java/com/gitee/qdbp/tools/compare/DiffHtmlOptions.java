package com.gitee.qdbp.tools.compare;

import java.io.Serializable;

/**
 * 文本比对结果生成HTML的选项
 *
 * @author zhaohuihua
 * @version 20211128
 */
public class DiffHtmlOptions implements Serializable {
    private static final long serialVersionUID = 1019094977269209981L;
    /** 是否使用span标签 **/
    private boolean useSpanTag;
    /** 存在插入差异时, 在原文中显示的占位符, 一般使用空白字符, 如: "　" **/
    private String insertPlaceholder;
    /** 存在插入差异时, title的前缀, 如: "原文比目标缺少：" **/
    private String insertTitlePrefix;
    /** 存在替换差异时, title的前缀, 如: "原文与目标不符，应为：" **/
    private String replaceTitlePrefix;
    /** 存在相似差异时, title的前缀, 如: "不重要的差异：" **/
    private String likeTitlePrefix;
    /** 存在删除差异时, title的提示, 如: "这是原文比目标多的部分" **/
    private String deleteTitle;
    /** 原文与目标匹配时, title的提示, 如: "这是原文比目标相同的部分" **/
    private String equalsTitle;

    /** 是否使用span标签 **/
    public boolean isUseSpanTag() {
        return useSpanTag;
    }

    /** 是否使用span标签 **/
    public void setUseSpanTag(boolean useSpanTag) {
        this.useSpanTag = useSpanTag;
    }

    /** 存在插入差异时, 在原文中显示的占位符, 一般使用空白字符, 如: "　" **/
    public String getInsertPlaceholder() {
        return insertPlaceholder;
    }

    /** 存在插入差异时, 在原文中显示的占位符, 一般使用空白字符, 如: "　" **/
    public void setInsertPlaceholder(String insertPlaceholder) {
        this.insertPlaceholder = insertPlaceholder;
    }

    /** 存在插入差异时, title的前缀, 如: "原文比目标缺少：" **/
    public String getInsertTitlePrefix() {
        return insertTitlePrefix;
    }

    /** 存在插入差异时, title的前缀, 如: "原文比目标缺少：" **/
    public void setInsertTitlePrefix(String insertTitlePrefix) {
        this.insertTitlePrefix = insertTitlePrefix;
    }

    /** 存在替换差异时, title的前缀, 如: "原文与目标不符，应为：" **/
    public String getReplaceTitlePrefix() {
        return replaceTitlePrefix;
    }

    /** 存在替换差异时, title的前缀, 如: "原文与目标不符，应为：" **/
    public void setReplaceTitlePrefix(String replaceTitlePrefix) {
        this.replaceTitlePrefix = replaceTitlePrefix;
    }

    /** 存在相似差异时, title的前缀, 如: "不重要的差异：" **/
    public String getLikeTitlePrefix() {
        return likeTitlePrefix;
    }

    /** 存在相似差异时, title的前缀, 如: "不重要的差异：" **/
    public void setLikeTitlePrefix(String likeTitlePrefix) {
        this.likeTitlePrefix = likeTitlePrefix;
    }

    /** 存在删除差异时, title的提示, 如: "这是原文比目标多的部分" **/
    public String getDeleteTitle() {
        return deleteTitle;
    }

    /** 存在删除差异时, title的提示, 如: "这是原文比目标多的部分" **/
    public void setDeleteTitle(String deleteTitle) {
        this.deleteTitle = deleteTitle;
    }

    /** 原文与目标匹配时, title的提示, 如: "这是原文比目标相同的部分" **/
    public String getEqualsTitle() {
        return equalsTitle;
    }

    /** 原文与目标匹配时, title的提示, 如: "这是原文比目标相同的部分" **/
    public void setEqualsTitle(String equalsTitle) {
        this.equalsTitle = equalsTitle;
    }
}