package com.gitee.qdbp.json.test;

import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.json.JsonFeature.Serialization;
import com.gitee.qdbp.tools.utils.JsonTools;

public class WriteNullListAsEmptyTest {
    
    // 定义内部类
    static class TestClass {
        String field1;
        List<String> field2;
        
        public TestClass(String field1, List<String> field2) {
            this.field1 = field1;
            this.field2 = field2;
        }
    }

    public void testEnabled() {
        // 创建包含 null 列表的对象
        TestClass obj = new TestClass("value1", null);
        
        // 开启 WriteNullListAsEmpty 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullListAsEmpty(true);
        String json = JsonTools.toJsonString(obj, feature);
        
        // 断言生成的 JSON 字符串中 null 列表被序列化为空列表
        Assert.assertTrue(json.contains("\"field1\":\"value1\""));
        Assert.assertTrue(json.contains("\"field2\":[]"));
    }
    
    public void testDisabled() {
        // 创建包含 null 列表的对象
        TestClass obj = new TestClass("value1", null);
        
        // 不开启 WriteNullListAsEmpty 特性进行 JSON 序列化
        Serialization feature = JsonFeature.serialization().setWriteNullListAsEmpty(false);
        String json = JsonTools.toJsonString(obj, feature);
        
        // 断言生成的 JSON 字符串中 null 列表被序列化为 null
        Assert.assertTrue(json.contains("\"field1\":\"value1\""));
        Assert.assertTrue(json.contains("\"field2\":null"));
    }
}