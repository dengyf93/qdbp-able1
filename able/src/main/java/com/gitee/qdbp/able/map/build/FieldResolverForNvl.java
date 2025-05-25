package com.gitee.qdbp.able.map.build;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 空值转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("nvl")
public class FieldResolverForNvl implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForNvl defaults = new FieldResolverForNvl();

    /**
     * 空值转换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @nvl({field:'amount'}, {field:'../amount'}, 0)
    // @nvl('new List()') // 如果是空值则转换为List对象
    // @nvl(now) // 如果是空值则转换为当前时间
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isNotBlank(fieldValue)) {
            return fieldValue;
        }
        if (VerifyTools.isBlank(rule.getParams())) {
            return null;
        }
        for (String param : rule.getParams()) {
            if (VerifyTools.isBlank(param)) {
                continue;
            }
            if ("now".equals(param)) {
                return new Date();
            }
            if (StringTools.isExists(param, "new List<>()", "new ArrayList<>()", "new List()", "new ArrayList()")) {
                return new ArrayList<>();
            }
            if (StringTools.isExists(param, "new Set<>()", "new LinkedHashSet<>()")) {
                return new LinkedHashSet<>();
            }
            if (StringTools.isExists(param, "new Map<>()", "new HashMap<>()", "new Map()", "new HashMap()")) {
                return new HashMap<>();
            }
            if (StringTools.isExists(param, "new LinkedHashMap<>()", "new LinkedHashMap()")) {
                return new LinkedHashMap<>();
            }
            if (VerifyTools.isJsonObjectString(param)) {
                // 参数是表达式, 获取参数值
                Object paramValue = resolveJsonParamFieldValue(JsonTools.parseAsMap(param), context);
                if (VerifyTools.isNotBlank(paramValue)) {
                    return paramValue;
                }
            } else {
                // 参数不是表达式, 直接返回参数
                String configField = context.field().getConfigField();
                return ConvertTools.tryParsePrimitiveValue(configField, param);
            }
        }
        return null;
    }

    /** 获取Json参数值 **/
    protected Object resolveJsonParamFieldValue(Map<String, Object> json, FieldContext context) {
        if (json.containsKey("field")) {
            String configField = context.field().getConfigField();
            String paramField = MapTools.getString(json, "field");
            FieldResult item = context.parseFieldValue(configField, paramField, BuildOptions.MODE_B);
            if (VerifyTools.isNotBlank(item.getFieldValue())) {
                return item.getFieldValue();
            }
        }
        if (json.containsKey("defaults")) {
            return json.get("defaults");
        }
        return null;
    }
}