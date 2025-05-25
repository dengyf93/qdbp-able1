package com.gitee.qdbp.tools.convert;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.tools.utils.MapTools;

/**
 * 批量查询字典
 *
 * @author zhaohuihua
 * @version 20250525
 */
public class FieldResolverForDict extends BaseDictFieldResolver {

    public static final FieldResolverForDict defaults = new FieldResolverForDict();

    @Override
    protected Map<String, Map<String, Object>> queryFieldValue(String key, Collection<KeyString> values) {
        Map<String, Map<String, Object>> maps = new LinkedHashMap<>();
        maps.put("GENDER", MapTools.create("1", "男", "2", "女", "3", "未知"));
        maps.put("DATA_STATE", MapTools.create("E", "有效", "D", "无效"));
        return maps;
    }
}
