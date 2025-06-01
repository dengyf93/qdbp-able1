package com.gitee.qdbp.able.model.entry;

/**
 * 字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public interface EntryItem {

    /** KEY, 如 xxx.yyy[0].zzz[1] **/
    String getKey();

    /** 字段路径, 如 xxx.yyy.zzz **/
    String getFields();

    /** 名称, path的最后一段, 如 [1] **/
    String getName();

    /** 当前值是不是集合对象 **/
    boolean isCollection();

    /** 上级对象是不是集合对象 **/
    boolean inCollection();

    /** 值 **/
    Object getValue();

    /** 修改值 **/
    void setValue(Object value);

    /** 是否已处理 (是否调用了setValue方法, 用于遍历后判断有没有被处理过) **/
    boolean handled();

    interface Resetable {

        /** 修改值, 但不改变handled **/
        void resetValue(Object value);
    }
}