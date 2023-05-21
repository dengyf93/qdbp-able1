package com.gitee.qdbp.able.model.reusable;

import java.util.Map;

/**
 * 附加数据
 *
 * @author zhaohuihua
 * @version 20220130
 */
public interface ExtraBase {

    /** 获取附加数据 **/
    Map<String, Object> getExtra();

    /** 设置附加数据 **/
    void setExtra(Map<String, Object> extra);

    /** 是否存在指定的附加数据 **/
    boolean containsExtra(String key);

    /** 获取指定的附加数据 **/
    Object getExtra(String key);

    /** 获取指定类型的附加数据 **/
    <T> T getExtra(String key, Class<T> clazz);

    /** 设置指定的附加数据 **/
    void putExtra(String key, Object value);

    /** 设置附加信息 **/
    void putExtra(Map<String, ?> extra);
}
