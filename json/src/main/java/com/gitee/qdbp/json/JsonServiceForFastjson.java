package com.gitee.qdbp.json;

import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONType;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.parser.JSONLexer;
import com.alibaba.fastjson.parser.JSONToken;
import com.alibaba.fastjson.parser.ParserConfig;
import com.alibaba.fastjson.parser.deserializer.JavaBeanDeserializer;
import com.alibaba.fastjson.serializer.DoubleSerializer;
import com.alibaba.fastjson.serializer.JSONSerializable;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.JavaBeanSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.serializer.SimpleDateFormatSerializer;
import com.alibaba.fastjson.util.TypeUtils;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * JsonService的Fastjson实现类<br>
 * 最低支持版本为fastjson-1.2.16
 *
 * @author zhaohuihua
 * @version 20211207
 */
public class JsonServiceForFastjson extends JsonServiceForBase {

    /** 全局实例 **/
    private static JsonServiceForFastjson DEFAULTS;

    /** 获取全局默认实例 **/
    public static JsonServiceForFastjson defaults() {
        if (DEFAULTS == null) {
            DEFAULTS = InnerInstance.INSTANCE;
        }
        return DEFAULTS;
    }

    private static class InnerInstance {

        public static final JsonServiceForFastjson INSTANCE = new JsonServiceForFastjson();
    }

    public JsonServiceForFastjson() {
        super();
    }

    public JsonServiceForFastjson(JsonFeature.Serialization serializationFeature,
            JsonFeature.Deserialization deserializationFeature) {
        super(serializationFeature, deserializationFeature);
    }

    @Override
    public <T> T convert(Object object, Class<T> clazz) {
        return TypeUtils.castToJavaBean(object, clazz);
    }

    @Override
    public String toJsonString(Object object, JsonFeature.Serialization feature) {
        if (object == null) {
            return null;
        }
        try (SerializeWriter out = new SerializeWriter()) {
            JSONSerializer serializer = generateJsonSerializer(out, feature);
            serializer.write(object);
            return out.toString();
        }
    }

