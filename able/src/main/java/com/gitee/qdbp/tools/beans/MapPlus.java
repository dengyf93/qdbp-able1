package com.gitee.qdbp.tools.beans;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 增强的map
 *
 * @author zhaohuihua
 * @version 20221207
 */
public class MapPlus extends LinkedHashMap<String, Object> {
    private static final long serialVersionUID = 4479911245968765771L;

    private final ModifyStatus modifyStatus = new ModifyStatus();

    public MapPlus() {
    }

    public MapPlus(int initialCapacity) {
        super(initialCapacity);
    }

    public MapPlus(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public MapPlus(Map<? extends String, ?> m) {
        super();
        putAll(m);
    }

    @Override
    public void putAll(Map<? extends String, ?> m) {
        this.modifyStatus.checkModifiable();
        if (m != null) {
            for (Map.Entry<? extends String, ?> entry : m.entrySet()) {
                put(entry.getKey(), entry.getValue());
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object put(String key, Object value) {
        this.modifyStatus.checkModifiable();
        if (key == null) {
            return super.put(null, value);
        } else if (key.indexOf('.') <= 0) {
            return super.put(key, value);
        }

        List<String> keys = StringTools.splits(key, '.');
        Iterator<String> iterator = keys.iterator();

        Map<String, Object> parent = this;
        while (iterator.hasNext()) {
            String name = iterator.next();

            Object older = parent.get(name);
            if (iterator.hasNext()) {
                // 有下一级
                if (older instanceof Map) {
                    parent = (Map<String, Object>) older;
                } else {
                    // 如果之前有a.b.c, 新加一个a.b.c.d, 则用map覆盖掉a.b.c
                    MapPlus newer = new MapPlus();
                    parent.put(name, newer);
                    parent = newer;
                }
            } else {
                // 没有下一级
                return parent.put(name, value);
            }
        }
        return null;
    }

    @Override
    public Object remove(Object key) {
        this.modifyStatus.checkModifiable();
        if (key == null) {
            return super.remove(null);
        } else if (key instanceof String && ((String) key).indexOf('.') > 0) {
            return MapTools.removeKey(this, (String) key);
        } else {
            return super.remove(key);
        }
    }

    @Override
    public Object get(Object key) {
        if (key == null || super.containsKey(key)) {
            return super.get(key);
        }
        String sk = key.toString();
        if (isComplexKey(sk)) {
            return ReflectTools.getDepthValue(this, sk);
        } else {
            return null;
        }
    }

    /**
     * 判断Map中是否存在指定的KEY
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否存在
     */
    @Override
    public boolean containsKey(Object key) {
        if (key == null || super.containsKey(key)) {
            return super.containsKey(key);
        }
        String sk = key.toString();
        if (isComplexKey(sk)) {
            return ReflectTools.containsDepthFields(this, sk);
        } else {
            return false;
        }
    }

    /**
     * 获取字符串类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, MapTools.getString("xxx")将返回null
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     */
    public String getString(String key) {
        return MapTools.getString(this, key);
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100(Integer), MapTools.getValue("xxx", Double.class)将返回null
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值
     */
    public <T> T getValue(String key, Class<T> clazz) {
        return MapTools.getValue(this, key, clazz);
    }

    /**
     * 获取指定类型的Map值
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param defaults 值不存在或值类型不匹配时返回的默认值
     * @param clazz 指定类型
     * @return Map值
     */
    public <T> T getValue(String key, T defaults, Class<T> clazz) {
        return MapTools.getValue(this, key, defaults, clazz);
    }

    /**
     * 获取指定类型的Map值列表
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值列表, 值不存在时将返回空List而不是null
     */
    public <T> List<T> getList(String key, Class<T> clazz) {
        return MapTools.getList(this, key, clazz);
    }

    /**
     * 获取子Map
     *
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @return 子Map, 值不存在时将返回空Map而不是null
     */
    public Map<String, Object> getSubMap(String key) {
        return MapTools.getSubMap(this, key);
    }

    /**
     * 获取子Map数组
     *
     * @param key KEY, 支持多级, 如user.addresses
     * @return 子Map数组, 值不存在时将返回空List而不是null
     */
    public List<Map<String, Object>> getSubMaps(String key) {
        return MapTools.getSubMaps(this, key);
    }

    /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
    public MapPlus lockToUnmodifiable() {
        this.modifyStatus.lockToUnmodifiable();
        return this;
    }

    protected boolean isComplexKey(String key) {
        return key.indexOf('.') > 0 || key.indexOf('|') > 0 || key.indexOf('[') > 0 && key.indexOf(']') > 0;
    }

    /**
     * 将任意Map转换为MapPlus
     *
     * @param map 源MapPlus
     * @return MapPlus
     */
    public static MapPlus of(Map<?, ?> map) {
        MapPlus result = new MapPlus();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            if (key == null) {
                result.put(null, entry.getValue());
            } else {
                result.put(key.toString(), entry.getValue());
            }
        }
        return result;
    }
}
