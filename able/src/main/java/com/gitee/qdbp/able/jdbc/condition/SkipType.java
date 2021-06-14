package com.gitee.qdbp.able.jdbc.condition;


public enum SkipType {
    /** 不跳过 **/
    NONE,
    /** 始终跳过 **/
    SKIP,
    /** 字段值为空时跳过 **/
    BLANK_VALUE
}
