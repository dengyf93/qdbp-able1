package com.gitee.qdbp.able.model.entry;

import java.util.Collection;

/**
 * 父容器为List的遍历字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ListEachEntry extends ListEntryItem implements EachEntry, EachEntry.Breakable {

    private boolean skipAll;
    private boolean skipAfter;
    private boolean skipEnter;

    public ListEachEntry(Collection<?> list) {
        super(list);
    }

    @Override
    public ListEachEntry init(String path, String name, int index, Object value) {
        super.init(path, name, index, value);
        this.skipAll = false;
        this.skipAfter = false;
        this.skipEnter = false;
        return this;
    }

    public void skipAll() {
        this.skipAll = true;
    }

    public void skipAfter() {
        this.skipAfter = true;
    }

    public void skipEnter() {
        this.skipEnter = true;
    }

    public boolean isSkipAll() {
        return skipAll;
    }

    public boolean isSkipAfter() {
        return skipAfter;
    }

    public boolean isSkipEnter() {
        return skipEnter;
    }
}