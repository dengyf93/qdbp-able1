package com.gitee.qdbp.able.model.reusable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.tools.utils.MapTools;

/**
 * 附加数据
 *
 * @author zhaohuihua
 * @version 151020
 */
public class ExtraData implements Serializable, ExtraBase {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 附加数据 **/
    private Map<String, Object> extra;

    public ExtraData() {
    }

    public ExtraData(Map<String, Object> extra) {
        this.extra = extra;
    }

    /** 获取附加数据 **/
    @Override
    public Map<String, Object> getExtra() {
        return extra;
    }

    /** 设置附加数据 **/
    @Override
    public void setExtra(Map<String, Object> extra) {
        this.extra = extra;
    }

    /** 是否存在指定的附加数据 **/
    @Override
    public boolean containsExtra(String key) {
        return this.extra != null && this.extra.containsKey(key);
    }

    /** 获取指定的附加数据 **/
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getExtra(String key) {
        return this.extra == null ? null : (T) this.extra.get(key);
    }

    /** 获取指定类型的附加数据 **/
    @Override
    public <T> T getExtra(String key, Class<T> clazz) {
        return this.extra == null ? null : MapTools.getValue(this.extra, key, clazz);
    }

    /** 设置指定的附加数据 **/
    @Override
    public void putExtra(String key, Object value) {
        if (this.extra == null) {
            this.extra = new HashMap<>();
        }
        this.extra.put(key, value);
    }

    /** 设置附加信息 **/
    @Override
    public void putExtra(Map<String, ?> extra) {
        if (extra == null || extra.isEmpty()) {
            return;
        }
        if (this.extra == null) {
            this.extra = new HashMap<>();
        }
        this.extra.putAll(extra);
    }
}
