package com.gitee.qdbp.able.model.entry;

import java.util.regex.Pattern;

/**
 * 基础字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
abstract class BaseEntryItem implements EntryItem, EntryItem.Resetable {

    private static final Pattern CLEAR_NUMBER_INDEX = Pattern.compile("(^\\[[+-]?\\d+]\\.|\\[[+-]?\\d+])");

    protected String key;
    protected String name;
    protected Object value;
    protected boolean handled;

    protected BaseEntryItem init(String key, String name, Object value) {
        this.key = key;
        this.name = name;
        this.value = value;
        this.handled = false;
        return this;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public String getFields() {
        return key == null ? null : CLEAR_NUMBER_INDEX.matcher(key).replaceAll("");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public void setValue(Object value) {
        this.resetValue(value);
        this.handled = true;
    }

    @Override
    public boolean handled() {
        return this.handled;
    }

}