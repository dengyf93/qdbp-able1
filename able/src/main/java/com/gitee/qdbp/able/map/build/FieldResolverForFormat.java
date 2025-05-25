package com.gitee.qdbp.able.map.build;

import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.FormatTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 格式化日期或数字
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("format")
public class FieldResolverForFormat implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForFormat defaults = new FieldResolverForFormat();

    /**
     * 格式化日期或数字
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @format(yyyy年MM月dd日) / @format(#,###.00)
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return fieldValue;
        }
        String pattern = rule.getParams().get(0);
        return FormatTools.formatValue(fieldValue, pattern);
    }
}