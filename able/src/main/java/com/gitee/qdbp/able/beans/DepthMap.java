package com.gitee.qdbp.able.beans;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import com.gitee.qdbp.tools.utils.MapTools;

/**
 * 深度路径Map, 用于Ognl取值<br>
 * a.b.c, a.b.c.d 不能共存, 保留路径最深的a.b.c.d
 *
 * <pre>
 * DepthMap dpm = new DepthMap();
 * dpm.put("author", "xxx"); // 该设置无效, 会被后面的覆盖掉
 * dpm.put("author.code", 100);
 * dpm.put("author.name", "zhaohuihua");
 *
 * dpm.put("code.folder.service", "service");
 * dpm.put("code.folder.page", "views");
 * // dpm.put("code.folder", "java"); // 该设置会将上面两行覆盖掉
 *
 * Map<String, Object> map = dpm.map();
 *
 * dpm.get("author"); -- Map({code=100, name=zhaohuihua})
 * dpm.get("author.code"); -- 100
 * dpm.get("author.name"); -- zhaohuihua
 *
 * dpm.get("code.folder"); -- Map({service=service, page=views})
 * dpm.get("code.folder.service"); -- service
 * dpm.get("code.folder.page"); -- views
 * </pre>
 *
 * @author zhaohuihua
 * @version 151221
 */
public class DepthMap implements Copyable, Serializable {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    private Map<String, Object> map = new HashMap<>();

    public DepthMap() {
    }

    public DepthMap(Map<String, Object> map) {
        this.map = map;
    }

    @SuppressWarnings("unchecked")
    public DepthMap put(String key, Object value) {
        MapTools.putValue(map, key, value);
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) MapTools.getValue(map, key);
    }

    /**
     * 判断Map中是否存在指定的KEY
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否存在
     */
    public boolean containsKey(String key) {
        return MapTools.containsKey(map, key);
    }

    /**
     * 获取字符串类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, ConvertTools.getString("xxx")将返回null
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     */
    public String getString(String key) {
        return MapTools.getString(map, key);
    }

    /**
     * 获取Map值
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return Map值
     */
    public Object getValue(String key) {
        return MapTools.getValue(map, key);
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100(Integer), ConvertTools.getValue("xxx", Double.class)将返回null
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值
     */
    public <T> T getValue(String key, Class<T> clazz) {
        return MapTools.getValue(map, key, clazz);
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100(Integer), ConvertTools.getValue("xxx", Double.class)将返回null
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param defaults 值不存在或值类型不匹配时返回的默认值
     * @param clazz 指定类型
     * @return Map值
     */
    public <T> T getValue(String key, T defaults, Class<T> clazz) {
        return MapTools.getValue(map, key, defaults, clazz);
    }

    /**
     * 获取指定类型的Map值列表
     *
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值列表, 值不存在时将返回空List而不是null
     */
    public <T> List<T> getList(String key, Class<T> clazz) {
        return MapTools.getList(map, key, clazz);
    }

    /**
     * 获取子Map
     *
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @return 子Map, 值不存在时将返回空Map而不是null
     */
    public Map<String, Object> getSubMap(String key) {
        return MapTools.getSubMap(map, key);
    }

    /**
     * 获取子Map数组
     *
     * @param key KEY, 支持多级, 如user.addresses
     * @return 子Map数组, 值不存在时将返回空List而不是null
     */
    public List<Map<String, Object>> getSubMaps(String key) {
        return MapTools.getSubMaps(map, key);
    }

    public Map<String, Object> map() {
        return map;
    }

    @Override
    public DepthMap copy() {
        DepthMap n = new DepthMap();
        n.map.putAll(this.map);
        return n;
    }

    /**
     * 从资源文件中读取所有指定前缀的配置内容
     * 
     * @param setting 资源文件
     * @param prefix 前缀
     * @return DepthMap
     */
    public static DepthMap load(Properties setting, String prefix) {

        if (!prefix.endsWith(".")) {
            prefix = prefix + ".";
        }

        DepthMap dpm = new DepthMap();
        for (Entry<Object, Object> e : setting.entrySet()) {
            String key = e.getKey().toString();
            if (key.startsWith(prefix)) {
                dpm.put(key.substring(prefix.length()), e.getValue());
            }
        }
        return dpm;
    }
}
