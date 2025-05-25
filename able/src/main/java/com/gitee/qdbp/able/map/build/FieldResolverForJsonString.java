package com.gitee.qdbp.able.map.build;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.beans.LinkedListMap;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 解析json字符串
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports({"parseAsMap", "parseAsMaps"})
public class FieldResolverForJsonString implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForJsonString defaults = new FieldResolverForJsonString();

    /**
     * 解析json字符串
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @parseAsMap() / @parseAsMaps()
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (!(fieldValue instanceof String)) {
            return null;
        }
        String string = (String) fieldValue;
        if ("parseAsMap".equals(rule.getRuleType())) {
            if (VerifyTools.isJsonObjectString(string)) {
                return JsonTools.parseAsMap(string);
            } else if (VerifyTools.isJsonArrayString(string)) {
                List<Map<String, Object>> maps = JsonTools.parseAsMaps(string);
                return new LinkedListMap(maps);
            }
        } else if ("parseAsMaps".equals(rule.getRuleType())) {
            if (VerifyTools.isJsonObjectString(string)) {
                Map<String, Object> map = JsonTools.parseAsMap(string);
                return ConvertTools.parseList(map);
            } else if (VerifyTools.isJsonArrayString(string)) {
                return JsonTools.parseAsMaps(string);
            }
        }
        return null;
    }
}