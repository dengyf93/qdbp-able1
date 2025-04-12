package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.XmlTools.XmlToJsonOptions;

@Test
public class XmlToolsTest {

    @Test
    public void testLogbackToJson() throws IOException {
        URL url = PathTools.findResource("logback.xml");
        String xml = PathTools.downloadString(url);
        Map<String, Object> json = XmlTools.xmlToJson(xml);
        System.out.println(JsonTools.toLogString(json));
    }

    @Test
    public void testXmlToJson() throws IOException {
        URL url = PathTools.findClassResource(XmlToolsTest.class, "XmlToolsTest.yml");
        String yml = PathTools.downloadString(url);
        Map<String, Object> data = YamlTools.parseAsMap(yml);
        List<Map<String, Object>> testcases = MapTools.getSubMaps(data, "testcase");
        XmlToJsonOptions defaultsOptions = XmlToJsonOptions.defaults();
        XmlToJsonOptions recommendOptions = XmlToJsonOptions.recommend();
        XmlToJsonOptions conservativeOptions = XmlToJsonOptions.conservative();
        // 使用单引号, 输出Map中的null值
        JsonFeature.Serialization feature = new JsonFeature.Serialization()
                .setQuoteFieldNames(false).setUseSingleQuotes(true).setWriteMapNullValue(true);
        System.out.println("=========================================");
        for (Map<String, Object> testcase : testcases) {
            String xml = MapTools.getString(testcase, "xml");
            if (xml == null) {
                continue;
            }
            System.out.println(xml);
            System.out.println("-- defaults ------------------------------");
            Map<String, Object> defaultsExpected = MapTools.getSubMap(testcase, "defaults");
            Map<String, Object> defaultsActual = XmlTools.xmlToJson(xml, defaultsOptions);
            System.out.println("Expected -> " + JsonTools.toJsonString(defaultsExpected, feature));
            System.out.println("Actual   -> " + JsonTools.toJsonString(defaultsActual, feature));
            AssertTools.assertDeepEquals(defaultsActual, defaultsExpected);
            System.out.println("-- recommend ------------------------------");
            Map<String, Object> recommendExpected = MapTools.getSubMap(testcase, "recommend||defaults");
            Map<String, Object> recommendActual = XmlTools.xmlToJson(xml, recommendOptions);
            System.out.println("Expected -> " + JsonTools.toJsonString(recommendExpected, feature));
            System.out.println("Actual   -> " + JsonTools.toJsonString(recommendActual, feature));
            AssertTools.assertDeepEquals(recommendActual, recommendExpected);
            System.out.println("-- conservative ------------------------------");
            Map<String, Object> conservativeExpected = MapTools.getSubMap(testcase, "conservative||defaults");
            Map<String, Object> conservativeActual = XmlTools.xmlToJson(xml, conservativeOptions);
            System.out.println("Expected -> " + JsonTools.toJsonString(conservativeExpected, feature));
            System.out.println("Actual   -> " + JsonTools.toJsonString(conservativeActual, feature));
            AssertTools.assertDeepEquals(conservativeActual, conservativeExpected);
            System.out.println("=========================================");
        }
    }
}
