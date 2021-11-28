package com.gitee.qdbp.tools.compare;

/**
 * 差异类型
 *
 * @author zhaohuihua
 * @version 20211128
 */
public enum DiffType {
    /** 删除 (原文比目标多的) **/
    delete,
    /** 插入 (原文比目标少的) **/
    insert,
    /** 替换 (原文与目标不符的) **/
    replace,
    /** 相似 (不重要的差异) **/
    like,
    /** 相等 (原文与目标相同) **/
    equals
}