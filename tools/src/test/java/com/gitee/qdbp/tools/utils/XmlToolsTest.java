package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.XmlTools.XmlToJsonOptions;

@Test
public class XmlToolsTest {

    @Test
    public void testXmlToJson0() throws IOException {
        URL url = PathTools.findResource("logback.xml");
        String xml = PathTools.downloadString(url);
        Map<String, Object> json = XmlTools.xmlToJson(xml);
        System.out.println(JsonTools.toLogString(json));
    }

    @Test
    public void testXmlToJson1() {
        String xml = "<parent> <aa>1</aa><aa>2</aa> <bb>3</bb> <aa>4</aa> <bb>5</bb> <aa>6</aa> </parent>";
        String json = "{parent:{aa:['1','2'],bb:'3',aa$2:'4',bb$2:'5',aa$3:'6'}}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson2() {
        String xml = "<parent> 111 <aa>2</aa> 333 <bb>4</bb> 555 <bb>6</bb> <bb>7</bb> </parent>";
        String json = "{parent:{$text:'111',aa:'2',$text$2:'333',bb:'4',$text$3:'555',bb$2:['6','7']}}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson3() {
        // <node>111</node> --> { node:111 } 
        String xml = "<node>111</node>";
        String json = "{node:'111'}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson4() {
        // <node /> --> { node:null }  
        String xml = "<node />";
        String json = "{node:null}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson5() {
        // <node></node> --> { node:null }  
        String xml = "<node></node>";
        String json = "{node:null}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson6() {
        // <node x="111" y="222">333</node> --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } } 
        String xml = "<node x='111' y='222'>333</node>";
        String json = "{node:{x:'111',y:'222',$text:'333'}}";
        testXmlToJson(xml, json);
    }

    @Test
    public void testXmlToJson7() {
        // <node x="111" y="222">333</node> --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } } 
        String xml = "<node x='111' y='222'>333</node>";
        String json = "{node:{$attrs:{x:'111',y:'222'},$text:'333'}}";
        XmlToJsonOptions options = new XmlToJsonOptions();
        options.setUseAttrContainer(true);
        testXmlToJson(xml, json, options);
    }

    @Test
    public void testXmlToJson8() {
        String xml = "<parent> <array> <aa>1</aa> </array> </parent>";
        String json = "{parent:[{aa:'1'}]}";
        XmlToJsonOptions options = new XmlToJsonOptions();
        options.setUseAttrContainer(true);
        testXmlToJson(xml, json, options);
    }

    @Test
    public void testXmlToJson9() {
        String xml = "<parent> <array> <aa>1</aa><aa>2</aa> <bb>3</bb> <aa>4</aa> <bb>5</bb> <aa>6</aa> </array> </parent>";
        String json = "{parent:[{aa:'1'},{aa:'2'},{bb:'3'},{aa:'4'},{bb:'5'},{aa:'6'}]}";
        XmlToJsonOptions options = new XmlToJsonOptions();
        options.setUseAttrContainer(true);
        testXmlToJson(xml, json, options);
    }

    private void testXmlToJson(String xml, String json) {
        testXmlToJson(xml, json, null);
    }

    private void testXmlToJson(String xml, String json, XmlToJsonOptions options) {
        Object result = XmlTools.xmlToJson(xml, options);
        String actual = JsonTools.toLogString(result,
            // 使用单引号, 输出Map中的null值
            SerializerFeature.UseSingleQuotes, SerializerFeature.WriteMapNullValue);
        System.out.println("--------------------------------");
        System.out.println(xml);
        System.out.println(json);
        System.out.println(actual);
        Assert.assertEquals(actual, json);
    }
}
