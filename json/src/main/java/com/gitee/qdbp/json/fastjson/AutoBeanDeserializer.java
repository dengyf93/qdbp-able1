package com.gitee.qdbp.json.fastjson;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONValidator;
import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.ParserConfig;
import com.alibaba.fastjson.parser.deserializer.FieldDeserializer;
import com.alibaba.fastjson.parser.deserializer.JavaBeanDeserializer;
import com.alibaba.fastjson.parser.deserializer.Jdk8DateCodec;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.util.FieldInfo;
import com.alibaba.fastjson.util.JavaBeanInfo;
import com.alibaba.fastjson.util.TypeUtils;
import com.gitee.qdbp.tools.utils.MapTools;

/**
 * 反序列化处理类优化, 解决自定义的JavaBeanDeserializer在map转对象时不生效的问题 (V1.2.83)<br>
 * 重写JavaBeanDeserializer.createInstance(Map, ParserConfig), 增加了deserializeFieldValue处理逻辑
 *
 * @author zhaohuihua
 * @version 20230521
 */
public class AutoBeanDeserializer extends JavaBeanDeserializer {

    public AutoBeanDeserializer(ParserConfig config, Class<?> clazz) {
        super(config, clazz, clazz);
    }

    public AutoBeanDeserializer(ParserConfig config, Class<?> clazz, Type type){
        super(config, clazz, type);
    }

    public AutoBeanDeserializer(ParserConfig config, JavaBeanInfo beanInfo){
        super(config, beanInfo);
    }

    protected static boolean deserializeFieldValue(Object object, Object fieldValue, FieldDeserializer fieldDeserializer,
            ParserConfig config) throws IllegalAccessException, InvocationTargetException {
        // 增加判断, 如果值是map, 调用createInstance(Map<String, Object> map, ParserConfig config)
        // 从JavaBeanDeserializer.createInstance(Map, ParserConfig), 增加了这一段逻辑
        // 这样自定义的JavaBeanDeserializer在map转对象时才能生效; 如果不加, map会转换为字符串再调DefaultJSONParser处理, 就不会生效
        FieldInfo fieldInfo = fieldDeserializer.fieldInfo;
        Field field = fieldDeserializer.fieldInfo.field;
        Class<?> fieldType = field.getType();
        if (fieldValue instanceof Map) {
            ObjectDeserializer deserializer = config.getDeserializer(fieldInfo);
            if (deserializer instanceof JavaBeanDeserializer) {
                JavaBeanDeserializer fieldBeanDeserializer = (JavaBeanDeserializer) deserializer;
                Map<String, Object> valueMaps = MapTools.toJsonMap((Map<?, ?>) fieldValue);
                Object fieldBean = fieldBeanDeserializer.createInstance(valueMaps, config);
                fieldDeserializer.setValue(object, fieldBean);
                return true;
            }
        } else if (fieldValue instanceof Collection && Collection.class.isAssignableFrom(fieldType)) {
            Collection<?> values = (Collection<?>) fieldValue;
            boolean isAllMapItems = true;
            for (Object o : values) {
                if (o != null && !(o instanceof Map)) {
                    isAllMapItems = false;
                    break;
                }
            }
            if (isAllMapItems) {
                Class<?> ctualClass = getFirstActualClass(field);
                ObjectDeserializer deserializer = config.getDeserializer(ctualClass);
                if (deserializer instanceof JavaBeanDeserializer) {
                    JavaBeanDeserializer fieldBeanDeserializer = (JavaBeanDeserializer) deserializer;
                    List<Object> list = new ArrayList<>();
                    for (Object o : values) {
                        if (o == null) {
                            list.add(null);
                        } else {
                            Map<String, Object> valueMaps = MapTools.toJsonMap((Map<?, ?>) o);
                            Object fieldBean = fieldBeanDeserializer.createInstance(valueMaps, config);
                            list.add(fieldBean);
                        }
                    }
                    Object fieldBean = TypeUtils.cast(list, fieldType, config);
                    fieldDeserializer.setValue(object, fieldBean);
                    return true;
                }
            }
        }
        return false;
    }

