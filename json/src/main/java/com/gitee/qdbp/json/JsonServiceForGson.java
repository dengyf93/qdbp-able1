package com.gitee.qdbp.json;

import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.MapTools;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.ToNumberPolicy;
import com.google.gson.reflect.TypeToken;

/**
 * JsonService的Gson实现类
 *
 * @author zhaohuihua
 * @version 20211207
 */
public class JsonServiceForGson extends JsonServiceForBase {

    @Override
    public <T> T convert(Object object, Type type) {
        String string = toJsonString(object, serializationFeature);
        return parseAsObject(string, type, deserializationFeature);
    }

    @Override
    public <T> T convert(Object object, Class<T> clazz) {
        String string = toJsonString(object, serializationFeature);
        return parseAsObject(string, clazz, deserializationFeature);
    }

    @Override
    public String toJsonString(Object object, JsonFeature.Serialization feature) {
        if (object == null) {
            return null;
        }
        Gson gson = generateGson(feature, deserializationFeature);
        return gson.toJson(object);
    }

    @Override
    public Map<String, Object> parseAsMap(String jsonString, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new LinkedHashMap<>();
        }
        Gson gson = generateGson(serializationFeature, feature);
        Type type = new TypeToken<Map<String, Object>>() {}.getType();
        return gson.fromJson(jsonString, type);
    }

    @Override
    public List<Map<String, Object>> parseAsMaps(String jsonString, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new ArrayList<>();
        }
        Gson gson = generateGson(serializationFeature, feature);
        Type type = new TypeToken<List<Map<String, Object>>>() {}.getType();
        return gson.fromJson(jsonString, type);
    }

    @Override
    public <T> T parseAsObject(String jsonString, Type type, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return null;
        }
        Gson gson = generateGson(serializationFeature, feature);
        return gson.fromJson(jsonString, type);
    }

    @Override
    public <T> T parseAsObject(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return null;
        }
        Gson gson = generateGson(serializationFeature, feature);
        return gson.fromJson(jsonString, clazz);
    }

    @Override
    public <T> List<T> parseAsObjects(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new ArrayList<>();
        }
        Gson gson = generateGson(serializationFeature, feature);
        Type type = TypeToken.getParameterized(List.class, clazz).getType();
        return gson.fromJson(jsonString, type);
    }

    @Override
    public <T> T mapToBean(Map<String, ?> map, Class<T> clazz) {
        Gson gson = generateGson(serializationFeature, deserializationFeature);
        return gson.fromJson(gson.toJsonTree(map), clazz);
    }

    @Override
    public Map<String, Object> beanToMap(Object bean, boolean deep, boolean clearBlankValue) {
        if (bean == null) {
            return null;
        }
        String string = toJsonString(bean, serializationFeature);
        Map<String, Object> map = parseAsMap(string, deserializationFeature);
        if (clearBlankValue) {
            MapTools.clearBlankValue(map);
        }
        return map;
    }

    protected Gson generateGson(JsonFeature.Serialization sf, JsonFeature.Deserialization df) {
        GsonBuilder builder = new GsonBuilder();
        // 禁用HTML转义
        builder.disableHtmlEscaping();
        // 宽容模式
        builder.setLenient();
        // 默认的转数字策略是ToNumberPolicy.DOUBLE, 导致所有的整数全转换为double了
        builder.setObjectToNumberStrategy(ToNumberPolicy.LAZILY_PARSED_NUMBER);
        // 排除STATIC/FINAL字段
        builder.excludeFieldsWithModifiers(Modifier.STATIC);
        builder.excludeFieldsWithModifiers(Modifier.FINAL);
        // 是否跳过transient修饰的字段
        if (sf.isSkipTransientField()) {
            builder.excludeFieldsWithModifiers(Modifier.TRANSIENT);
        }
        builder.addDeserializationExclusionStrategy(new GsonExclusionStrategy(sf));

        // 是否处理循环引用 (设置为true时不应该报错)
        // mapper.configure(SerializationFeature.FAIL_ON_SELF_REFERENCES, false);
        // mapper.configure(SerializationFeature.WRITE_SELF_REFERENCES_AS_NULL, sf.isHandleCircularReference());
        // 字段名是否使用引号括起来
        // mapper.configure(JsonWriteFeature.QUOTE_FIELD_NAMES, feature.isQuoteFieldNames());
        // 是否使用单引号 (jackson不支持)
        // feature.isUseSingleQuotes()
        // 是否输出值为null的字段
        if (sf.isWriteNullValue()) {
            builder.serializeNulls();
        }
        // 是否输出Map中的null值
        // sf.isWriteMapNullValue()
        // 输出枚举时是否使用toString
        // mapper.configure(SerializationFeature.WRITE_ENUMS_USING_INDEX, !sf.isWriteEnumUsingToString());
        // mapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, sf.isWriteEnumUsingToString());

        // gson无法实现null转换为其他值, 因为TreeTypeAdapter的nullSafe=true
        // 只有注解才通指定@JsonAdapter(nullSafe=false)
        // 序列化List类型数据时是否将null输出为空数组
        if (sf.isWriteNullListAsEmpty()) {
        }
        // 序列化String类型数据时是否将null输出为空字符串
        if (sf.isWriteNullStringAsEmpty()) {
            // builder.registerTypeAdapter(String.class, new StringNullValueSerializer());
        }
        // 序列化Number类型数据时是否将null输出为0
        if (sf.isWriteNullNumberAsZero()) {
            // builder.registerTypeAdapter(Number.class, new NumberNullValueSerializer());
        }
        // 序列化Boolean类型数据时是否将null输出为false
        if (sf.isWriteNullBooleanAsFalse()) {
            // builder.registerTypeAdapter(Boolean.class, new BooleanNullValueSerializer());
        }

        // 序列化BigDecimal类型数据时是否使用toPlainString()
        if (sf.isWriteBigDecimalAsPlain()) {
            builder.registerTypeAdapter(BigDecimal.class, new BigDecimalToPlainStringSerializer());
        }
        // 是否输出格式化后的Json字符串
        if (sf.isPrettyFormat()) {
            builder.setPrettyPrinting();
        }
        // 序列化Date类型数据时是否输出为long时间戳
        if (sf.isWriteDateAsTimestamp()) {
            builder.registerTypeAdapter(Date.class, new DateToTimestampSerializer());
        }
        if (!sf.isWriteDateAsTimestamp() && sf.getDateFormatPattern() != null) {
            builder.setDateFormat(sf.getDateFormatPattern());
        }

        // // 是否允许Json字符串中带注释
        // mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
        // // 是否允许json字段名不被引号括起来
        // mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        // // 是否允许json字段名和字段值使用单引号括起来
        // mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        // // 遇到未知属性时是否抛出异常
        // mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, df.isFailOnUnknownFields());
        // // 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象
        // mapper.configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, df.isUseBigDecimalForFloats());
        // // 遇到未知属性时是否抛出异常
        // mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, !df.isFailOnUnknownEnumValues());
        // // 是否将null字段串初始化为空字符串
        // // feature.isReadNullStringAsEmpty()

        return builder.create();
    }

    private static class GsonExclusionStrategy implements ExclusionStrategy {
        private final JsonFeature.Serialization sf;
        public GsonExclusionStrategy(JsonFeature.Serialization sf) {
            this.sf = sf;
        }

        @Override
        public boolean shouldSkipField(FieldAttributes f) {
            return f.hasModifier(Modifier.FINAL) || f.hasModifier(Modifier.STATIC) ||
                    sf.isSkipTransientField() && f.hasModifier(Modifier.TRANSIENT);
        }

        @Override
        public boolean shouldSkipClass(Class<?> clazz) {
            return false;
        }
    }

    private static class BigDecimalToPlainStringSerializer implements JsonSerializer<BigDecimal> {
        @Override
        public JsonElement serialize(BigDecimal src, Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? JsonNull.INSTANCE : new JsonPrimitive(src.toPlainString());
        }
    }

    private static class DateToTimestampSerializer implements JsonSerializer<Date> {
        @Override
        public JsonElement serialize(Date src, Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? JsonNull.INSTANCE : new JsonPrimitive(src.getTime());
        }
    }
}
