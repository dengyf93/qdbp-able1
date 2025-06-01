package com.gitee.qdbp.able.model.entry;

import java.util.Map;

/**
 * 父容器为Map的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class MapEntryItem extends BaseEntryItem {

    private final Map<?, ?> map;

    public MapEntryItem(Map<?, ?> map, String key, String name, Object value) {
        super(key, name, value);
        this.map = map;
    }

    @Override
    public boolean inCollection() {
        return false;
    }

    @Override
    public void resetValue(Object value) {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) this.map;
        map.put(this.name, value);
        this.value = value;
    }

}