    @Override
    public <T> T parseAsObject(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return null;
        }
        Feature[] features = generateParserFeatures(feature);
        return JSON.parseObject(jsonString, clazz, features);
    }

    @Override
    public Map<String, Object> parseAsMap(String jsonString, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new LinkedHashMap<>();
        }
        if (VerifyTools.isJsonObjectString(jsonString)) {
            Feature[] features = generateParserFeatures(feature);
            return JSON.parseObject(jsonString, features);
        } else {
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR)
                    .setDetails("parameter must be json object string.");
        }
    }

    @Override
    public <T> List<T> parseAsObjects(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        return doParseJsonArray(jsonString, clazz, feature);
    }

    protected <T> List<T> doParseJsonArray(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new ArrayList<>();
        }
        if (!VerifyTools.isJsonArrayString(jsonString)) {
            throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR)
                    .setDetails("parameter must be json array string.");
        }

        Feature[] features = generateParserFeatures(feature);
        int featureValues = 0;
        for (Feature f : features) {
            featureValues = Feature.config(featureValues, f, true);
        }

        // 只有 JSON.parseObject(String, Class, Feature[])
        // 没有 JSON.parseArray(String, Class, Feature[])
        // 参考 JSON.parseArray(String, Class, ParserConfig)
        ParserConfig parserConfig = ParserConfig.getGlobalInstance();
        try (DefaultJSONParser parser = new DefaultJSONParser(jsonString, parserConfig, featureValues)) {
            JSONLexer lexer = parser.lexer;
            int token = lexer.token();
            if (token == JSONToken.NULL) {
                lexer.nextToken();
                return new ArrayList<>();
            } else if (token == JSONToken.EOF && lexer.isBlankInput()) {
                return new ArrayList<>();
            } else {
                List<T> list = new ArrayList<>();
                parser.parseArray(clazz, list);
                parser.handleResovleTask(list);
                return list;
            }
        }
    }

    @Override
    public List<Map<String, Object>> parseAsMaps(String jsonString, JsonFeature.Deserialization feature) {
        List<Object> objects = parseAsObjects(jsonString, Object.class, feature);
        if (objects.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> maps = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            Object item = objects.get(i);
            if (item instanceof Map) {
                maps.add(MapTools.toJsonMap((Map<?, ?>) item));
            } else {
                throw new ServiceException(ResultCode.PARAMETER_FORMAT_ERROR)
                        .setDetails("parameter[" + i + "] can not convert to Map.");
            }
        }
        return maps;
    }

    /**
     * 将Map内容设置到Java对象中
     *
     * @param map Map
     * @param bean 目标Java对象
     */
    @Override
    public void mapFillToBean(Map<String, ?> map, Object bean) {
        if (map == null || map.isEmpty()) {
            return;
        }
        ParserConfig config = ParserConfig.getGlobalInstance();
        try {
            MapFillToBeanHandler handler = new MapFillToBeanHandler(bean, config);
            handler.createInstance(MapTools.toJsonMap(map), config);
        } catch (JSONException e) {
            throw e;
        } catch (Exception e) {
            throw new JSONException(e.getMessage(), e);
        }
    }

    /**
     * 将Map转换为Java对象
     *
     * @param <T> 目标类型
     * @param map Map
     * @param clazz 目标Java类
     * @return Java对象
     */
    @Override
    public <T> T mapToBean(Map<String, ?> map, Class<T> clazz) {
        if (map == null) {
            return null;
        }
        Map<String, Object> json = MapTools.toJsonMap(map);
        return TypeUtils.castToJavaBean(json, clazz, ParserConfig.getGlobalInstance());
    }

    /**
     * 将Java对象转换为Map<br>
     * copy from fastjson JSON.toJSON(), 保留enum和date
     *
     * @param bean Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map
     */
    @Override
    public Map<String, Object> beanToMap(Object bean, boolean deep, boolean clearBlankValue) {
        if (bean == null) {
            return null;
        }
        Map<String, Object> map = getBeanFieldValuesMap(bean, deep, SerializeConfig.getGlobalInstance());
        if (clearBlankValue) {
            MapTools.clearBlankValue(map);
        }
        return map;
    }

    protected JSONObject getBeanFieldValuesMap(Object bean, boolean deep, SerializeConfig config) {
        if (bean == null) {
            return null;
        }

        if (bean instanceof JSONObject) {
            return (JSONObject) bean;
        }

        if (bean instanceof JSONArray) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }

        if (bean instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) bean;

            Map<String, Object> innerMap;
            if (map instanceof LinkedHashMap) {
                innerMap = new LinkedHashMap<>(map.size());
            } else if (map instanceof TreeMap) {
                innerMap = new TreeMap<>();
            } else {
                innerMap = new HashMap<>(map.size());
            }

            JSONObject json = new JSONObject(innerMap);

            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String jsonKey = TypeUtils.castToString(entry.getKey());
                Object jsonValue = !deep ? entry.getValue() : beanToJson(entry.getValue(), config);
                json.put(jsonKey, jsonValue);
            }

            return json;
        }

        if (bean instanceof Collection) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }

        if (bean instanceof JSONSerializable) {
            String string = JSON.toJSONString(bean);
            Object json = JSON.parse(string);
            return getBeanFieldValuesMap(json, deep, config);
        }

        Class<?> clazz = bean.getClass();

        if (clazz.isEnum()) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }
        if (clazz == String.class) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }
        if (CharSequence.class.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }
        if (ReflectTools.isPrimitive(clazz, false)) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }
        if (clazz.isArray()) {
            throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
        }

        ObjectSerializer serializer = config.getObjectWriter(clazz);
        if (serializer instanceof JavaBeanSerializer) {
            JavaBeanSerializer javaBeanSerializer = (JavaBeanSerializer) serializer;

            JSONObject json = new JSONObject();
            try {
                Map<String, Object> values = javaBeanSerializer.getFieldValuesMap(bean);
                for (Map.Entry<String, Object> entry : values.entrySet()) {
                    Object jsonValue = !deep ? entry.getValue() : beanToJson(entry.getValue(), config);
                    json.put(entry.getKey(), jsonValue);
                }
            } catch (Exception e) {
                throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.", e);
            }
            return json;
        }

        throw new IllegalArgumentException(bean.getClass().getSimpleName() + " can't convert to map.");
    }

    /**
     * 将JavaBean对象转换为JSON对象<br>
     * 复制代码是为了保留日期/枚举不要被序列化
     *
     * @param javaObject JavaBean对象
     * @param config 序列化配置
     * @return JSON对象
     * @see JSON#toJSON(Object, SerializeConfig)
     */
    private Object beanToJson(Object javaObject, SerializeConfig config) {
        if (javaObject == null) {
            return null;
        }

        if (javaObject instanceof JSON) {
            return javaObject;
        }

        if (javaObject instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) javaObject;

            int size = map.size();
            Map<String, Object> innerMap;
            if (map instanceof LinkedHashMap) {
                innerMap = new LinkedHashMap<>(size);
            } else if (map instanceof TreeMap) {
                innerMap = new TreeMap<>();
            } else {
                innerMap = new HashMap<>(size);
            }

            JSONObject json = new JSONObject(innerMap);

            for (Map.Entry<?, ?> entry : map.entrySet()) {
                Object key = entry.getKey();
                String jsonKey = TypeUtils.castToString(key);
                Object jsonValue = beanToJson(entry.getValue(), config);
                json.put(jsonKey, jsonValue);
            }

            return json;
        }

        if (javaObject instanceof Collection) {
            Collection<?> collection = (Collection<?>) javaObject;

            JSONArray array = new JSONArray(collection.size());

            for (Object item : collection) {
                Object jsonValue = beanToJson(item, config);
                array.add(jsonValue);
            }

            return array;
        }

        if (javaObject instanceof JSONSerializable) {
            String json = JSON.toJSONString(javaObject);
            return JSON.parse(json);
        }

        Class<?> clazz = javaObject.getClass();

        if (clazz.isEnum()) {
            // return ((Enum<?>) bean).name();
            return javaObject;
        }
        if (clazz == String.class) {
            return javaObject;
        }
        if (CharSequence.class.isAssignableFrom(clazz)) {
            return javaObject.toString();
        }

        if (clazz.isArray()) {
            int len = Array.getLength(javaObject);

            JSONArray array = new JSONArray(len);

            for (int i = 0; i < len; ++i) {
                Object item = Array.get(javaObject, i);
                Object jsonValue = beanToJson(item, config);
                array.add(jsonValue);
            }

            return array;
        }

        if (ReflectTools.isPrimitive(clazz, false)) {
            // 保留原始类型及原始类型的包装类型/字符串/日期/枚举/Number的所有子类
            return javaObject;
        }

        ObjectSerializer serializer = config.getObjectWriter(clazz);
        if (serializer instanceof JavaBeanSerializer) {
            JavaBeanSerializer javaBeanSerializer = (JavaBeanSerializer) serializer;

            boolean ordered = false;
            if (serializerHasGetJsonType) {
                JSONType jsonType = javaBeanSerializer.getJSONType();
                if (jsonType != null) {
                    for (SerializerFeature serializerFeature : jsonType.serialzeFeatures()) {
                        if (serializerFeature == SerializerFeature.SortField
                                || serializerFeature == SerializerFeature.MapSortField) {
                            ordered = true;
                            break;
                        }
                    }
                }
            }

            JSONObject json = new JSONObject(ordered);
            try {
                // 自fastjson-1.2.11开始, 有getFieldValuesMap()方法
                Map<String, Object> values = javaBeanSerializer.getFieldValuesMap(javaObject);
                for (Map.Entry<String, Object> entry : values.entrySet()) {
                    json.put(entry.getKey(), beanToJson(entry.getValue(), config));
                }
            } catch (Exception e) {
                throw new JSONException("BeanConvertToJsonError", e);
            }
            return json;
        }

        String text = JSON.toJSONString(javaObject);
        return JSON.parse(text);
    }


    protected static JSONSerializer generateJsonSerializer(SerializeWriter writer, JsonFeature.Serialization feature) {
        SerializeConfig config = new SerializeConfig();
        if (!feature.isWriteDateAsTimestamp() && feature.getDateFormatPattern() != null) {
            config.put(Date.class, new SimpleDateFormatSerializer(feature.getDateFormatPattern()));
        }
        if (feature.getDoubleFormatPattern() != null) {
            config.put(Double.class, new DoubleSerializer(feature.getDoubleFormatPattern()));
        }
        JSONSerializer serializer = new JSONSerializer(writer, config);
        // fastjson无法按对象的原始字段顺序输出, 设置为true是按字母顺序, 设置为false则是乱序
        // serializer.config(SerializerFeature.SortField, false);
        // 是否处理循环引用 (设置为true就不会报错)
        serializer.config(SerializerFeature.DisableCircularReferenceDetect, !feature.isHandleCircularReference());
        // 字段名是否使用引号括起来
        serializer.config(SerializerFeature.QuoteFieldNames, feature.isQuoteFieldNames());
        // 是否使用单引号
        serializer.config(SerializerFeature.UseSingleQuotes, feature.isUseSingleQuotes());
        // 是否输出值为null的字段
        // serializer.config(SerializerFeature.WriteFieldNullValue, feature.isWriteFieldNullValue());
        // 是否输出Map中的null值
        serializer.config(SerializerFeature.WriteMapNullValue, feature.isWriteMapNullValue());
        // 输出枚举时是否使用toString
        serializer.config(SerializerFeature.WriteEnumUsingToString, feature.isWriteEnumUsingToString());
        // 序列化List类型数据时是否将null输出为空数组
        serializer.config(SerializerFeature.WriteNullListAsEmpty, feature.isWriteNullListAsEmpty());
        // 序列化String类型数据时是否将null输出为空字符串
        serializer.config(SerializerFeature.WriteNullStringAsEmpty, feature.isWriteNullStringAsEmpty());
        // 序列化Number类型数据时是否将null输出为0
        serializer.config(SerializerFeature.WriteNullNumberAsZero, feature.isWriteNullNumberAsZero());
        // 序列化Boolean类型数据时是否将null输出为false
        serializer.config(SerializerFeature.WriteNullBooleanAsFalse, feature.isWriteNullBooleanAsFalse());
        // 序列化BigDecimal类型数据时是否使用toPlainString()
        // Since: 1.2.16
        serializer.config(SerializerFeature.WriteBigDecimalAsPlain, feature.isWriteBigDecimalAsPlain());
        // 是否跳过transient修饰的字段
        serializer.config(SerializerFeature.SkipTransientField, feature.isSkipTransientField());
        // 是否输出格式化后的Json字符串
        serializer.config(SerializerFeature.PrettyFormat, feature.isPrettyFormat());
        // 序列化Date类型数据时是否输出为long时间戳
        if (feature.isWriteDateAsTimestamp()) {
            serializer.config(SerializerFeature.WriteDateUseDateFormat, false);
        } else {
            serializer.config(SerializerFeature.WriteDateUseDateFormat, true);
            if (feature.getDateFormatPattern() != null) {
                serializer.setDateFormat(feature.getDateFormatPattern());
            }
        }
        return serializer;
    }

    protected static Feature[] generateParserFeatures(JsonFeature.Deserialization feature) {
        List<Feature> config = new ArrayList<>();
        // Since: 1.2.42
        if (supportNonStringKeyAsString) {
            config.add(Feature.NonStringKeyAsString);
        }
        // 是否自动关闭流
        config.add(Feature.AutoCloseSource);
        // 对字段名调用String.intern()
        config.add(Feature.InternFieldNames);
        // 是否允许Json字符串中带注释
        config.add(Feature.AllowComment);
        // 是否允许json字段名不被引号括起来
        config.add(Feature.AllowUnQuotedFieldNames);
        // 是否允许json字段名和字段值使用单引号括起来
        config.add(Feature.AllowSingleQuotes);
        // 是否允许多余的逗号
        config.add(Feature.AllowArbitraryCommas);
        // 排序的字段顺序快速匹配
        config.add(Feature.SortFeidFastMatch);
        // 忽略不匹配
        config.add(Feature.IgnoreNotMatch);
        // 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象
        if (feature.isUseBigDecimalForFloats()) {
            config.add(Feature.UseBigDecimal);
        }
        // 遇到未知属性时是否抛出异常 ( FastJson不支持, 默认不会抛出异常 )
        // if (feature.isFailOnUnknownFields()) {
        // }
        // 遇到未知的枚举值时是否抛出异常
        if (feature.isFailOnUnknownEnumValues() && supportErrorOnEnumNotMatch) {
            // Since: 1.2.55
            config.add(Feature.ErrorOnEnumNotMatch);
        }
        // 是否将null字段串初始化为空字符串
        if (feature.isReadNullStringAsEmpty()) {
            config.add(Feature.InitStringFieldAsEmpty);
        }
        return config.toArray(new Feature[0]);
    }

    private static boolean existField(Class<?> clazz, String fieldName) {
        return ReflectTools.findField(clazz, fieldName) != null;
    }

    // Since: 1.2.42
    private static final boolean supportErrorOnEnumNotMatch;
    // Since: 1.2.55
    private static final boolean supportNonStringKeyAsString;
    // Since: 1.2.76
    private static final boolean serializerHasGetJsonType;

    static {
        supportErrorOnEnumNotMatch = existField(Feature.class, "ErrorOnEnumNotMatch");
        supportNonStringKeyAsString = existField(Feature.class, "NonStringKeyAsString");
        serializerHasGetJsonType = existField(JavaBeanSerializer.class, "getJSONType");
    }

    private static class MapFillToBeanHandler extends JavaBeanDeserializer {
        private final Object bean;

        public MapFillToBeanHandler(Object bean, ParserConfig config) {
            super(config, bean.getClass());
            this.bean = bean;
        }

        @Override
        public Object createInstance(DefaultJSONParser parser, Type type) {
            // 调用此方法时: JavaBeanDeserializer.createInstance(Map<String, Object> map, ParserConfig config)
            // 会调用本方法: createInstance(DefaultJSONParser parser, Type type)
            // 这里直接返回构造方法中传入的bean, 达到将map赋值给已知对象的目的
            return bean;
        }
    }
}
