package com.gitee.qdbp.json;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * JsonService的Jackson实现类
 *
 * @author zhaohuihua
 * @version 20211207
 */
public class JsonServiceForJackson extends JsonServiceForBase {

    @Override
    public <T> T convert(Object object, Class<T> clazz) {
        String string = toJsonString(object, serializationFeature);
        return parseAsObject(string, clazz, deserializationFeature);
    }

    @Override
    public <T> T convert(Object object, Type type) {
        String string = toJsonString(object, serializationFeature);
        return parseAsObject(string, type, deserializationFeature);
    }

    @Override
    public String toJsonString(Object object, JsonFeature.Serialization feature) {
        if (object == null) {
            return null;
        }
        ObjectMapper mapper = generateObjectMapper(feature, deserializationFeature);
        try {
            return mapper.writeValueAsString(object);
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e)
                    .setDetails("{} to json string error", object.getClass().getSimpleName());
        }
    }

    @Override
    public Map<String, Object> parseAsMap(String jsonString, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new LinkedHashMap<>();
        }
        ObjectMapper mapper = generateObjectMapper(serializationFeature, feature);
        try {
            return mapper.readValue(jsonString, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e).setDetails("parse json object string error");
        }
    }

    @Override
    public List<Map<String, Object>> parseAsMaps(String jsonString, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new ArrayList<>();
        }
        ObjectMapper mapper = generateObjectMapper(serializationFeature, feature);
        try {
            return mapper.readValue(jsonString, new TypeReference<List<Map<String, Object>>>() {});
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e).setDetails("parse json array string error");
        }
    }

    @Override
    public <T> T parseAsObject(String jsonString, Type type, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return null;
        }
        ObjectMapper mapper = generateObjectMapper(serializationFeature, feature);
        JavaType javaType = mapper.getTypeFactory().constructType(type);
        try {
            return mapper.readValue(jsonString, javaType);
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e).setDetails("parse json object string error");
        }
    }

    @Override
    public <T> T parseAsObject(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return null;
        }
        ObjectMapper mapper = generateObjectMapper(serializationFeature, feature);
        try {
            return mapper.readValue(jsonString, clazz);
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e).setDetails("parse json object string error");
        }
    }

    @Override
    public <T> List<T> parseAsObjects(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        if (jsonString == null || jsonString.trim().length() == 0) {
            return new ArrayList<>();
        }
        ObjectMapper mapper = generateObjectMapper(serializationFeature, feature);
        JavaType targetType = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
        try {
            return mapper.readValue(jsonString, targetType);
        } catch (IOException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e).setDetails("parse json array string error");
        }
    }

    @SuppressWarnings("deprecation")
    protected ObjectMapper generateObjectMapper(JsonFeature.Serialization sf, JsonFeature.Deserialization df) {
        ObjectMapper mapper = new ObjectMapper();
        // 是否处理循环引用 (设置为true时不应该报错)
        // Since: 2.4
        if (supportFailOnSelfReferences) {
            mapper.configure(SerializationFeature.FAIL_ON_SELF_REFERENCES, false);
        }
        // Since: 2.11
        if (supportWriteSelfReferencesAsNull) {
            mapper.configure(SerializationFeature.WRITE_SELF_REFERENCES_AS_NULL, sf.isHandleCircularReference());
        }
        // 字段名是否使用引号括起来
        // mapper.configure(JsonWriteFeature.QUOTE_FIELD_NAMES, feature.isQuoteFieldNames());
        // 是否使用单引号 (jackson不支持)
        // feature.isUseSingleQuotes()
        // 是否输出值为null的字段
        // sf.isWriteFieldNullValue()
        // 是否输出Map中的null值
        mapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, sf.isWriteMapNullValue());
        // 输出枚举时是否使用toString
        mapper.configure(SerializationFeature.WRITE_ENUMS_USING_INDEX, !sf.isWriteEnumUsingToString());
        mapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, sf.isWriteEnumUsingToString());
        // 序列化List类型数据时是否将null输出为空数组
        if (sf.isWriteNullListAsEmpty()) {

        }
        // 序列化String类型数据时是否将null输出为空字符串
        if (sf.isWriteNullStringAsEmpty()) {

        }
        // 序列化Number类型数据时是否将null输出为0
        if (sf.isWriteNullNumberAsZero()) {

        }
        // 序列化Boolean类型数据时是否将null输出为false
        if (sf.isWriteNullBooleanAsFalse()) {

        }
        // 序列化BigDecimal类型数据时是否使用toPlainString()
        // Since: 2.3
        if (supportWriteBigDecimalAsPlain) {
            mapper.configure(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN, sf.isWriteBigDecimalAsPlain());
        }
        // 是否跳过transient修饰的字段
        if (sf.isSkipTransientField()) {

        }
        // 是否输出格式化后的Json字符串
        mapper.configure(SerializationFeature.INDENT_OUTPUT, sf.isPrettyFormat());
        // 序列化Date类型数据时是否输出为long时间戳
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, sf.isWriteDateAsTimestamp());
        if (!sf.isWriteDateAsTimestamp() && sf.getDateFormatPattern() != null) {
            mapper.setDateFormat(new SimpleDateFormat(sf.getDateFormatPattern()));
        }


        // 是否允许Json字符串中带注释
        mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);
        // 是否允许json字段名不被引号括起来
        mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        // 是否允许json字段名和字段值使用单引号括起来
        mapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
        // 遇到未知属性时是否抛出异常
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, df.isFailOnUnknownFields());
        // 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象
        mapper.configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, df.isUseBigDecimalForFloats());
        // 遇到未知属性时是否抛出异常
        // Since: 2.0
        if (supportReadUnknownEnumValuesAsNull) {
            mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, !df.isFailOnUnknownEnumValues());
        }
        // 是否将null字段串初始化为空字符串
        // feature.isReadNullStringAsEmpty()

        return mapper;
    }

    private static boolean existField(Class<?> clazz, String fieldName) {
        return ReflectTools.findField(clazz, fieldName) != null;
    }

    // Since: 2.4
    private static final boolean supportFailOnSelfReferences;
    // Since: 2.11
    private static final boolean supportWriteSelfReferencesAsNull;
    // Since: 2.3
    private static final boolean supportWriteBigDecimalAsPlain;
    // Since: 2.0
    private static final boolean supportReadUnknownEnumValuesAsNull;

    static {
        supportFailOnSelfReferences = existField(SerializationFeature.class, "FAIL_ON_SELF_REFERENCES");
        supportWriteSelfReferencesAsNull = existField(SerializationFeature.class, "WRITE_SELF_REFERENCES_AS_NULL");
        supportWriteBigDecimalAsPlain = existField(JsonGenerator.Feature.class, "WRITE_BIGDECIMAL_AS_PLAIN");
        supportReadUnknownEnumValuesAsNull = existField(DeserializationFeature.class, "READ_UNKNOWN_ENUM_VALUES_AS_NULL");
    }
}
