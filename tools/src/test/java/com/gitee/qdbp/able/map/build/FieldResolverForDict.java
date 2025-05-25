package com.gitee.qdbp.able.map.build;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.beans.KeyString;

/**
 * 批量查询字典
 *
 * @author zhaohuihua
 * @version 20250525
 */
@Supports("dict")
public class FieldResolverForDict extends BaseDictFieldResolver {

    public static final FieldResolverForDict defaults = new FieldResolverForDict();

    @Override
    protected Map<String, Map<String, Object>> queryFieldValue(String key, Collection<KeyString> values) {
        Map<String, Object> gender = new LinkedHashMap<>();
        gender.put("1", "男");
        gender.put("2", "女");
        gender.put("3", "未知");

        Map<String, Object> dateState = new LinkedHashMap<>();
        dateState.put("E", "有效");
        dateState.put("D", "无效");

        Map<String, Map<String, Object>> maps = new LinkedHashMap<>();
        maps.put("GENDER", gender);
        maps.put("DATA_STATE", dateState);
        return maps;
    }
}
