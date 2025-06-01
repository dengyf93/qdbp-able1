package com.gitee.qdbp.able.map.walk;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.model.entry.EachEntry;
import com.gitee.qdbp.able.model.entry.EntryItem;
import com.gitee.qdbp.able.model.entry.ListEachEntry;
import com.gitee.qdbp.able.model.entry.MapEachEntry;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * Map遍历
 *
 * @author zhaohuihua
 * @version 20250601
 */
class MapWalkInstance implements MapWalker {

    /**
     * 深度遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param map 根Map对象
     * @param interceptor 拦截处理器
     */
    public void each(Map<String, Object> map, EachInterceptor interceptor) {
        doEachMap(null, map, interceptor);
    }

    /**
     * 深层遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param list 根Map对象数组
     * @param interceptor 拦截处理器
     */
    public void each(List<?> list, EachInterceptor interceptor) {
        doEachList(null, list, interceptor);
    }

    private static boolean doEachMap(String parentPath, Map<String, Object> map, EachInterceptor interceptor) {
        for (Map.Entry<String, Object> item : map.entrySet()) {
            if (item.getKey() == null || item.getKey().trim().isEmpty()) {
                continue;
            }
            String fieldName = item.getKey();
            String fieldPath = StringTools.concat('.', parentPath, fieldName);
            Object fieldValue = item.getValue();
            MapEachEntry entry = new MapEachEntry(map, fieldPath, fieldName, fieldValue);
            // 调用拦截函数
            interceptor.intercept(entry);
            if (entry.isSkipAll()) {
                // 跳过全部
                return false;
            }
            if (entry.isSkipAfter()) {
                // 跳过当前容器中的后续字段
                break;
            }
            if (!entry.isSkipEnter() && entry.getValue() != null) {
                // 递归进入字段内部
                boolean isContinue = doEnterEntryValue(entry, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean doEachList(String parentPath, List<?> list, EachInterceptor interceptor) {
        for (int i = 0; i < list.size(); i++) {
            String childName = "[" + i + "]";
            String childPath = StringTools.concatFieldPaths(parentPath, childName);
            Object childValue = list.get(i);
            ListEachEntry entry = new ListEachEntry(list, childPath, childName, i, childValue);
            // 调用拦截函数
            interceptor.intercept(entry);
            if (entry.isSkipAll()) {
                // 跳过全部
                return false;
            }
            if (entry.isSkipAfter()) {
                // 跳过当前容器中的后续字段
                break;
            }
            if (!entry.isSkipEnter() && entry.getValue() != null) {
                boolean isContinue = doEnterEntryValue(entry, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean doEnterEntryValue(EachEntry entry, EachInterceptor interceptor) {
        String fieldPath = entry.getKey();
        Object fieldValue = entry.getValue();
        List<Object> list = ConvertTools.parseList(fieldValue);
        if (list.size() == 1 && list.get(0) == fieldValue) {
            // 不是数组
            if (fieldValue instanceof Map) {
                Map<String, Object> child = MapTools.toJsonMap((Map<?, ?>) fieldValue);
                boolean isContinue = doEachMap(fieldPath, child, interceptor);
                if (!isContinue) {
                    return false;
                }
            } else if (!ReflectTools.isPrimitive(fieldValue.getClass(), false)) {
                // 将Java对象转换为Map对象, 需要覆盖设置到容器中去
                Map<String, Object> child = JsonTools.beanToMap(fieldValue, true, false);
                if (entry instanceof EntryItem.Resetable) {
                    ((EntryItem.Resetable) entry).resetValue(child);
                }
                boolean isContinue = doEachMap(fieldPath, child, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        } else {
            // 遍历过程中ConvertTools.parseList改变了fieldValue结构
            // 例如Collection对象会转换为List对象
            // 需要覆盖设置到容器中去, 否则对List内容的修改无法变量入参对象
            if (entry instanceof EntryItem.Resetable) {
                ((EntryItem.Resetable) entry).resetValue(list);
            }
            // 遍历list内容
            boolean isContinue = doEachList(fieldPath, list, interceptor);
            if (!isContinue) {
                return false;
            }
        }
        return true;
    }
}
