package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.model.entry.EntryItem;
import com.gitee.qdbp.able.model.entry.ListEntryItem;
import com.gitee.qdbp.able.model.entry.MapEntryItem;
import com.gitee.qdbp.able.model.entry.ObjectEntryItem;
import com.gitee.qdbp.able.model.entry.ObjectsEntryItem;
import com.gitee.qdbp.able.model.entry.ReadonlyEntryItem;
import com.gitee.qdbp.able.model.reusable.ExpressionMap;
import com.gitee.qdbp.tools.parse.StringParser;

/**
 * 反射工具类
 *
 * @author zhaohuihua
 * @version 170526
 */
public abstract class ReflectTools {

    /** 静态工具类私有构造方法 **/
    private ReflectTools() {
    }

    /**
     * 从对象中获取字段值, 支持多级字段名<br>
     * 如 target = { domain:{ text:"baidu", url:"http://baidu.com" } }<br>
     * -- getDepthValue(target, "domain.text"); 返回 "baidu"<br>
     * 如 target = { domain:{ text:"baidu", url:"http://baidu.com" } }<br>
     * -- getDepthValue(target, "domain.name || domain.text"); 返回 "baidu"<br>
     * 如 list = [{ domain:{ text:"baidu", url:"http://baidu.com" } },<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"bing", url:"http://cn.bing.com" } }]<br>
     * -- getDepthValue(list, "[1].domain.text"); 返回 "bing"<br>
     * 如 data = { data: [<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"baidu", url:"http://baidu.com" } },<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"bing", url:"http://cn.bing.com" } }<br>
     * ] }<br>
     * -- getDepthValue(list, "data[1].domain.text"); 返回 "bing"<br>
     *
     * @param target 目标对象, 支持数组/List/Map/Bean
     * @param fieldNames 字段名, 支持带点的多级字段名/数组下标/负数下标
     * @return 字段值
     */
    @SuppressWarnings("unchecked")
    public static <T> T getDepthValue(Object target, String fieldNames) {
        VerifyTools.requireNotBlank(fieldNames, "field");
        if (target == null) {
            return null;
        }
        String[] orFields = StringTools.split(fieldNames, "||");
        for (String fields : orFields) {
            Object value = doGetDepthValue(target, fields);
            if (value != null) {
                return (T) value;
            }
        }
        return null;
    }

    private static Object doGetDepthValue(Object target, String fields) {
        // 将表达式以.或[]拆分为数组
        List<String> fieldNames = StringParser.splitsFields(fields);
        // 逐层取值
        Object value = target;
        for (int i = 0, z = fieldNames.size(); value != null && i < z; i++) {
            String field = fieldNames.get(i);
            if (value instanceof List) {
                value = getListFieldValue((List<?>) value, field);
            } else if (value instanceof Map) {
                value = getMapFieldValue((Map<?, ?>) value, field);
            } else if (value.getClass().isArray()) {
                value = getArrayFieldValue(value, field);
            } else if (value instanceof Iterable) {
                value = getIterableFieldValue((Iterable<?>) value, field);
            } else if (value instanceof Iterator) {
                value = getIteratorFieldValue((Iterator<?>) value, field);
            } else if (value instanceof Enumeration) {
                value = getEnumerationFieldValue((Enumeration<?>) value, field);
            } else {
                value = getFieldValue(value, field, false);
            }
        }
        return value;
    }

    private static Object getMapFieldValue(Map<?, ?> map, String fieldName) {
        if (map instanceof ExpressionMap) {
            return ((ExpressionMap) map).getOriginal(fieldName);
        } else {
            return map.get(fieldName);
        }
    }

    private static Object getArrayFieldValue(Object array, String fieldName) {
        Integer index = ConvertTools.toInteger(fieldName, null);
        return index == null ? null : getArrayFieldValue(array, index);
    }

    private static Object getArrayFieldValue(Object array, int index) {
        int size = Array.getLength(array);
        int i = index >= 0 ? index : size + index;
        return i < 0 || i >= size ? null : Array.get(array, i);
    }

    private static Object getListFieldValue(List<?> list, String fieldName) {
        Integer index = ConvertTools.toInteger(fieldName, null);
        return index == null ? null : getListFieldValue(list, index);
    }

    private static Object getListFieldValue(List<?> list, int index) {
        int size = list.size();
        int i = index >= 0 ? index : size + index;
        return i < 0 || i >= size ? null : list.get(i);
    }

    private static Object getIterableFieldValue(Iterable<?> iterable, String fieldName) {
        Integer index = ConvertTools.toInteger(fieldName, null);
        return index == null ? null : getIterableFieldValue(iterable, index);
    }

    private static Object getIterableFieldValue(Iterable<?> iterable, int index) {
        if (index >= 0) {
            int number = index;
            int i = 0;
            for (Object value : iterable) {
                if (i++ == number) {
                    return value;
                }
            }
            return null;
        } else {
            // Iterator只能循环一次, 因此需要使用List缓存起来
            int size = 0;
            { // 循环一次获取size
                for (Object ignore : iterable) {
                    size++;
                }
            }
            int number = size + index;
            if (number < 0 || number >= size) {
                return null;
            }
            { // 再次循环, 获取对象
                Iterator<?> iterator = iterable.iterator();
                int i = 0;
                while (iterator.hasNext()) {
                    Object value = iterator.next();
                    if (i++ == i) {
                        return value;
                    }
                }
            }
            return null;
        }
    }

    private static Object getIteratorFieldValue(Iterator<?> iterator, String fieldName) {
        Integer index = ConvertTools.toInteger(fieldName, null);
        return index == null ? null : getIteratorFieldValue(iterator, index);
    }

    private static Object getIteratorFieldValue(Iterator<?> iterator, int index) {
        if (index >= 0) {
            int i = 0;
            while (iterator.hasNext()) {
                Object value = iterator.next();
                if (i++ == index) {
                    return value;
                }
            }
            return null;
        } else {
            // Iterator只能循环一次, 因此需要使用List缓存起来
            List<Object> temp = new ArrayList<>();
            int size = 0;
            while (iterator.hasNext()) {
                size++;
                temp.add(iterator.next());
            }
            int i = size + index;
            return i < 0 || i >= size ? null : temp.get(i);
        }
    }

    private static Object getEnumerationFieldValue(Enumeration<?> enumeration, String fieldName) {
        Integer index = ConvertTools.toInteger(fieldName, null);
        return index == null ? null : getEnumerationFieldValue(enumeration, index);
    }

    private static Object getEnumerationFieldValue(Enumeration<?> enumeration, int index) {
        if (index >= 0) {
            int i = 0;
            while (enumeration.hasMoreElements()) {
                Object value = enumeration.nextElement();
                if (i++ == index) {
                    return value;
                }
            }
            return null;
        } else {
            // Enumeration只能循环一次, 因此需要使用List缓存起来
            List<Object> temp = new ArrayList<>();
            int size = 0;
            while (enumeration.hasMoreElements()) {
                size++;
                temp.add(enumeration.nextElement());
            }
            int i = size + index;
            return i < 0 || i >= size ? null : temp.get(i);
        }
    }

