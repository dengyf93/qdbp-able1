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

    public MapEntryItem(Map<?, ?> map) {
        this.map = map;
    }

    @Override
    public boolean isCollection() {
        return false;
    }

    public MapEntryItem init(String key, String name, Object value) {
        super.init(key, name, value);
        return this;
    }

    @Override
    public void resetValue(Object value) {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) this.map;
        map.put(this.name, value);
        this.value = value;
    }

}