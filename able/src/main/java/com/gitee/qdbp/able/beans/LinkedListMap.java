package com.gitee.qdbp.able.beans;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.MapTools;

/**
 * 用来装List对象的容器
 *
 * @author zhaohuihua
 * @version 20230315
 */
public class LinkedListMap extends LinkedHashMap<String, Object> {

    private static final long serialVersionUID = -1985897783368043967L;

    public LinkedListMap(List<Map<String, Object>> list) {
        for (int i = 0; i < list.size(); i++) {
            this.put(String.valueOf(i), list.get(i));
        }
    }

    public List<Map<String, Object>> content() {
        return MapTools.toJsonMaps(this.values());
    }
}
