package com.gitee.qdbp.able.model.entry;

import java.util.regex.Pattern;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 基础字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
abstract class BaseEntryItem implements EntryItem, EntryItem.Resetable {

    private static final Pattern CLEAR_NUMBER_INDEX = Pattern.compile("(^\\[[+-]?\\d+]\\.|\\[[+-]?\\d+])");

    protected final String key;
    protected final String name;
    protected String fields;
    protected Object value;
    protected boolean handled;

    BaseEntryItem(String key, String name, Object value) {
        this.key = key;
        this.name = name;
        this.value = value;
        this.handled = false;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public String getFields() {
        if (this.fields == null) {
            this.fields = key == null ? null : CLEAR_NUMBER_INDEX.matcher(key).replaceAll("");
        }
        return this.fields;
    }

    @Override
    public final boolean isCollection() {
        return VerifyTools.isCollection(this.value);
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