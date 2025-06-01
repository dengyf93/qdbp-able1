package com.gitee.qdbp.able.model.entry;

import java.lang.reflect.Array;

/**
 * 父容器为Object[]的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ObjectsEntryItem extends BaseEntryItem {

    private final Object object;
    private final int index;

    public ObjectsEntryItem(Object object, String key, String name, int index, Object value) {
        super(key, name, value);
        this.object = object;
        this.index = index;
    }

    @Override
    public boolean inCollection() {
        return true;
    }

    @Override
    public void resetValue(Object value) {
        int i = index >= 0 ? index : Array.getLength(object) + index;
        Array.set(object, i, value);
        this.value = value;
    }
}