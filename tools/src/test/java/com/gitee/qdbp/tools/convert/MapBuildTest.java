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
    public void testMapBuild() throws IOException {
        Map<String, Object> config = readFileContent("Test1.config.yml");
        Map<String, Object> source = readFileContent("Test1.source.json");
        Map<String, Object> target = readFileContent("Test1.target.json");

        Map<String, Object> template = MapTools.getSubMap(config, "entityMaps");
        Map<String, Object> result = MapTools.building(source, "body", template);
        System.out.println(JsonTools.toJsonString(result));

        AssertTools.assertDeepEquals(result, target);
    }

    private static Map<String, Object> readFileContent(String filePath) throws IOException {
        URL url = PathTools.findClassResource(MapBuildTest.class, filePath);
        String string = PathTools.downloadString(url);
        if (VerifyTools.isJsonObjectString(string)) {
            return JsonTools.parseAsMap(string);
        } else {
            return YamlTools.parseAsMap(string);
        }
    }
}
