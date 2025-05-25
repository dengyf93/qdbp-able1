package com.gitee.qdbp.able.map.build;

import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 在原值前面或后面追加字符串
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports({"prepend", "append"})
public class FieldResolverForPend implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForPend defaults = new FieldResolverForPend();

    /**
     * 在原值前面或后面追加字符串
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @append(万元)
    // @append({ separator:' ',field:'amountUnit -> @dict(AMOUNT_UNIT)' })
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(fieldValue)) {
            return null;
        }
        String param = rule.getParams().get(0);
        String separator = null;
        String targetValue;
        if (VerifyTools.isJsonObjectString(param)) {
            // @append({ separator: ' ', field: 'termUnit -> @dict(TERM_UNIT)' })
            Map<String, Object> json = JsonTools.parseAsMap(param);
            separator = MapTools.getString(json, "separator");
            Object value = resolveJsonParamFieldValue(json, context);
            targetValue = VerifyTools.isBlank(value) ? null : value.toString();
        } else {
            // @append(万元)
            targetValue = StringParser.unwrapQuotationMark(param);
        }
        if (VerifyTools.isBlank(targetValue)) {
            return fieldValue;
        }
        if ("prepend".equals(rule.getRuleType())) {
            return StringTools.concat(targetValue, separator, fieldValue.toString());
        } else {
            return StringTools.concat(fieldValue.toString(), separator, targetValue);
        }
    }


    /** 获取Json参数值 **/
    // { field:'amount' }
    // { field:'termUnit -> @dict(TERM_UNIT)' }
    private Object resolveJsonParamFieldValue(Map<String, Object> json, FieldContext context) {
        if (json.containsKey("field")) {
            String configField = context.field().getConfigField();
            String paramField = MapTools.getString(json, "field");
            MapBuilder.FieldResult item = context.parseFieldValue(configField, paramField, BuildOptions.MODE_B);
            if (VerifyTools.isNotBlank(item.getFieldValue())) {
                return item.getFieldValue();
            }
        }
        return null;
    }
}