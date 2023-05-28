package com.gitee.qdbp.able.model.entry;

import java.util.Map;

/**
 * 父容器为Map的遍历字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class MapEachEntry extends MapEntryItem implements EachEntry, EachEntry.Breakable {

    private boolean skipAll;
    private boolean skipAfter;
    private boolean skipEnter;

    public MapEachEntry(Map<String, Object> map) {
        super(map);
    }

    @Override
    public MapEachEntry init(String key, String name, Object value) {
        super.init(key, name, value);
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