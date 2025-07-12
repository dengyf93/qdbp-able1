package com.gitee.qdbp.json.test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.testng.Assert;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.json.JsonFeature.Serialization;
import com.gitee.qdbp.tools.utils.JsonTools;

public class WriteMapNullValueTest {

    public void testEnabled() {
        // 创建一个包含 null 值的 Map
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", null);

        // 开启 WriteMapNullValue 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(map, feature);

        // 断言生成的 JSON 字符串包含 null 值对应的键值对
        Assert.assertTrue(json.contains("\"key1\":\"value1\""));
        Assert.assertTrue(json.contains("\"key2\":null"));
    }

    public void testDisabled() {
        // 创建一个包含 null 值的 Map
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", null);

        // 不开启 WriteMapNullValue 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(map, feature);

        // 断言生成的 JSON 字符串包含非 null 值对应的键值对
        Assert.assertTrue(json.contains("\"key1\":\"value1\""));
        // 断言生成的 JSON 字符串不包含 null 值对应的键值对
        Assert.assertFalse(json.contains("\"key2\":null"));
    }

    public void testEnabledWithEmptyMap() {
        // 测试空Map的情况
        Map<String, Object> emptyMap = Collections.emptyMap();
        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(emptyMap, feature);

        // 断言生成的JSON是空对象
        Assert.assertEquals("{}", json);
    }

    public void testDisabledWithEmptyMap() {
        // 测试空Map且不启用WriteMapNullValue的情况
        Map<String, Object> emptyMap = Collections.emptyMap();
        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(emptyMap, feature);

        // 断言生成的JSON是空对象
        Assert.assertEquals("{}", json);
    }

    public void testEnabledWithMultipleNulls() {
        // 测试多个null值的情况
        Map<String, Object> map = new HashMap<>();
        map.put("key1", null);
        map.put("key2", null);
        map.put("key3", "value3");

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(map, feature);

        // 断言所有键值对都被正确序列化
        Assert.assertTrue(json.contains("\"key1\":null"));
        Assert.assertTrue(json.contains("\"key2\":null"));
        Assert.assertTrue(json.contains("\"key3\":\"value3\""));
    }

    public void testDisabledWithMultipleNulls() {
        // 测试多个null值的情况
        Map<String, Object> map = new HashMap<>();
        map.put("key1", null);
        map.put("key2", null);
        map.put("key3", "value3");

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(map, feature);

        // 断言所有键值对都被正确序列化
        Assert.assertFalse(json.contains("\"key1\":null"));
        Assert.assertFalse(json.contains("\"key2\":null"));
        Assert.assertTrue(json.contains("\"key3\":\"value3\""));
    }

    public void testEnabledWithNestedMap() {
        // 测试嵌套Map的情况
        Map<String, Object> nestedMap = new HashMap<>();
        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put("innerKey1", null);
        innerMap.put("innerKey2", "innerValue");
        nestedMap.put("outerKey", innerMap);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(nestedMap, feature);

        // 断言嵌套的null值也被正确序列化
        Assert.assertTrue(json.contains("\"outerKey\":{"));
        Assert.assertTrue(json.contains("\"innerKey1\":null"));
        Assert.assertTrue(json.contains("\"innerKey2\":\"innerValue\""));
    }

    public void testDisabledWithNestedMap() {
        // 测试嵌套Map且不启用WriteMapNullValue的情况
        Map<String, Object> nestedMap = new HashMap<>();
        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put("innerKey1", null);
        innerMap.put("innerKey2", "innerValue");
        nestedMap.put("outerKey", innerMap);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(nestedMap, feature);

        // 断言生成的JSON不包含null值的键值对
        Assert.assertTrue(json.contains("\"outerKey\":{"));
        Assert.assertFalse(json.contains("\"innerKey1\":null"));
        Assert.assertTrue(json.contains("\"innerKey2\":\"innerValue\""));
    }

    public void testEnabledWithAllNulls() {
        // 测试所有值都为null且不启用WriteMapNullValue的情况
        Map<String, Object> allNullsMap = new HashMap<>();
        allNullsMap.put("key1", null);
        allNullsMap.put("key2", null);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(allNullsMap, feature);

        // 断言嵌套的null值也被正确序列化
        Assert.assertTrue(json.contains("\"key1\":null"));
        Assert.assertTrue(json.contains("\"key2\":null"));
    }

    public void testDisabledWithAllNulls() {
        // 测试所有值都为null且不启用WriteMapNullValue的情况
        Map<String, Object> allNullsMap = new HashMap<>();
        allNullsMap.put("key1", null);
        allNullsMap.put("key2", null);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(allNullsMap, feature);

        // 断言生成的JSON是空对象
        Assert.assertEquals("{}", json);
    }

    public void testEnabledWithSpecialCharacters() {
        // 测试包含特殊字符的键
        Map<String, Object> specialMap = new HashMap<>();
        specialMap.put("key\"with\"quotes", null);
        specialMap.put("key\nwith\nnewlines", "value");

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(specialMap, feature);

        // 断言特殊字符被正确转义
        Assert.assertTrue(json.contains("\"key\\\"with\\\"quotes\":null"));
        Assert.assertTrue(json.contains("\"key\\nwith\\nnewlines\":\"value\""));
    }
}