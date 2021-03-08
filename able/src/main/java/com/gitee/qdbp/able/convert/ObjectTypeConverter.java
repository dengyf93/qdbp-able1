package com.gitee.qdbp.able.convert;

/**
 * 对象类型转换接口
 *
 * @author zhaohuihua
 * @version 20210306
 */
public interface ObjectTypeConverter {

    <T> T convert(Object value, Class<T> clazz);
}
