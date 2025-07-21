package com.gitee.qdbp.able.map.build;


import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.codec.Base64Tools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.VerifyTools;
import com.gitee.qdbp.tools.utils.YamlTools;

/**
 * Map构建测试
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Test
public class MapBuildTest {

    @Test
    public void testArray() {
        Map<String, String> address = MapTools.create("province", "安徽", "city", "合肥");
        Map<String, Object> source = MapTools.create("name", "jack", "address", Collections.singletonList(address));

        Map<String, Object> template = new LinkedHashMap<>();
        template.put("province", "${address[0].province}");
        template.put("city", "${address[0].city}");

        Map<String, Object> target = MapTools.building(source, template);
        System.out.println("target: " + JsonTools.toLogString(target));
    }

    @Test
    public void testSimple() {
        Date now = new Date();
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("currTime", now);
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("entityMaps", MapTools.create("platDate", "${../currTime} -> @format(yyyy-MM-dd)"));
        config.put("userVars", MapTools.create("timestamp", "${../currTime} -> @format(yyyyMMddHHmmssSSS)"));
        Map<String, Object> target = MapTools.building(source, config);
        System.out.println("config: " + JsonTools.toLogString(config));
        System.out.println("source: " + JsonTools.toLogString(source));
        System.out.println("target: " + JsonTools.toLogString(target));

        Assert.assertEquals(MapTools.getString(target, "entityMaps.platDate"), DateTools.toDateString(now));
        Assert.assertEquals(MapTools.getString(target, "userVars.timestamp"), DateTools.toNormativeString(now, true));
    }

    @Test
    public void testData1MapBuild() throws IOException {
        Map<String, Object> config = readFileContent("MapBuildTest1.config.yml", "entityMaps");
        System.out.println("config: " + JsonTools.toLogString(config));
        Map<String, Object> source = readFileContent("MapBuildTest1.source.json", null);
        System.out.println("source: " + JsonTools.toLogString(source));
        Map<String, Object> target = readFileContent("MapBuildTest1.target.json", null);
        System.out.println("target: " + JsonTools.toLogString(target));

        Map<String, Object> result = MapTools.building(source, "body", config);
        System.out.println("result: " + JsonTools.toLogString(result));

        AssertTools.assertDeepEquals(result, target);
    }

    @Test
    public void testData2ByModeA() throws IOException {
        Map<String, Object> config = readFileContent("MapBuildTest2.A.config.yml", "entityMaps");
        System.out.println("config: " + JsonTools.toLogString(config));
        Map<String, Object> source = readFileContent("MapBuildTest1.source.json", null);
        System.out.println("source: " + JsonTools.toLogString(source));
        Map<String, Object> target = readFileContent("MapBuildTest1.target.json", null);
        System.out.println("target: " + JsonTools.toLogString(target));
        Map<String, Object> result = MapTools.building(source, "body", config);
        System.out.println("result: " + JsonTools.toLogString(result));
        AssertTools.assertDeepEquals(result, target);
    }

    @Test
    public void testData2ByModeB() throws IOException {
        Map<String, Object> config = readFileContent("MapBuildTest2.B.config.yml", "entityMaps");
        System.out.println("config: " + JsonTools.toLogString(config));
        Map<String, Object> source = readFileContent("MapBuildTest1.source.json", null);
        System.out.println("source: " + JsonTools.toLogString(source));
        Map<String, Object> target = readFileContent("MapBuildTest1.target.json", null);
        System.out.println("target: " + JsonTools.toLogString(target));
        Map<String, Object> result = MapTools.building(source, "body", config);
        System.out.println("result: " + JsonTools.toLogString(result));
        AssertTools.assertDeepEquals(result, target);
    }

    @Test
    public void testOutputToJsonString() throws IOException {
        Map<String, Object> config = readFileContent("MapBuildTest1.config.yml", "entityMaps");
        Map<String, Object> address = MapTools.getSubMap(config, "addresses");
        address.put("output", "-> @toJsonString()");
        System.out.println("config: " + JsonTools.toLogString(config));
        Map<String, Object> source = readFileContent("MapBuildTest1.source.json", null);
        System.out.println("source: " + JsonTools.toLogString(source));
        Map<String, Object> target = readFileContent("MapBuildTest1.target.json", null);
        System.out.println("target: " + JsonTools.toLogString(target));
        Map<String, Object> result = MapTools.building(source, "body", config);
        System.out.println("result: " + JsonTools.toLogString(result));
        String addressJson = MapTools.getString(result, "addresses");
        List<Map<String, Object>> addressResult = JsonTools.parseAsMaps(addressJson);
        List<Map<String, Object>> addressTarget = MapTools.getSubMaps(target, "addresses");
        AssertTools.assertDeepEquals(addressResult, addressTarget);
    }

    @Test
    public void testOutputToBase64String() throws IOException {
        Map<String, Object> config = readFileContent("MapBuildTest1.config.yml", "entityMaps");
        Map<String, Object> address = MapTools.getSubMap(config, "addresses");
        address.put("output", "-> @toJsonString() -> @toBase64String()");
        System.out.println("config: " + JsonTools.toLogString(config));
        Map<String, Object> source = readFileContent("MapBuildTest1.source.json", null);
        System.out.println("source: " + JsonTools.toLogString(source));
        Map<String, Object> target = readFileContent("MapBuildTest1.target.json", null);
        System.out.println("target: " + JsonTools.toLogString(target));
        Map<String, Object> result = MapTools.building(source, "body", config);
        System.out.println("result: " + JsonTools.toLogString(result));
        String addressBase64 = MapTools.getString(result, "addresses");
        byte[] addressBytes = Base64Tools.decode(addressBase64);
        String addressJson = new String(addressBytes, StandardCharsets.UTF_8);
        List<Map<String, Object>> addressResult = JsonTools.parseAsMaps(addressJson);
        List<Map<String, Object>> addressTarget = MapTools.getSubMaps(target, "addresses");
        AssertTools.assertDeepEquals(addressResult, addressTarget);
    }

    private static Map<String, Object> readFileContent(String filePath, String rootKey) throws IOException {
        URL url = PathTools.findClassResource(MapBuildTest.class, filePath);
        String string = PathTools.downloadString(url);
        Map<String,Object> maps;
        if (VerifyTools.isJsonObjectString(string)) {
            maps = JsonTools.parseAsMap(string);
        } else {
            maps = YamlTools.parseAsMap(string);
        }
        return rootKey == null ? maps : MapTools.getSubMap(maps, rootKey);
    }
}