    /**
     * 从对象中获取字段值, 支持多级字段名<br>
     * 如 target = { domain:{ text:"baidu", url:"http://baidu.com" } }<br>
     * -- findDepthValues(target, "domain.text"); 返回 [{ key:"domain.text", value:"baidu" }]<br>
     * 如 target = { domain:{ text:"baidu", url:"http://baidu.com" } }<br>
     * -- findDepthValues(target, "domain.name || domain.text"); 返回 [{ key:"domain.text", value:"baidu" }]<br>
     * 如 list = [{ domain:{ text:"baidu", url:"http://baidu.com" } },<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"bing", url:"http://cn.bing.com" } }]<br>
     * -- findDepthValues(list, "domain.text");<br>
     * -- 返回 [{ key:"[0].domain.text", value:"baidu" },{ key:"[1].domain.text", value:"bing" }]<br>
     * 如 data = { data: [<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"baidu", url:"http://baidu.com" } },<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{ text:"bing", url:"http://cn.bing.com" } }<br>
     * ] }<br>
     * -- findDepthValues(list, "data.domain.text");<br>
     * -- 返回 [{ key:"data[0].domain.text", value:"baidu" },{ key:"data[1].domain.text", value:"bing" }]<br>
     * 如 data = { data: [<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:{} },<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;{ domain:null }<br>
     * ] }<br>
     * -- findDepthValues(list, "data.domain.text");<br>
     * -- 返回 [{ key:"data[0].domain.text", value:null }] // 上级为空的, 不返回 (第2个domain为空)<br>
     * 如 data = { data: [] }<br>
     * -- findDepthValues(list, "data.domain.text"); 返回 []<br>
     *
     * @param target 目标对象, 支持数组/List/Map/Bean
     * @param fieldNames 字段名, 支持带点的多级字段名/数组下标/负数下标
     * @return EntryItem字段对象 (支持修改字段值)
     */
    public static List<EntryItem> findDepthValues(Object target, String fieldNames) {
        VerifyTools.requireNotBlank(fieldNames, "field");
        if (target == null) {
            return new ArrayList<>();
        }
        String[] orFields = StringTools.split(fieldNames, "||");
        for (int i = 0, z = orFields.length - 1; i <= z; i++) {
            String fields = orFields[i];
            List<EntryItem> result = doFindDepthValues(target, fields);
            if (i == z) {
                // 最后一个OR字段, 直接返回
                return result;
            } else {
                // 不是最后一个OR字段, 判断是否存在非空的值
                boolean existValue = false;
                for (EntryItem item : result) {
                    if (VerifyTools.isNotBlank(item.getValue())) {
                        existValue = true;
                    }
                }
                if (existValue) {
                    return result;
                }
            }
        }
        return new ArrayList<>();
    }

    private static List<EntryItem> doFindDepthValues(Object target, String fields) {
        VerifyTools.requireNotBlank(fields, "fields");
        // 将表达式以.或[]拆分为数组
        List<String> fieldNames = StringParser.splitsFields(fields);
        // 如果target是对象, 将target装入list, 此时entry中的容器对象为null
        // 如果target是数组或列表, 转换为list返回, 此时entry中的容器对象为target
        List<EntryItem> items = parseRootValues(target, needExpandList(fieldNames, 0));
        // 逐层取值
        for (int i = 0, z = fieldNames.size() - 1; i <= z; i++) {
            String field = fieldNames.get(i);
            // 是否需要展开 (有下一层且下一层是数字时,不需要展开)
            boolean expand = needExpandList(fieldNames, i + 1);
            List<EntryItem> temp = new ArrayList<>();
            for (EntryItem item : items) {
                // 本级字段路径
                String currPath = item.getKey();
                // 本级字段值
                Object currValue = item.getValue();
                // 下级字段值
                Object nextValue;
                // 下级字段名
                boolean currList;
                if (currValue == null) {
                    nextValue = null;
                    currList = false;
                } else if (currValue instanceof Map) {
                    nextValue = getMapFieldValue((Map<?, ?>) currValue, field);
                    currList = false;
                } else if (currValue instanceof List) {
                    nextValue = getListFieldValue((List<?>) currValue, field);
                    currList = true;
                } else if (currValue.getClass().isArray()) {
                    nextValue = getArrayFieldValue(currValue, field);
                    currList = true;
                } else if (currValue instanceof Iterable) {
                    nextValue = getIterableFieldValue((Iterable<?>) currValue, field);
                    currList = true;
                } else if (currValue instanceof Iterator) {
                    nextValue = getIteratorFieldValue((Iterator<?>) currValue, field);
                    currList = true;
                } else if (currValue instanceof Enumeration) {
                    nextValue = getEnumerationFieldValue((Enumeration<?>) currValue, field);
                    currList = true;
                } else {
                    nextValue = getFieldValue(currValue, field, false);
                    currList = false;
                }
                // 最末级即使值为空也要加入结果集, 不是最末级则只要值为空就不再继续
                boolean isLastField = i >= z;
                if (isLastField || nextValue != null) {
                    temp.addAll(parseListValues(currValue, currPath, currList, field, nextValue, expand));
                }
            }
            items = temp;
        }
        return items;
    }

    // 根据字段名判断是否需要展开
    // 没有下一层,说明已经是最末级字段了,不需要展开
    // 有下一层且下一层是数字时,说明是取数组的其中一项,不需要展开
    private static boolean needExpandList(List<String> fields, int index) {
        if (index >= fields.size()) {
            return false;
        } else {
            String field = fields.get(index);
            return !StringTools.isNumber(field) || field.indexOf('.') >= 0;
        }
    }

    private static List<EntryItem> parseRootValues(Object fieldValue, boolean expand) {
        return parseListValues(null, null, false, null, fieldValue, expand);
    }

    // 为了简化处理, 单个对象也转换为list
    // 如果parent是对象, 返回的list只有一个元素: EntryItem的容器是parent, 值是fieldValue
    // 如果parent是列表, 返回的list是列表的每个元素: EntryItem的容器是fieldValue, 值是fieldValue[i]
    private static List<EntryItem> parseListValues(Object parent, String parentPath, boolean parentList,
            String fieldName, Object fieldValue, boolean expand) {
        List<EntryItem> results = new ArrayList<>();
        if (!expand) {
            results.add(newObjectEntryItem(parent, parentPath, parentList, fieldName, fieldValue));
        } else {
            if (fieldValue == null) {
                results.add(newObjectEntryItem(parent, parentPath, parentList, fieldName, null));
            } else if (fieldValue instanceof Map) {
                results.add(newObjectEntryItem(parent, parentPath, parentList, fieldName, fieldValue));
            } else {
                String realFieldName = parentList ? "[" + fieldName + "]" : fieldName;
                if (fieldValue instanceof List) {
                    List<?> values = (List<?>) fieldValue;
                    for (int i = 0; i < values.size(); i++) {
                        String name = "[" + i + "]";
                        String path = concatFieldPaths(parentPath, realFieldName, name);
                        results.add(new ListEntryItem(values, path, name, i, values.get(i)));
                    }
                } else if (fieldValue.getClass().isArray()) {
                    Object[] values = (Object[]) fieldValue;
                    for (int i = 0; i < values.length; i++) {
                        String name = "[" + i + "]";
                        String path = concatFieldPaths(parentPath, realFieldName, name);
                        results.add(new ObjectsEntryItem(values, path, name, i, values[i]));
                    }
                } else if (fieldValue instanceof Iterable) {
                    Iterable<?> iterable = (Iterable<?>) fieldValue;
                    int i = 0;
                    for (Object item : iterable) {
                        String name = "[" + (i++) + "]";
                        String path = concatFieldPaths(parentPath, realFieldName, name);
                        results.add(new ReadonlyEntryItem(iterable, path, name, item));
                    }
                } else if (fieldValue instanceof Iterator) {
                    Iterator<?> iterator = (Iterator<?>) fieldValue;
                    int i = 0;
                    while (iterator.hasNext()) {
                        String name = "[" + (i++) + "]";
                        String path = concatFieldPaths(parentPath, realFieldName, name);
                        Object next = iterator.next();
                        results.add(new ReadonlyEntryItem(iterator, path, name, next));
                    }
                } else if (fieldValue instanceof Enumeration) {
                    Enumeration<?> enumeration = (Enumeration<?>) fieldValue;
                    int i = 0;
                    while (enumeration.hasMoreElements()) {
                        String name = "[" + (i++) + "]";
                        String path = concatFieldPaths(parentPath, realFieldName, name);
                        Object next = enumeration.nextElement();
                        results.add(new ReadonlyEntryItem(enumeration, path, name, next));
                    }
                } else {
                    results.add(newObjectEntryItem(parent, parentPath, parentList, fieldName, fieldValue));
                }
            }
        }
        return results;
    }

