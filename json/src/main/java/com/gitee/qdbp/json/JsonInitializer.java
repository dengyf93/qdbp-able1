package com.gitee.qdbp.json;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JSON全局特性初始化<br>
 * 正确的操作顺序是先调JsonInitializer, 再使用JsonService
 *
 * @author zhaohuihua
 * @version 20230126
 */
public class JsonInitializer {

    private static final Logger log = LoggerFactory.getLogger(JsonServiceForFastjson.class);

    private static JsonFeature.Serialization GLOBAL_SERIALIZATION_FEATURE;

    public static void initGlobalSerializationFeature(JsonFeature.Serialization feature) {
        if (GLOBAL_SERIALIZATION_FEATURE != null && log.isDebugEnabled()) {
            // 正确的操作顺序是先调JsonInitializer.initGlobalSerializationFeature(), 再使用JsonService
            log.debug("Json global serialization feature already initialized, " +
                    "executing again will override the global setting.");
        }
        GLOBAL_SERIALIZATION_FEATURE = feature.copy().lockToUnmodifiable();
    }

    protected static JsonFeature.Serialization getGlobalSerializationFeature() {
        if (GLOBAL_SERIALIZATION_FEATURE == null) {
            GLOBAL_SERIALIZATION_FEATURE = new JsonFeature.Serialization().lockToUnmodifiable();
        }
        return GLOBAL_SERIALIZATION_FEATURE;
    }

    private static JsonFeature.Deserialization GLOBAL_DESERIALIZATION_FEATURE;

    public static void initGlobalDeserializationFeature(JsonFeature.Deserialization feature) {
        if (GLOBAL_DESERIALIZATION_FEATURE != null && log.isDebugEnabled()) {
            // 正确的操作顺序是先调JsonInitializer.initGlobalDeserializationFeature(), 再使用JsonService
            log.debug("Json global deserialization feature already initialized, " +
                    "executing again will override the global setting.");
        }
        GLOBAL_DESERIALIZATION_FEATURE = feature.copy().lockToUnmodifiable();
    }

    protected static JsonFeature.Deserialization getGlobalDeserializationFeature() {
        if (GLOBAL_DESERIALIZATION_FEATURE == null) {
            GLOBAL_DESERIALIZATION_FEATURE = new JsonFeature.Deserialization().lockToUnmodifiable();
        }
        return GLOBAL_DESERIALIZATION_FEATURE;
    }
}
