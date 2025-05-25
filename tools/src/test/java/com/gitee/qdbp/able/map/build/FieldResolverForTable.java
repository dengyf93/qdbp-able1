package com.gitee.qdbp.able.map.build;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.QueryKey;

/**
 * 批量从数据库查询
 *
 * @author zhaohuihua
 * @version 20250525
 */
@Supports("table")
public class FieldResolverForTable extends BaseTableFieldResolver {

    public static final FieldResolverForTable defaults = new FieldResolverForTable();

    @Override
    protected Map<String, Object> queryFieldValue(QueryKey key, Collection<String> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (key.getDataType().equalsIgnoreCase("SYS_USER")) {
            result.put("U00003", "张三");
            result.put("U00004", "李四");
            result.put("U00005", "王五");
            result.put("U00006", "赵六");
        } else if (key.getDataType().equalsIgnoreCase("SYS_DEPART")) {
            result.put("D00001", "综合管理部");
            result.put("D00002", "法律事务部");
            result.put("D00003", "市场运营部");
        }
        return result;
    }
}