    private static Class<?> getFirstActualClass(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) genericType;
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            if (actualTypeArguments.length == 1) {
                return (Class<?>) actualTypeArguments[0];
            }
        }
        return null;
    }

    @Override
    public Object createInstance(Map<String, Object> map, ParserConfig config)
            throws IllegalArgumentException, IllegalAccessException, InvocationTargetException {
        Object object = null;

        if (beanInfo.creatorConstructor == null && beanInfo.factoryMethod == null) {
            object = createInstance(null, clazz);

            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                FieldDeserializer fieldDeser = smartMatch(key);
                if (fieldDeser == null) {
                    continue;
                }

                final FieldInfo fieldInfo = fieldDeser.fieldInfo;
                Field field = fieldDeser.fieldInfo.field;
                Type paramType = fieldInfo.fieldType;

                // 增加判断, 如果值是Map或List<Map>, 调用createInstance(Map<String, Object> map, ParserConfig config)
                if (deserializeFieldValue(object, value, fieldDeser, config)) {
                    continue;
                }

                Class<?> fieldClass = fieldInfo.fieldClass;
                JSONField fieldAnnotation = fieldInfo.getAnnotation();

                if (fieldInfo.declaringClass != null
                        && ((!fieldClass.isInstance(value))
                        || (fieldAnnotation != null && fieldAnnotation.deserializeUsing() != Void.class))
                ) {
                    String input;
                    if (value instanceof String && JSONValidator.from(((String) value)).validate()) {
                        input = (String) value;
                    } else {
                        input = JSON.toJSONString(value);
                    }

                    DefaultJSONParser parser = new DefaultJSONParser(input);
                    fieldDeser.parseField(parser, object, paramType, null);
                    continue;
                }

                if (field != null && fieldInfo.method == null) {
                    Class<?> fieldType = field.getType();
                    if (fieldType == boolean.class) {
                        if (value == Boolean.FALSE) {
                            field.setBoolean(object, false);
                            continue;
                        }

                        if (value == Boolean.TRUE) {
                            field.setBoolean(object, true);
                            continue;
                        }
                    } else if (fieldType == int.class) {
                        if (value instanceof Number) {
                            field.setInt(object, ((Number) value).intValue());
                            continue;
                        }
                    } else if (fieldType == long.class) {
                        if (value instanceof Number) {
                            field.setLong(object, ((Number) value).longValue());
                            continue;
                        }
                    } else if (fieldType == float.class) {
                        if (value instanceof Number) {
                            field.setFloat(object, ((Number) value).floatValue());
                            continue;
                        } else if (value instanceof String) {
                            String strVal = (String) value;
                            float floatValue;
                            if (strVal.length() <= 10) {
                                floatValue = TypeUtils.parseFloat(strVal);
                            } else {
                                floatValue = Float.parseFloat(strVal);
                            }

                            field.setFloat(object, floatValue);
                            continue;
                        }
                    } else if (fieldType == double.class) {
                        if (value instanceof Number) {
                            field.setDouble(object, ((Number) value).doubleValue());
                            continue;
                        } else if (value instanceof String) {
                            String strVal = (String) value;
                            double doubleValue;
                            if (strVal.length() <= 10) {
                                doubleValue = TypeUtils.parseDouble(strVal);
                            } else {
                                doubleValue = Double.parseDouble(strVal);
                            }

                            field.setDouble(object, doubleValue);
                            continue;
                        }
                    } else if (value != null && paramType == value.getClass()) {
                        field.set(object, value);
                        continue;
                    }
                }

                String format = fieldInfo.format;
                if (format != null && paramType == Date.class) {
                    value = TypeUtils.castToDate(value, format);
                } else if (format != null && (paramType instanceof Class)
                        && (((Class<?>) paramType).getName().equals("java.time.LocalDateTime"))) {
                    value = Jdk8DateCodec.castToLocalDateTime(value, format);
                } else {
                    if (paramType instanceof ParameterizedType) {
                        value = TypeUtils.cast(value, (ParameterizedType) paramType, config);
                    } else {
                        value = TypeUtils.cast(value, paramType, config);
                    }
                }

                fieldDeser.setValue(object, value);
            }

            if (beanInfo.buildMethod != null) {
                Object builtObj;
                try {
                    builtObj = beanInfo.buildMethod.invoke(object);
                } catch (Exception e) {
                    throw new JSONException("build object error", e);
                }

                return builtObj;
            }

            return object;
        }


        FieldInfo[] fieldInfoList = beanInfo.fields;
        int size = fieldInfoList.length;
        Object[] params = new Object[size];
        Map<String, Integer> missFields = null;
        for (int i = 0; i < size; ++i) {
            FieldInfo fieldInfo = fieldInfoList[i];
            Object param = map.get(fieldInfo.name);

            if (param == null) {
                Class<?> fieldClass = fieldInfo.fieldClass;
                if (fieldClass == int.class) {
                    param = 0;
                } else if (fieldClass == long.class) {
                    param = 0L;
                } else if (fieldClass == short.class) {
                    param = (short) 0;
                } else if (fieldClass == byte.class) {
                    param = (byte) 0;
                } else if (fieldClass == float.class) {
                    param = (float) 0;
                } else if (fieldClass == double.class) {
                    param = (double) 0;
                } else if (fieldClass == char.class) {
                    param = '0';
                } else if (fieldClass == boolean.class) {
                    param = false;
                }
                if (missFields == null) {
                    missFields = new HashMap<String, Integer>();
                }
                missFields.put(fieldInfo.name, i);
            }
            params[i] = param;
        }

        if (missFields != null) {
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                FieldDeserializer fieldDeser = smartMatch(key);
                if (fieldDeser != null) {
                    Integer index = missFields.get(fieldDeser.fieldInfo.name);
                    if (index != null) {
                        params[index] = value;
                    }
                }
            }
        }

        if (beanInfo.creatorConstructor != null) {
            boolean hasNull = false;
            if (beanInfo.kotlin) {
                for (int i = 0; i < params.length; i++) {
                    Object param = params[i];
                    if (param == null) {
                        if (i < beanInfo.fields.length) {
                            FieldInfo fieldInfo = beanInfo.fields[i];
                            if (fieldInfo.fieldClass == String.class) {
                                hasNull = true;
                            }
                        }
                    } else if (param.getClass() != beanInfo.fields[i].fieldClass){
                        params[i] = TypeUtils.cast(param, beanInfo.fields[i].fieldClass, config);
                    }
                }
            }

            if (hasNull && beanInfo.kotlinDefaultConstructor != null) {
                try {
                    object = beanInfo.kotlinDefaultConstructor.newInstance();

                    for (int i = 0; i < params.length; i++) {
                        final Object param = params[i];
                        if (param != null && i < beanInfo.fields.length) {
                            FieldInfo fieldInfo = beanInfo.fields[i];
                            fieldInfo.set(object, param);
                        }
                    }
                } catch (Exception e) {
                    throw new JSONException("create instance error, "
                            + beanInfo.creatorConstructor.toGenericString(), e);
                }
            } else {
                try {
                    object = beanInfo.creatorConstructor.newInstance(params);
                } catch (Exception e) {
                    throw new JSONException("create instance error, "
                            + beanInfo.creatorConstructor.toGenericString(), e);
                }
            }
        } else if (beanInfo.factoryMethod != null) {
            try {
                object = beanInfo.factoryMethod.invoke(null, params);
            } catch (Exception e) {
                throw new JSONException("create factory method error, " + beanInfo.factoryMethod.toString(), e);
            }
        }

        return object;
    }
}