    private static EntryItem newObjectEntryItem(Object parent, String parentPath, boolean parentList,
            String fieldName, Object fieldValue) {
        if (!parentList) {
            // 上级不是list
            String path = concatFieldPaths(parentPath, fieldName);
            if (parent instanceof Map) {
                return new MapEntryItem((Map<?, ?>) parent, path, fieldName, fieldValue);
            } else {
                return new ObjectEntryItem(parent, path, fieldName, fieldValue);
            }
        } else {
            // 上级是list, fieldName就应该是序号, 可以解析为数字
            Integer index = ConvertTools.toInteger(fieldName, null);
            String name = "[" + fieldName + "]";
            String path = concatFieldPaths(parentPath, name);
            if (index != null && parent instanceof List) {
                return new ListEntryItem((List<?>) parent, path, name, index, fieldValue);
            } else if (index != null && parent.getClass().isArray()) {
                return new ObjectsEntryItem(parent, path, name, index, fieldValue);
            } else {
                return new ReadonlyEntryItem(parent, path, name, fieldValue);
            }
        }
    }

    static String concatFieldPaths(String... parts) {
        StringBuilder buffer = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.length() == 0) {
                continue;
            }
            if (buffer.length() == 0) {
                buffer.append(part);
            } else if (StringTools.startsWithChar(part, '[')) {
                buffer.append(part);
            } else {
                buffer.append('.').append(part);
            }
        }
        return buffer.length() == 0 ? null : buffer.toString();
    }

    /**
     * 深度判断对象中是否存在指定的字段, 支持多级字段名
     *
     * @param target 目标对象, 支持数组/List/Map/Bean
     * @param fieldNames 字段名, 支持带点的多级字段名和数组下标
     * @return 是否存在指定字段
     */
    public static boolean containsDepthFields(Object target, String fieldNames) {
        VerifyTools.requireNotBlank(fieldNames, "field");
        if (target == null) {
            return false;
        }
        String[] orFields = StringTools.split(fieldNames, "||");
        for (String fields : orFields) {
            if (doContainsDepthFields(target, fields)) {
                return true;
            }
        }
        return false;
    }

    private static boolean doContainsDepthFields(Object target, String fieldNames) {
        Object value = target;
        // 将表达式以.或[]拆分为数组
        String[] list = StringParser.splitFields(fieldNames);
        // 逐层取值
        for (int j = 0, z = list == null ? 0 : list.length; value != null && j < z; j++) {
            String field = list[j];
            if (VerifyTools.isNotBlank(field)) {
                if (value instanceof List) {
                    if (containsListIndex((List<?>) value, field)) {
                        value = getListFieldValue((List<?>) value, field);
                    } else {
                        return false;
                    }
                } else if (value instanceof Map) {
                    if (containsMapKey((Map<?, ?>) value, field)) {
                        value = getMapFieldValue((Map<?, ?>) value, field);
                    } else {
                        return false;
                    }
                } else if (value.getClass().isArray()) {
                    if (containsArrayInex((Object[]) value, field)) {
                        value = getArrayFieldValue(value, field);
                    } else {
                        return false;
                    }
                } else if (value instanceof Iterable) {
                    if (containsIterableIndex((Iterable<?>) value, field)) {
                        value = getIterableFieldValue((Iterable<?>) value, field);
                    } else {
                        return false;
                    }
                } else if (value instanceof Iterator) {
                    if (containsIteratorIndex((Iterator<?>) value, field)) {
                        value = getIteratorFieldValue((Iterator<?>) value, field);
                    } else {
                        return false;
                    }
                } else if (value instanceof Enumeration) {
                    if (containsEnumerationIndex((Enumeration<?>) value, field)) {
                        value = getEnumerationFieldValue((Enumeration<?>) value, field);
                    } else {
                        return false;
                    }
                } else {
                    if (containsFieldName(value, field)) {
                        value = getFieldValue(value, field, false);
                    } else {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean containsMapKey(Map<?, ?> map, String key) {
        return map.containsKey(key);
    }

    private static boolean containsArrayInex(Object[] array, String fieldName) {
        Integer number = ConvertTools.toInteger(fieldName, null);
        if (number == null) {
            return false;
        }
        int index = number;
        if (number < 0) {
            index = array.length + number;
        }
        return index >= 0 && index < array.length;
    }

    private static boolean containsListIndex(Collection<?> list, String fieldName) {
        Integer number = ConvertTools.toInteger(fieldName, null);
        if (number == null) {
            return false;
        }
        int index = number;
        if (number < 0) {
            index = list.size() + number;
        }
        return index >= 0 && index < list.size();
    }

    private static boolean containsIterableIndex(Iterable<?> iterable, String fieldName) {
        return containsIteratorIndex(iterable.iterator(), fieldName);
    }

    private static boolean containsIteratorIndex(Iterator<?> iterator, String fieldName) {
        Integer number = ConvertTools.toInteger(fieldName, null);
        if (number == null) {
            return false;
        }
        int size = 0;
        while (iterator.hasNext()) {
            size++;
            iterator.next();
        }
        int index = number;
        if (number < 0) {
            index = size + number;
        }
        return index >= 0 && index < size;
    }

    private static boolean containsEnumerationIndex(Enumeration<?> enumeration, String fieldName) {
        Integer number = ConvertTools.toInteger(fieldName, null);
        if (number == null) {
            return false;
        }
        int size = 0;
        while (enumeration.hasMoreElements()) {
            size++;
            enumeration.nextElement();
        }
        int index = number;
        if (number < 0) {
            index = size + number;
        }
        return index >= 0 && index < size;
    }

    private static boolean containsFieldName(Object target, String fieldName) {
        if (fieldName == null || fieldName.trim().length() == 0) {
            return false;
        }

        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Field field = findField(clazz, fieldName, false);
        return field != null;
    }

    /**
     * 通过反射查找字段, 优先查找当前类, 并循继承树向上查找父类
     *
     * @param clazz 目标类
     * @param fieldName 字段名
     * @return 字段对象, 如果未找到则返回null
     */
    public static Field findField(Class<?> clazz, String fieldName) {
        return findField(clazz, fieldName, false);
    }

    /**
     * 通过反射查找字段, 优先查找当前类, 并循继承树向上查找父类
     *
     * @param clazz 目标类
     * @param fieldName 字段名
     * @param throwOnNotFound 如果字段不存在是否抛出异常
     * @return 字段对象
     */
    public static Field findField(Class<?> clazz, String fieldName, boolean throwOnNotFound) {
        VerifyTools.requireNonNull(clazz, "clazz");
        VerifyTools.requireNotBlank(fieldName, "fieldName");

        Class<?> temp = clazz;
        while (temp != null && temp != Object.class) {
            Field[] fields = temp.getDeclaredFields();
            for (Field field : fields) {
                if (fieldName.equals(field.getName())) {
                    return field;
                }
            }
            temp = temp.getSuperclass();
        }

        if (throwOnNotFound) {
            String fieldPath = concatFieldPaths(clazz.getSimpleName(), fieldName);
            throw new IllegalArgumentException(fieldPath + " not found.");
        } else {
            return null;
        }
    }

    /**
     * 通过反射设置字段值
     *
     * @param target 目标对象
     * @param field 字段对象
     * @param value 字段值
     */
    public static void setFieldValue(Object target, Field field, Object value) {
        VerifyTools.requireNonNull(target, "target");
        VerifyTools.requireNonNull(field, "field");
        doSetFieldValue(target, field, value);
    }

    private static void doSetFieldValue(Object target, Field field, Object value) {
        try {
            makeAccessible(field);
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("Could not access field '" + field.getName() + "': " + e.getMessage());
        }
    }

    /**
     * 如果原字段值为空则设置新的字段值
     *
     * @param target 目标对象
     * @param field 字段对象
     * @param value 字段值
     */
    public static void setFieldValueIfAbsent(Object target, Field field, Object value) {
        VerifyTools.requireNonNull(target, "target");
        VerifyTools.requireNonNull(field, "field");

        if (VerifyTools.isBlank(value)) {
            return;
        }

        Object original = getFieldValue(target, field);
        if (VerifyTools.isBlank(original)) {
            setFieldValue(target, field, value);
        }
    }

    /**
     * 通过反射获取字段值
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param field 字段对象
     * @return 字段值
     */
    public static <T> T getFieldValue(Object target, Field field) {
        VerifyTools.requireNonNull(field, "field");
        if (target == null) {
            return null;
        }
        return doGetFieldValue(target, field);
    }

    private static <T> T doGetFieldValue(Object target, Field field) {
        try {
            makeAccessible(field);
            @SuppressWarnings("unchecked")
            T value = (T) field.get(target);
            return value;
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("Could not access field '" + field.getName() + "': " + e.getMessage());
        }
    }

    /**
     * 通过反射设置字段值
     *
     * @param target 目标对象
     * @param fieldName 字段名称, 如果字段不存在将抛出IllegalArgumentException异常
     * @param value 字段值
     */
    public static void setFieldValue(Object target, String fieldName, Object value) {
        setFieldValue(target, fieldName, value, true);
    }

    /**
     * 通过反射设置字段值
     *
     * @param target 目标对象
     * @param fieldName 字段名称
     * @param value 字段值
     * @param throwOnFieldNotFound 如果字段不存在是否抛出异常
     */
    public static void setFieldValue(Object target, String fieldName, Object value, boolean throwOnFieldNotFound) {
        VerifyTools.requireNonNull(target, "target");
        VerifyTools.requireNotBlank(fieldName, "fieldName");

        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Field field = findField(clazz, fieldName, throwOnFieldNotFound);
        if (field == null) {
            return;
        }

        doSetFieldValue(target, field, value);
    }

    /**
     * 如果原字段值为空则设置新的字段值
     *
     * @param target 目标对象
     * @param fieldName 字段名称, 如果字段不存在将抛出IllegalArgumentException异常
     * @param value 字段值
     */
    public static void setFieldValueIfAbsent(Object target, String fieldName, Object value) {
        setFieldValueIfAbsent(target, fieldName, value, true);
    }

    /**
     * 如果原字段值为空则设置新的字段值
     *
     * @param target 目标对象
     * @param fieldName 字段名称
     * @param value 字段值
     * @param throwOnFieldNotFound 如果字段不存在是否抛出异常
     */
    public static void setFieldValueIfAbsent(Object target, String fieldName, Object value,
            boolean throwOnFieldNotFound) {
        VerifyTools.requireNonNull(target, "target");
        VerifyTools.requireNotBlank(fieldName, "fieldName");

        if (VerifyTools.isBlank(value)) {
            return;
        }

        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Field field = findField(clazz, fieldName, throwOnFieldNotFound);
        if (field == null) {
            return;
        }

        Object original = getFieldValue(target, field);
        if (VerifyTools.isBlank(original)) {
            setFieldValue(target, field, value);
        }
    }

    /**
     * 通过反射获取字段值
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param fieldName 字段名称, 如果字段不存在将抛出IllegalArgumentException异常
     * @return 字段值
     */
    public static <T> T getFieldValue(Object target, String fieldName) {
        return getFieldValue(target, fieldName, true);
    }

    /**
     * 通过反射获取字段值
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param fieldName 字段名称
     * @param throwOnFieldNotFound 如果字段不存在是否抛出异常
     * @return 字段值
     */
    public static <T> T getFieldValue(Object target, String fieldName, boolean throwOnFieldNotFound) {
        VerifyTools.requireNotBlank(fieldName, "fieldName");

        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Field field = findField(clazz, fieldName, throwOnFieldNotFound);
        if (field == null) {
            return null;
        }

        return doGetFieldValue(target, field);
    }

    /**
     * 获取指定类的所有字段<br>
     * 将不会包含静态字段, 会包含父类字段, 如果父类和子类有相同名称的字段, 则只取子类的字段
     *
     * @param clazz 目标类
     * @return 字段列表
     * @since 4.1.0
     */
    public static Field[] getAllFields(Class<?> clazz) {
        return getAllFields(clazz, false, true, true);
    }

    /**
     * 获取指定类的所有字段(排序为字段声明顺序, 先父类字段后子类字段)
     *
     * @param clazz 目标类
     * @param includeStatic 是否包含静态字段
     * @param includeSuper 是否包含父类字段
     * @param distinct 是否根据字段名去重(去重时, 如果父类和子类有相同名称的字段, 则只取子类的字段)
     * @return 字段列表
     * @since 4.1.0
     */
    public static Field[] getAllFields(Class<?> clazz, boolean includeStatic, boolean includeSuper, boolean distinct) {
        VerifyTools.requireNonNull(clazz, "clazz");

        List<Field> allFields = new ArrayList<>();
        Map<String, ?> fieldNames = new HashMap<>();
        Class<?> temp = clazz;
        while (temp != null && temp != Object.class) {
            Field[] declaredFields = temp.getDeclaredFields();
            List<Field> fields = new ArrayList<>();
            for (Field field : declaredFields) {
                if (!includeStatic && Modifier.isStatic(field.getModifiers())) {
                    continue; // 不包含静态字段
                }
                if (distinct) { // 去重
                    if (fieldNames.containsKey(field.getName())) {
                        continue;
                    }
                    fieldNames.put(field.getName(), null);
                }
                fields.add(field);
            }
            if (!fields.isEmpty()) {
                // 父类字段放在前面
                allFields.addAll(0, fields);
            }
            if (!includeSuper) {
                break; // 不包含父类字段
            }
            temp = temp.getSuperclass();
        }
        return ConvertTools.toArray(allFields, Field.class);
    }

    /**
     * 获取所有setter方法
     *
     * @param clazz 目标类
     * @return 方法列表
     * @since 5.0.0
     */
    public static Method[] getAllSetter(Class<?> clazz) {
        VerifyTools.requireNonNull(clazz, "clazz");

        List<Method> allSetters = new ArrayList<>();
        Class<?> temp = clazz;
        while (temp != null && temp != Object.class) {
            Method[] declaredMethods = temp.getDeclaredMethods();
            List<Method> methods = new ArrayList<>();
            for (Method method : declaredMethods) {
                if (Modifier.isStatic(method.getModifiers())) {
                    continue; // 去掉静态方法
                }
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue; // 去掉非公开的方法
                }
                if (method.getParameterTypes().length != 1) {
                    continue; // Setter方法只能有一个参数
                }
                // 判断方法名是否符合setter特征
                String name = method.getName();
                if (name.startsWith("set") && name.length() > 3) {
                    char c = name.charAt(3);
                    if (Character.isUpperCase(c) || c == '_' || c == '$') {
                        methods.add(method);
                    }
                }
            }
            if (!methods.isEmpty()) {
                // 父类字段放在前面
                allSetters.addAll(0, methods);
            }
            temp = temp.getSuperclass();
        }
        return ConvertTools.toArray(allSetters, Method.class);
    }

    /**
     * 获取所有getter方法
     *
     * @param clazz 目标类
     * @return 方法列表
     * @since 5.0.0
     */
    public static Method[] getAllGetter(Class<?> clazz) {
        VerifyTools.requireNonNull(clazz, "clazz");

        List<Method> allSetters = new ArrayList<>();
        Class<?> temp = clazz;
        while (temp != null && temp != Object.class) {
            Method[] declaredMethods = temp.getDeclaredMethods();
            List<Method> methods = new ArrayList<>();
            for (Method method : declaredMethods) {
                if (Modifier.isStatic(method.getModifiers())) {
                    continue; // 去掉静态方法
                }
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue; // 去掉非公开的方法
                }
                if (method.getParameterTypes().length > 0) {
                    continue; // Getter方法不能有参数
                }
                Class<?> returnType = method.getReturnType();
                if (returnType == void.class) {
                    continue; // Getter方法必须有返回值
                }
                // 判断方法名是否符合getter特征
                String name = method.getName();
                if (name.startsWith("is") && name.length() > 2) {
                    char c = name.charAt(2);
                    if (Character.isUpperCase(c) || c == '_' || c == '$') {
                        if (returnType == boolean.class || returnType == Boolean.class) {
                            methods.add(method);
                        }
                    }
                } else if (name.startsWith("get") && name.length() > 3) {
                    char c = name.charAt(3);
                    if (Character.isUpperCase(c) || c == '_' || c == '$') {
                        methods.add(method);
                    }
                }
            }
            if (!methods.isEmpty()) {
                // 父类字段放在前面
                allSetters.addAll(0, methods);
            }
            temp = temp.getSuperclass();
        }
        return ConvertTools.toArray(allSetters, Method.class);
    }

    /**
     * Copy from spring ReflectionUtils<br>
     * Make the given field accessible, explicitly setting it accessible if necessary.<br>
     * The {@code setAccessible(true)} method is only called when actually necessary, <br>
     * to avoid unnecessary conflicts with a JVM SecurityManager (if active).
     *
     * @param field the field to make accessible
     * @see java.lang.reflect.Field#setAccessible
     * @since 5.1.0
     */
    public static void makeAccessible(Field field) {
        if (!field.isAccessible() && (!Modifier.isPublic(field.getModifiers())
                || !Modifier.isPublic(field.getDeclaringClass().getModifiers())
                || Modifier.isFinal(field.getModifiers()))) {
            field.setAccessible(true);
        }
    }

    /**
     * Copy from spring ReflectionUtils<br>
     * Make the given method accessible, explicitly setting it accessible if necessary.<br>
     * The {@code setAccessible(true)} method is only called when actually necessary, <br>
     * to avoid unnecessary conflicts with a JVM SecurityManager (if active).
     *
     * @param method the method to make accessible
     * @see java.lang.reflect.Method#setAccessible
     * @since 5.1.0
     */
    public static void makeAccessible(Method method) {
        if (!method.isAccessible() && (!Modifier.isPublic(method.getModifiers())
                || !Modifier.isPublic(method.getDeclaringClass().getModifiers()))) {
            method.setAccessible(true);
        }
    }

    /**
     * Copy from spring ReflectionUtils<br>
     * Make the given constructor accessible, explicitly setting it accessible if necessary.<br>
     * The {@code setAccessible(true)} method is only called when actually necessary, <br>
     * to avoid unnecessary conflicts with a JVM SecurityManager (if active).
     *
     * @param ctor the constructor to make accessible
     * @see java.lang.reflect.Constructor#setAccessible
     * @since 5.1.0
     */
    public static void makeAccessible(Constructor<?> ctor) {
        if (!ctor.isAccessible() && (!Modifier.isPublic(ctor.getModifiers())
                || !Modifier.isPublic(ctor.getDeclaringClass().getModifiers()))) {
            ctor.setAccessible(true);
        }
    }

    /**
     * 获取构造函数签名的简要描述
     *
     * @param constructor 构造函数
     * @return 方法签名描述
     */
    public static String getConstructorLogSignature(Constructor<?> constructor) {
        VerifyTools.requireNonNull(constructor, "constructor");
        Class<?> clazz = constructor.getDeclaringClass();
        return getMethodLogSignature(clazz, clazz.getSimpleName(), constructor.getParameterTypes());
    }

    /**
     * 获取方法签名的简要描述
     *
     * @param method 方法
     * @return 方法签名描述
     */
    public static String getMethodLogSignature(Method method) {
        Class<?> clazz = method.getDeclaringClass();
        String methodName = method.getName();
        Type[] parameterTypes = method.getGenericParameterTypes();
        return getMethodLogSignature(clazz, methodName, parameterTypes);
    }

    /**
     * 获取方法签名的简要描述
     *
     * @param clazz 类名
     * @param methodName 方法名
     * @param types 方法参数
     * @return 方法签名描述
     */
    public static String getMethodLogSignature(Class<?> clazz, String methodName, Type... types) {
        VerifyTools.requireNonNull(clazz, "clazz");
        VerifyTools.requireNotBlank(methodName, "methodName");

        StringBuilder buffer = new StringBuilder();
        String className = clazz.getSimpleName();
        if (className.equals(methodName)) {
            // 构造函数
            buffer.append(className).append('.').append("<init>");
        } else {
            buffer.append(className).append('.').append(methodName);
        }
        buffer.append('(');
        int size = types == null ? 0 : types.length;
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                buffer.append(',');
            }
            buffer.append(getTypeSimpleName(types[i]));
        }
        buffer.append(')');
        return buffer.toString();
    }

    /** 获取Type的简称 **/
    private static String getTypeSimpleName(Type type) {
        StringBuilder buffer = new StringBuilder();
        if (type == null) {
            buffer.append("null");
        } else if (type instanceof Class) {
            buffer.append(((Class<?>)type).getSimpleName());
        } else if (type instanceof ParameterizedType) {
            buffer.append(getTypeSimpleName((ParameterizedType) type));
        } else {
            buffer.append(type.getTypeName());
        }
        return buffer.toString();
    }

    /** 获取ParameterizedType的简称 **/
    private static String getTypeSimpleName(ParameterizedType type) {
        StringBuilder buffer = new StringBuilder();
        buffer.append(getTypeSimpleName(type.getRawType()));
        Type[] arguments = type.getActualTypeArguments();
        if (arguments != null && arguments.length > 0) {
            buffer.append("<");
            for (int i = 0; i < arguments.length; i++) {
                if (i > 0) {
                    buffer.append(',');
                }
                buffer.append(getTypeSimpleName(arguments[i]));
            }
            buffer.append(">");
        }
        return buffer.toString();
    }

    /**
     * 查找类的所有方法
     *
     * @param clazz 类
     * @return 方法列表
     */
    public static List<Method> findAllMethods(Class<?> clazz) {
        return doFindMethods(clazz, null);
    }

    /**
     * 按方法名查找方法对象
     *
     * @param clazz 类
     * @param methodName 方法名
     * @return 方法列表
     */
    public static List<Method> findMethods(Class<?> clazz, String methodName) {
        return doFindMethods(clazz, methodName);
    }

    private static List<Method> doFindMethods(Class<?> clazz, String methodName) {
        List<Method> result = new ArrayList<>();
        Class<?> temp = clazz;
        while (temp != null && temp != Object.class) {
            Method[] declaredMethods = temp.getDeclaredMethods();
            List<Method> methods = new ArrayList<>();
            for (Method method : declaredMethods) {
                if (Modifier.isStatic(method.getModifiers())) {
                    continue; // 去掉静态方法
                }
                if (Modifier.isAbstract(method.getModifiers())) {
                    continue; // 去掉抽象方法
                }
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue; // 去掉非公开的方法
                }
                if (methodName == null || methodName.equals(method.getName())) {
                    methods.add(method);
                }
            }
            if (!methods.isEmpty()) {
                // 父类字段放在前面
                result.addAll(0, methods);
            }
            temp = temp.getSuperclass();
        }
        return result;
    }

    /**
     * 查找无参数的方法
     *
     * @param clazz 类
     * @param methodName 方法名
     * @return 方法对象, 如果未找到则返回null
     */
    public static Method findMethod(Class<?> clazz, String methodName) {
        return findMethod(clazz, methodName, false, new Class<?>[0]);
    }

    /**
     * 查找无参数的方法
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param throwOnNotFound 如果方法不存在是否抛出异常
     * @return 方法对象
     */
    public static Method findMethod(Class<?> clazz, String methodName, boolean throwOnNotFound) {
        return findMethod(clazz, methodName, throwOnNotFound, new Class<?>[0]);
    }

    /**
     * 优先选择参数类型完全相同的, 其次选择通过装箱/拆箱能匹配的或父子关系能匹配的<br>
     * 总之:<br>
     * 如果有一个方法xxxMethod(List&lt;?&gt; list, Integer i)<br>
     * 通过eachFindMethod(clazz, "xxxMethod", List.class, Integer.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", List.class, int.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", ArrayList.class, Integer.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", ArrayList.class, int.class);也能找到<br>
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param types 参数列表
     * @return 方法对象, 如果未找到则返回null
     */
    public static Method findMethod(Class<?> clazz, String methodName, Class<?>... types) {
        return findMethod(clazz, methodName, false, types);
    }

    /**
     * 优先选择参数类型完全相同的, 其次选择通过装箱/拆箱能匹配的或父子关系能匹配的<br>
     * 总之:<br>
     * 如果有一个方法xxxMethod(List&lt;?&gt; list, Integer i)<br>
     * 通过eachFindMethod(clazz, "xxxMethod", List.class, Integer.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", List.class, int.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", ArrayList.class, Integer.class);能找到<br>
     * 通过eachFindMethod(clazz, "xxxMethod", ArrayList.class, int.class);也能找到<br>
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param throwOnNotFound 如果方法不存在是否抛出异常
     * @param types 参数列表, 如果其中某个参数为null, 则不检查类型
     * @return 方法对象
     */
    public static Method findMethod(Class<?> clazz, String methodName, boolean throwOnNotFound, Class<?>... types) {
        VerifyTools.requireNonNull(clazz, "clazz");
        VerifyTools.requireNotBlank(methodName, "methodName");

        try {
            return clazz.getMethod(methodName, types);
        } catch (NoSuchMethodException e) {
            if (types != null && types.length > 0) {
                return eachFindMethod(clazz, methodName, throwOnNotFound, types);
            } else {
                if (throwOnNotFound) {
                    String signature = getMethodLogSignature(clazz, methodName, types);
                    throw new IllegalArgumentException(signature + " not found.");
                } else {
                    return null;
                }
            }
        }
    }

    private static Method eachFindMethod(Class<?> clazz, String name, boolean throwOnNotFound, Class<?>... types) {

        // 直接采用clazz.getMethod(name, types)的方式
        // 会出现根据int找不到clazz.method(Integer), 根据Integer找不到clazz.method(Object)的情况

        List<Method> accepted = new ArrayList<>(); // 可接受的(通过装箱/拆箱能匹配的或父子关系能匹配的)

        int length = types.length;
        Method[] methods = clazz.getMethods();

        for (Method m : methods) {
            if (!name.equals(m.getName())) {
                continue; // 方法名不符
            }
            Class<?>[] actuals = m.getParameterTypes();
            if (actuals.length != types.length) {
                continue; // 参数个数不符
            }
            boolean equals = true;
            boolean accept = true;
            for (int i = 0; i < length; i++) {
                Class<?> a = actuals[i];
                Class<?> t = types[i];
                if (t == null) {
                    equals = false;
                    continue;
                }
                if (a != t) {
                    equals = false;
                }
                if (a != t && !a.isAssignableFrom(t) && !isCompatible(a, t)) {
                    accept = false;
                }
            }
            if (equals) {
                return m; // 参数类型完全相同, 直接返回
            }
            if (accept) {
                accepted.add(m);
            }
        }

        if (accepted.isEmpty()) {
            if (throwOnNotFound) {
                String signature = getMethodLogSignature(clazz, name, types);
                throw new IllegalArgumentException(signature + " not found.");
            } else {
                return null;
            }
        } else { // 没有参数类型完全相同, 但有通过装箱/拆箱能匹配的或父子关系能匹配的
            if (accepted.size() == 1) { // 如果只有一个这种方法, 就选择这个啦
                return accepted.get(0);
            } else { // 如果不只一个, 那没办法, 报个错吧
                String signature = getMethodLogSignature(clazz, name, types);
                throw new IllegalArgumentException(signature + " is ambiguous.");
            }
        }
    }

    /**
     * 执行无参数的方法
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param method 方法对象
     * @return 方法返回结果
     */
    public static <T> T invokeMethod(Object target, Method method) {
        VerifyTools.requireNonNull(method, "method");
        if (!Modifier.isStatic(method.getModifiers())) {
            VerifyTools.requireNonNull(target, "target");
        }

        return invokeMethod(target, method, new Object[0]);
    }

    /**
     * 执行对象方法
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param method 方法对象
     * @return 方法返回结果
     */
    @SuppressWarnings("unchecked")
    public static <T> T invokeMethod(Object target, Method method, Object... args) {
        VerifyTools.requireNonNull(method, "method");
        if (!Modifier.isStatic(method.getModifiers())) {
            VerifyTools.requireNonNull(target, "target");
        }

        try {
            return (T) method.invoke(target, args);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw renewMethodRuntimeException(e);
        }
    }

    /**
     * 执行无参数的方法
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param methodName 方法名, 如果方法不存在将抛出IllegalArgumentException异常
     * @return 方法返回结果
     */
    public static <T> T invokeMethod(Object target, String methodName) {
        return invokeMethod(target, methodName, true);
    }

    /**
     * 执行无参数的方法
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param methodName 方法名
     * @param throwOnMethodNotFound 如果方法不存在是否抛出异常
     * @return 方法返回结果
     */
    public static <T> T invokeMethod(Object target, String methodName, boolean throwOnMethodNotFound) {
        VerifyTools.requireNotBlank(methodName, "methodName");

        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Class<?>[] types = new Class<?>[0];
        Method method = findMethod(clazz, methodName, throwOnMethodNotFound, types);
        if (method == null) {
            return null;
        }
        return invokeMethod(target, method, new Object[0]);
    }

    /**
     * 执行对象方法<br>
     * 如果根据方法名和参数类型找到多个方法将抛出IllegalArgumentException异常<br>
     * 在args中如果包含null对象将不会判断参数类型, 如果有多个同名且参数个数相同的方法将有可能因无法确定目标方法而报错
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param methodName 方法名, 如果方法不存在将抛出IllegalArgumentException异常
     * @param args 参数
     * @return 方法返回结果
     */
    public static <T> T invokeMethod(Object target, String methodName, Object... args) {
        return invokeMethod(target, methodName, true, args);
    }

    /**
     * 执行对象方法<br>
     * 如果根据方法名和参数类型找到多个方法将抛出IllegalArgumentException异常<br>
     * 在args中如果包含null对象将不会判断参数类型, 如果有多个同名且参数个数相同的方法将有可能因无法确定目标方法而报错
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param target 目标对象
     * @param methodName 方法名, 如果方法不存在将抛出IllegalArgumentException异常
     * @param throwOnMethodNotFound 如果方法不存在是否抛出异常
     * @param args 参数
     * @return 方法返回结果
     */
    @SuppressWarnings("unchecked")
    public static <T> T invokeMethod(Object target, String methodName, boolean throwOnMethodNotFound, Object... args) {
        VerifyTools.requireNotBlank(methodName, "methodName");

        int size = args == null ? 0 : args.length;
        Class<?>[] types = new Class<?>[size];
        for (int i = 0; i < size; i++) {
            types[i] = args[i] == null ? null : args[i].getClass();
        }
        Class<?> clazz;
        if (target instanceof Class) {
            clazz = (Class<?>) target;
        } else {
            clazz = target.getClass();
        }
        Method method = findMethod(clazz, methodName, throwOnMethodNotFound, types);
        if (method == null) {
            return null;
        }

        try {
            return (T) method.invoke(target, args);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw renewMethodRuntimeException(e);
        }
    }

    /**
     * 查找无参数的构造函数
     *
     * @param clazz 类
     * @return 构造函数对象, 如果未找到则返回null
     */
    public static <T> Constructor<T> findConstructor(Class<T> clazz) {
        return findConstructor(clazz, false, new Class<?>[0]);
    }

    /**
     * 查找无参数的构造函数
     *
     * @param clazz 类
     * @param throwOnNotFound 如果构造函数不存在是否抛出异常
     * @return 构造函数对象
     */
    public static <T> Constructor<T> findConstructor(Class<T> clazz, boolean throwOnNotFound) {
        return findConstructor(clazz, throwOnNotFound, new Class<?>[0]);
    }

    /**
     * 优先选择参数类型完全相同的, 其次选择通过装箱/拆箱能匹配的或父子关系能匹配的<br>
     * 总之:<br>
     * 如果有一个构造函数Constructor(List&lt;?&gt; list, Integer i)<br>
     * 通过eachFindConstructor(clazz, List.class, Integer.class);能找到<br>
     * 通过eachFindConstructor(clazz, List.class, int.class);能找到<br>
     * 通过eachFindConstructor(clazz, ArrayList.class, Integer.class);能找到<br>
     * 通过eachFindConstructor(clazz, ArrayList.class, int.class);也能找到<br>
     *
     * @param clazz 类
     * @param types 参数列表
     * @return 构造函数对象, 如果未找到则返回null
     */
    public static <T> Constructor<T> findConstructor(Class<T> clazz, Class<?>... types) {
        return findConstructor(clazz, false, types);
    }

    /**
     * 优先选择参数类型完全相同的, 其次选择通过装箱/拆箱能匹配的或父子关系能匹配的<br>
     * 总之:<br>
     * 如果有一个构造函数Constructor(List&lt;?&gt; list, Integer i)<br>
     * 通过eachFindConstructor(clazz, List.class, Integer.class);能找到<br>
     * 通过eachFindConstructor(clazz, List.class, int.class);能找到<br>
     * 通过eachFindConstructor(clazz, ArrayList.class, Integer.class);能找到<br>
     * 通过eachFindConstructor(clazz, ArrayList.class, int.class);也能找到<br>
     *
     * @param clazz 类
     * @param throwOnNotFound 如果构造函数不存在是否抛出异常
     * @param types 参数列表, 如果其中某个参数为null, 则不检查类型
     * @return 构造函数对象
     */
    public static <T> Constructor<T> findConstructor(Class<T> clazz, boolean throwOnNotFound, Class<?>... types) {
        VerifyTools.requireNonNull(clazz, "clazz");

        try {
            return clazz.getConstructor(types);
        } catch (NoSuchMethodException e) {
            if (types != null && types.length > 0) {
                return eachFindConstructor(clazz, throwOnNotFound, types);
            } else {
                if (throwOnNotFound) {
                    String signature = getMethodLogSignature(clazz, clazz.getSimpleName(), types);
                    throw new IllegalArgumentException(signature + " not found.");
                } else {
                    return null;
                }
            }
        }
    }

    @SuppressWarnings({"unchecked"})
    private static <T> Constructor<T> eachFindConstructor(Class<T> clazz, boolean throwOnNotFound, Class<?>... types) {
        // 直接采用clazz.getConstructor(types)的方式
        // 会出现根据int找不到clazzName(Integer), 根据Integer找不到clazzName(Object)的情况

        List<Constructor<?>> accepted = new ArrayList<>(); // 可接受的(通过装箱/拆箱能匹配的或父子关系能匹配的)

        int length = types.length;
        Constructor<?>[] methods = clazz.getConstructors();

        for (Constructor<?> m : methods) {
            Class<?>[] actuals = m.getParameterTypes();
            if (actuals.length != types.length) {
                continue; // 参数个数不符
            }
            boolean equals = true;
            boolean accept = true;
            for (int i = 0; i < length; i++) {
                Class<?> a = actuals[i];
                Class<?> t = types[i];
                if (t == null) {
                    equals = false;
                    continue;
                }
                if (a != t) {
                    equals = false;
                }
                if (a != t && !a.isAssignableFrom(t) && !isCompatible(a, t)) {
                    accept = false;
                }
            }
            if (equals) {
                return (Constructor<T>) m; // 参数类型完全相同, 直接返回
            }
            if (accept) {
                accepted.add(m);
            }
        }

        if (accepted.isEmpty()) {
            if (throwOnNotFound) {
                String signature = getMethodLogSignature(clazz, clazz.getSimpleName(), types);
                throw new IllegalArgumentException(signature + " not found.");
            } else {
                return null;
            }
        } else { // 没有参数类型完全相同, 但有通过装箱/拆箱能匹配的或父子关系能匹配的
            if (accepted.size() == 1) { // 如果只有一个这种构造函数, 就选择这个啦
                return (Constructor<T>) accepted.get(0);
            } else { // 如果不只一个, 那没办法, 报个错吧
                String signature = getMethodLogSignature(clazz, clazz.getSimpleName(), types);
                throw new IllegalArgumentException(signature + " is ambiguous.");
            }
        }
    }

    /**
     * 执行无参数的构造函数
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param constructor 构造函数
     * @return 对象实例
     */
    public static <T> T newInstance(Constructor<T> constructor) {
        VerifyTools.requireNonNull(constructor, "constructor");
        return newInstance(constructor, new Object[0]);
    }

    /**
     * 创建新对象实例
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param constructor 构造函数
     * @return 对象实例
     */
    public static <T> T newInstance(Constructor<T> constructor, Object... args) {
        VerifyTools.requireNonNull(constructor, "constructor");

        try {
            return constructor.newInstance(args);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw renewMethodRuntimeException(e);
        }
    }

    /**
     * 执行无参数的构造函数
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param clazz Class
     * @return 对象实例
     */
    public static <T> T newInstance(Class<T> clazz) {
        return newInstance(clazz, true);
    }

    /**
     * 执行无参数的构造函数
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param clazz Class
     * @param throwOnMethodNotFound 如果默认构造函数不存在是否抛出异常
     * @return 对象实例
     */
    public static <T> T newInstance(Class<T> clazz, boolean throwOnMethodNotFound) {
        VerifyTools.requireNotBlank(clazz, "clazz");

        Class<?>[] types = new Class<?>[0];
        Constructor<T> constructor = findConstructor(clazz, throwOnMethodNotFound, types);
        if (constructor == null) {
            return null;
        }
        return newInstance(constructor, new Object[0]);
    }

    /**
     * 创建新对象实例<br>
     * 如果根据构造函数名和参数类型找到多个构造函数将抛出IllegalArgumentException异常<br>
     * 在args中如果包含null对象将不会判断参数类型, 如果有多个同名且参数个数相同的构造函数将有可能因无法确定目标构造函数而报错
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param clazz Class
     * @param args 参数
     * @return 对象实例
     */
    public static <T> T newInstance(Class<T> clazz, Object... args) {
        return newInstance(clazz, true, args);
    }

    /**
     * 创建新对象实例<br>
     * 如果根据构造函数名和参数类型找到多个构造函数将抛出IllegalArgumentException异常<br>
     * 在args中如果包含null对象将不会判断参数类型, 如果有多个同名且参数个数相同的构造函数将有可能因无法确定目标构造函数而报错
     *
     * @param <T> 返回结果类型, 如果类型不符将抛出ClassCastException异常
     * @param clazz Class
     * @param throwOnMethodNotFound 如果构造函数不存在是否抛出异常
     * @param args 参数
     * @return 对象实例
     */
    public static <T> T newInstance(Class<T> clazz, boolean throwOnMethodNotFound, Object... args) {
        VerifyTools.requireNotBlank(clazz, "clazz");

        int size = args == null ? 0 : args.length;
        Class<?>[] types = new Class<?>[size];
        for (int i = 0; i < size; i++) {
            types[i] = args[i] == null ? null : args[i].getClass();
        }
        Constructor<T> constructor = findConstructor(clazz, throwOnMethodNotFound, types);
        if (constructor == null) {
            return null;
        }

        try {
            return constructor.newInstance(args);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw renewMethodRuntimeException(e);
        }
    }

    /** 判断参数是否能够匹配 **/
    private static boolean isCompatible(Class<?> a, Class<?> b) {
        if (a == b) {
            return true;
        } else if (a == boolean.class && b == Boolean.class || b == boolean.class && a == Boolean.class) {
            return true;
        } else if (a == char.class && b == Character.class || b == char.class && a == Character.class) {
            return true;
        } else if (a == byte.class && b == Byte.class || b == byte.class && a == Byte.class) {
            return true;
        } else if (a == short.class && b == Short.class || b == short.class && a == Short.class) {
            return true;
        } else if (a == int.class && b == Integer.class || b == int.class && a == Integer.class) {
            return true;
        } else if (a == long.class && b == Long.class || b == long.class && a == Long.class) {
            return true;
        } else if (a == float.class && b == Float.class || b == float.class && a == Float.class) {
            return true;
        } else if (a == double.class && b == Double.class || b == double.class && a == Double.class) {
            return true;
        }
        return false;
    }

    private static RuntimeException renewMethodRuntimeException(Exception e) {
        if (e instanceof NoSuchMethodException) {
            return new IllegalArgumentException("Method not found: " + e.getMessage());
        }
        if (e instanceof IllegalAccessException) {
            return new IllegalArgumentException("Could not access method: " + e.getMessage());
        }
        Throwable throwable = e;
        if (e instanceof InvocationTargetException) {
            throwable = ((InvocationTargetException) e).getTargetException();
        }
        if (throwable instanceof RuntimeException) {
            return (RuntimeException) throwable;
        }
        if (throwable instanceof Error) {
            throw (Error) throwable;
        }
        return new UndeclaredThrowableException(throwable);
    }

    /**
     * 判断是不是原始类型及其包装类型
     *
     * @param clazz 目标类型
     * @return 判断结果
     * @since 4.1.0
     */
    public static boolean isPrimitive(Class<?> clazz) {
        return isPrimitive(clazz, true);
    }

    /**
     * 判断是不是原始类型及其包装类型<br>
     * 如果strict=false, 则字符串/枚举/日期及一切Number的子类都算原始类型
     *
     * @param clazz 目标类型
     * @param strict 是否严格模式
     * @return 判断结果
     * @since 4.1.0
     */
    public static boolean isPrimitive(Class<?> clazz, boolean strict) {
        // @formatter:off
        return clazz.isPrimitive()
            || clazz == Boolean.class
            || clazz == Integer.class
            || clazz == Long.class
            || clazz == Double.class
            || clazz == Float.class
            || clazz == Character.class
            || clazz == Byte.class
            || ( !strict && (
                clazz == String.class
                || clazz.isEnum()
                || Number.class.isAssignableFrom(clazz)
                || Date.class.isAssignableFrom(clazz)
            ) );
        // @formatter:on
    }
}
