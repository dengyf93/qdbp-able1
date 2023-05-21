package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;

/**
 * Yaml工具类
 *
 * @author zhaohuihua
 * @version 20230118
 */
public class YamlTools {

    /** 静态工具类私有构造方法 **/
    private YamlTools() {
    }

    /** 将Java对象转换为Yaml字符串 **/
    public static String toYamlString(Object object) {
        Yaml yaml = createYaml();
        return yaml.dump(object);
    }

    /** 将Yaml字符串解析为Map对象 **/
    public static Map<String, Object> parseAsMap(String string) {
        Yaml yaml = createYaml();
        Object result = yaml.load(string);
        return JsonTools.beanToMap(result, false, false);
    }

    /** 将Yaml字符串解析为Map数组 **/
    public static List<Map<String, Object>> parseAsMaps(String string) {
        Yaml yaml = createYaml();
        Object object = yaml.load(string);
        List<Object> list = ConvertTools.parseList(object);
        return JsonTools.beanToMaps(list, false, false);
    }

    /** 将Yaml字符串解析为Java对象 **/
    public static <T> T parseAsObject(String string, Class<T> clazz) {
        Yaml yaml = createYaml();
        return yaml.loadAs(string, clazz);
    }

    /** 将Yaml字符串解析为Java对象列表 **/
    public static <T> List<T> parseAsObjects(String string, Class<T> clazz) {
        Yaml yaml = createYaml();
        Object object = yaml.load(string);
        List<Object> list = ConvertTools.parseList(object);
        List<T> results = new ArrayList<>();
        for (Object item : list) {
            results.add(JsonTools.convert(item, clazz));
        }
        return results;
    }

    private static Yaml createYaml() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setAllowRecursiveKeys(true);
        // spring boot 是这么设置的
        options.setMaxAliasesForCollections(Integer.MAX_VALUE);
        return new Yaml(options);
    }
}
