package com.gitee.qdbp.tools.convert;


import java.io.IOException;
import java.net.URL;
import java.util.Map;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.AssertTools;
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
