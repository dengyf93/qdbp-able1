package com.gitee.qdbp.able.map.build;

import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;

/**
 * 清除前后空格
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("trim")
public class FieldResolverForTrim implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForTrim defaults = new FieldResolverForTrim();

    /**
     * 清除前后空格
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @trim()
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (fieldValue instanceof String) {
            return ((String) fieldValue).trim();
        } else {
            return fieldValue;
        }
    }
}