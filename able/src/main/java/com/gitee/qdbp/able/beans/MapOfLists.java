package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 用来装List对象的Map容器, key是List的序号
 *
 * @author zhaohuihua
 * @version 20230315
 */
public class MapOfLists<T> extends LinkedHashMap<String, T> {

    private static final long serialVersionUID = -1985897783368043967L;

    public MapOfLists(List<? extends T> list) {
        for (int i = 0; i < list.size(); i++) {
            this.put(String.valueOf(i), list.get(i));
        }
    }

    public List<T> content() {
        return new ArrayList<>(this.values());
    }
}
