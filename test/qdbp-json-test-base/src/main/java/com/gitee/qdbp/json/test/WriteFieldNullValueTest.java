package com.gitee.qdbp.json.test;

import java.util.Map;
import org.testng.Assert;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.json.JsonFeature.Serialization;
import com.gitee.qdbp.tools.utils.JsonTools;

public class WriteFieldNullValueTest {

    // 定义内部类
    static class TestClass {
        String field1;
        Long field2;
        String[] field3;
        Map<String, Object> field4;

        public TestClass(String field1, Long field2, String[] field3, Map<String, Object> field4) {
            this.field1 = field1;
            this.field2 = field2;
            this.field3 = field3;
            this.field4 = field4;
        }
    }

    public void testEnabled() {
        // 创建包含 null 值的对象
        TestClass obj = new TestClass("value1", null, new String[] {"item1", "item2"}, null);

        // 开启 WriteFieldNullValue 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(obj, feature);

        // 断言生成的 JSON 字符串包含 null 值对应的键值对
        Assert.assertTrue(json.contains("\"field1\":\"value1\""));
        Assert.assertTrue(json.contains("\"field2\":null"));
        Assert.assertTrue(json.contains("\"field3\":[\"item1\",\"item2\"]"));
        Assert.assertTrue(json.contains("\"field4\":null"));
    }

    public void testDisabled() {
        // 创建包含 null 值的对象
        TestClass obj = new TestClass("value1", null, new String[] {"item1", "item2"}, null);

        // 不开启 WriteFieldNullValue 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(obj, feature);

        // 断言生成的 JSON 字符串包含非 null 值对应的键值对
        Assert.assertTrue(json.contains("\"field1\":\"value1\""));
        // 断言生成的 JSON 字符串不包含 null 值对应的键值对
        Assert.assertFalse(json.contains("\"field2\":null"));
        Assert.assertTrue(json.contains("\"field3\":[\"item1\",\"item2\"]"));
        Assert.assertFalse(json.contains("\"field4\":null"));
    }

    public void testEnabledWithAllNulls() {
        // 测试所有字段都为 null 的情况
        TestClass obj = new TestClass(null, null, null, null);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(obj, feature);

        // 断言所有键值对都被正确序列化
        Assert.assertTrue(json.contains("\"field1\":null"));
        Assert.assertTrue(json.contains("\"field2\":null"));
        Assert.assertTrue(json.contains("\"field3\":null"));
        Assert.assertTrue(json.contains("\"field4\":null"));
    }

    public void testDisabledWithAllNulls() {
        // 测试所有字段都为 null 的情况
        TestClass obj = new TestClass(null, null, null, null);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(obj, feature);

        // 断言生成的JSON是空对象
        Assert.assertEquals("{}", json);
    }

    public void testEnabledWithSpecialCharacters() {
        // 测试包含特殊字符的字段
        TestClass obj = new TestClass("value\"1", 888L, new String[] {"item\"1", "item\n2"}, null);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(obj, feature);

        // 断言特殊字符被正确转义
        Assert.assertTrue(json.contains("\"field1\":\"value\\\"1\""));
        Assert.assertTrue(json.contains("\"field2\":888"));
        Assert.assertTrue(json.contains("\"field3\":[\"item\\\"1\",\"item\\n2\"]"));
        Assert.assertTrue(json.contains("\"field4\":null"));
    }

    // 定义嵌套对象的内部类
    static class OuterTestClass {
        String stringField;
        int intField;
        InnerTestClass innerField;

        public OuterTestClass(String stringField, int intField, InnerTestClass innerField) {
            this.stringField = stringField;
            this.intField = intField;
            this.innerField = innerField;
        }
    }

    static class InnerTestClass {
        boolean booleanField;
        Double doubleField;
        String[] arrayField;

        public InnerTestClass(boolean booleanField, Double doubleField, String[] arrayField) {
            this.booleanField = booleanField;
            this.doubleField = doubleField;
            this.arrayField = arrayField;
        }
    }

    public void testEnabledWithNestedMap() {
        // 测试嵌套对象的情况
        InnerTestClass innerObj = new InnerTestClass(true, null, new String[] {"item1", "item2"});
        OuterTestClass outerObj = new OuterTestClass("outerValue1", 100, innerObj);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(true);
        String json = JsonTools.toJsonString(outerObj, feature);

        // 断言嵌套的null值也被正确序列化
        Assert.assertTrue(json.contains("\"stringField\":\"outerValue1\""));
        Assert.assertTrue(json.contains("\"innerField\":{"));
        Assert.assertTrue(json.contains("\"booleanField\":true"));
        Assert.assertTrue(json.contains("\"doubleField\":null"));
        Assert.assertTrue(json.contains("\"arrayField\":["));
        Assert.assertTrue(json.contains("\"intField\":100"));
    }

    public void testDisabledWithNestedMap() {
        // 测试嵌套对象且不启用WriteFieldNullValue的情况
        InnerTestClass innerObj = new InnerTestClass(true, null, new String[] {"item1", "item2"});
        OuterTestClass outerObj = new OuterTestClass("outerValue1", 100, innerObj);

        Serialization feature = JsonFeature.serialization().setWriteNullValue(false);
        String json = JsonTools.toJsonString(outerObj, feature);

        // 断言生成的JSON不包含null值的键值对
        Assert.assertTrue(json.contains("\"stringField\":\"outerValue1\""));
        Assert.assertTrue(json.contains("\"innerField\":{"));
        Assert.assertTrue(json.contains("\"booleanField\":true"));
        Assert.assertFalse(json.contains("\"doubleField\":null"));
        Assert.assertTrue(json.contains("\"arrayField\":["));
        Assert.assertTrue(json.contains("\"intField\":100"));
    }

}