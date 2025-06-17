package com.gitee.qdbp.able.model.reusable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 表达式Map, 获取数字时会转换为BigDecimal, 解决浮点数计算的精度问题
 *
 * @author zhaohuihua
 * @version 20220317
 */
public class ExpressionMap extends HashMap<String, Object> {
    private static final long serialVersionUID = -6647493913834307155L;
    private static final Integer DECIMAL_CALC_SCALE = 18;

    private Integer decimalCalcScale = DECIMAL_CALC_SCALE;

    /** 防止递归死循环的映射缓存 **/
    private final Map<Object, ExpressionMap> cache = new IdentityHashMap<>();

    /** 构造函数 **/
    public ExpressionMap() {
    }

    /** 构造函数 **/
    public ExpressionMap(Map<String, Object> map) {
        this.putAll(map);
    }

    /** 构造函数 **/
    public ExpressionMap(String key, Object value) {
        this.put(key, value);
    }

    /** 获取值, 如果值是数字, 将会转换为BigDecimal **/
    @Override
    public Object get(Object key) {
        Object value = super.get(key);
        return ExpressionExecutor.tryConvertToDecimal(value, decimalCalcScale);
    }

    /** 获取原值 **/
    public Object getOriginal(Object key) {
        return super.get(key);
    }

    @Override
    public Object put(String key, Object value) {
        return super.put(key, convertFieldToExpressionMap(value, decimalCalcScale));
    }

    @Override
    public void putAll(Map<? extends String, ?> map) {
        for (Map.Entry<? extends String, ?> entry : map.entrySet()) {
            this.put(entry.getKey(), entry.getValue());
        }
    }

    /** 数字在计算过程中保留的小数位数 **/
    public Integer getDecimalCalcScale() {
        return decimalCalcScale;
    }

    /** 数字在计算过程中保留的小数位数 **/
    public void setDecimalCalcScale(Integer decimalCalcScale) {
        this.decimalCalcScale = decimalCalcScale;
    }

    private Object convertFieldToExpressionMap(Object object, int scale) {
        if (object == null) {
            return null;
        }
        if (cache.containsKey(object)) {
            return cache.get(object);
        }
        if (object instanceof ExpressionMap) {
            return object;
        }
        if (object instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) object;
            ExpressionMap result = new ExpressionMap();
            result.setDecimalCalcScale(scale);
            cache.put(object, result);
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String key = entry.getKey() == null ? null : entry.getKey().toString();
                result.put(key, convertFieldToExpressionMap(entry.getValue(), scale));
            }
            return result;
        } else if (VerifyTools.isCollection(object)) {
            List<Object> temp = ConvertTools.parseList(object);
            List<Object> list = new ArrayList<>(temp.size());
            for (Object item : temp) {
                list.add(convertFieldToExpressionMap(item, scale));
            }
            return object.getClass().isArray() ? list.toArray() : list;
        } else {
            // 普通对象不能自动转换为map, 因为EL表达式中有可能会调用对象的方法
            // Map<String, Object> map = JsonTools.beanToMap(object, true, false);
            return object;
        }
    }
}
