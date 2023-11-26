package com.gitee.qdbp.able.model.entry;

/**
 * 用于遍历的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public interface EachEntry extends EntryItem {

    /** 跳过所有, 立即停止 **/
    void skipAll();

    /** 跳过后续节点 **/
    void skipAfter();

    /** 跳过进入容器 (只在值为容器时有效) **/
    void skipEnter();

    /**
     * 可中断的遍历字段项变量
     *
     * @author zhaohuihua
     * @version 20230527
     */
    interface Breakable {

        /** 是否跳过所有, 立即停止 **/
        boolean isSkipAll();

        /** 是否跳过后续节点 **/
        boolean isSkipAfter();

        /** 是否跳过进入容器 (只在值为容器时有效) **/
        boolean isSkipEnter();
    }
}
