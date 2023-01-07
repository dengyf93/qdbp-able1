package com.gitee.qdbp.able.model.reusable;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 值栈容器, 用于处理值栈本身的操作<br>
 * 该类可以在业务侧自定义, 必须有Map入参的构造函数<br>
 * 在taglib中, 通过@StackWrapper=com.gitee.qdbp.staticize.common.StackWrapper自定义<br>
 * 该类的所有方法可以在el表达式中以@形式调用, 如@contains(user.account)<br>
 * 在BaseTag.refreshStack方法将stack用StackWrapper封装保存到stack中<br>
 *
 * @author zhaohuihua
 * @version 20210422
 */
public class StackWrapper {

    protected final Map<String, Object> map;

    public StackWrapper(Map<String, Object> map) {
        this.map = map;
    }

    /**
     * 判断Map中是否存在指定的KEY
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否存在
     */
    public boolean contains(String key) {
        return MapTools.containsKey(map, key);
    }

    /**
     * 判断Map中KEY对应的值是否为空<br>
     * 如果不存在该KEY将返回true
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否为空
     */
    public boolean isBlank(String key) {
        if (!MapTools.containsKey(map, key)) {
            return true;
        }
        Object value = MapTools.getValue(map, key);
        return VerifyTools.isBlank(value);
    }

    /**
     * 判断Map中KEY对应的值是否不为空<br>
     * 如果不存在该KEY将返回false
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否不为空
     */
    public boolean isNotBlank(String key) {
        if (!MapTools.containsKey(map, key)) {
            return false;
        }
        Object value = MapTools.getValue(map, key);
        return VerifyTools.isNotBlank(value);
    }

    /**
     * has就是isNotBlank的别名<br>
     * 判断Map中KEY对应的值是否不为空<br>
     * 如果不存在该KEY将返回false
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否不为空
     */
    public boolean has(String key) {
        return isNotBlank(key);
    }

    /**
     * 获取Map中KEY对应的值的长度<br>
     * 如果对象不存在或对象不能获取长度则返回0
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 值的长度
     */
    public int length(String key) {
        Object value = MapTools.getValue(map, key);
        if (value == null) {
            return 0;
        }
        if (value instanceof CharSequence) {
            return ((CharSequence) value).length();
        } else if (value instanceof Collection) {
            return ((Collection<?>) value).size();
        } else if (value instanceof Map) {
            return ((Map<?, ?>) value).size();
        } else if (value instanceof Iterator) {
            Iterator<?> iterator = (Iterator<?>) value;
            int count = 0;
            while (iterator.hasNext()) {
                count++;
                iterator.next();
            }
            return count;
        } else if (value instanceof Iterable) {
            Iterable<?> iterable = (Iterable<?>) value;
            Iterator<?> iterator = iterable.iterator();
            int count = 0;
            while (iterator.hasNext()) {
                count++;
                iterator.next();
            }
            return count;
        } else if (value instanceof Enumeration) {
            Enumeration<?> enums = (Enumeration<?>) value;
            int count = 0;
            while (enums.hasMoreElements()) {
                count++;
                enums.nextElement();
            }
            return count;
        } else {
            Class<?> clazz = value.getClass();
            if (clazz.isArray()) {
                try {
                    return Array.getLength(value);
                } catch (IllegalArgumentException e) {
                    return 0;
                }
            } else {
                return 0;
            }
        }
    }

    /**
     * 判断Map中KEY对应的值是不是指定的类型
     * 
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 目标类型
     * @return 是不是指定的类型
     */
    public boolean typeis(String key, String clazz) {
        if (clazz == null) {
            return false;
        }
        if ("undefined".equals(clazz)) {
            return !MapTools.containsKey(map, key);
        }
        Object value = MapTools.getValue(map, key);
        if ("null".equals(clazz)) {
            return value == null;
        }
        if (value == null) {
            return false;
        }

        Class<?> valueClass = value.getClass();
        if ("int".equalsIgnoreCase(clazz)) {
            return valueClass == int.class || valueClass == Integer.class;
        }
        if ("array".equalsIgnoreCase(clazz)) {
            return valueClass.isArray();
        }
        if ("list".equalsIgnoreCase(clazz)) {
            return List.class.isAssignableFrom(valueClass);
        }
        if ("map".equalsIgnoreCase(clazz)) {
            return Map.class.isAssignableFrom(valueClass);
        }
        if ("iterable".equalsIgnoreCase(clazz)) {
            return Iterable.class.isAssignableFrom(valueClass);
        }
        if ("number".equalsIgnoreCase(clazz)) {
            return valueClass == int.class || valueClass == long.class || valueClass == double.class
                    || valueClass == float.class || valueClass == short.class || valueClass == byte.class
                    || Number.class.isAssignableFrom(valueClass);
        }

        if (valueClass.getName().equals(clazz)) {
            return true;
        }
        if (clazz.indexOf('.') < 0) {
            if (valueClass.getSimpleName().equalsIgnoreCase(clazz)) {
                return true;
            }
        }

        try {
            Class<?> classInstance = Class.forName(clazz);
            return classInstance.isAssignableFrom(valueClass);
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
