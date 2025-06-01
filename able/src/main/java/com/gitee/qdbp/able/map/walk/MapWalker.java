package com.gitee.qdbp.able.map.walk;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.model.entry.EachEntry;

/**
 * Map遍历
 *
 * @author zhaohuihua
 * @version 20250601
 */
public interface MapWalker {

    /** 默认实例 **/
    MapWalker defaults = new MapWalkInstance();

    /**
     * 深度遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param map 根Map对象
     * @param interceptor 拦截处理器
     */
    void each(Map<String, Object> map, EachInterceptor interceptor);

    /**
     * 深层遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param list 根Map对象数组
     * @param interceptor 拦截处理器
     */
    void each(List<?> list, EachInterceptor interceptor);


    /** 遍历Map的拦截处理器 **/
    interface EachInterceptor {

        /**
         * 拦截处理方法
         *
         * @param entry 当前值
         */
        void intercept(EachEntry entry);
    }
}
