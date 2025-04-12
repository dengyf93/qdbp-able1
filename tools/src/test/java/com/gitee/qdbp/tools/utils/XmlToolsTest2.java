package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.testng.annotations.Test;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.XmlTools.XmlToJsonOptions;

@Test
public class XmlToolsTest2 {

    @Test
    public void testXmlToJson() throws IOException {
        URL xmlUrl = PathTools.findClassResource(XmlToolsTest2.class, "XmlToolsTest2.xml");
        String xmlString = PathTools.downloadString(xmlUrl);
        URL jsonUrl = PathTools.findClassResource(XmlToolsTest2.class, "XmlToolsTest2.json");
        String jsonString = PathTools.downloadString(jsonUrl);
        XmlToJsonOptions recommendOptions = XmlToJsonOptions.recommend()
                // data节点使用attrName对应的值作为字段名
                .setFieldUseAttrValue("data", "name");
        // 使用单引号, 输出Map中的null值
        JsonFeature.Serialization feature = new JsonFeature.Serialization()
                .setQuoteFieldNames(false).setUseSingleQuotes(true)
                .setWriteMapNullValue(true).setPrettyFormat(true);
        System.out.println("=========================================");
        System.out.println(xmlString);
        System.out.println("-- result ------------------------------");
        Map<String, Object> recommendExpected = JsonTools.parseAsMap(jsonString);
        Map<String, Object> recommendActual = XmlTools.xmlToJson(xmlString, recommendOptions);
        System.out.println("Expected -> " + JsonTools.toJsonString(recommendExpected, feature));
        System.out.println("Actual   -> " + JsonTools.toJsonString(recommendActual, feature));
        AssertTools.assertDeepEquals(recommendActual, recommendExpected);
        System.out.println("=========================================");
    }
}
