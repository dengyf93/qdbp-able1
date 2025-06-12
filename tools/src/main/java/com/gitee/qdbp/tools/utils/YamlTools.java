package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.map.walk.MapWalker;
import com.gitee.qdbp.able.model.entry.EachEntry;
import com.gitee.qdbp.able.result.ResultCode;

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
        return toYamlString(object, false);
    }

    /**
     * 将Java对象转换为Yaml字符串
     *
     * @param object Java对象
     * @param allowJson 文本较短时是否允许使用json格式输出
     * @return 字符串
     */
    public static String toYamlString(Object object, boolean allowJson) {
        if (object == null) {
            return null;
        } else {
            Yaml yaml = createDumpYaml(allowJson);
            return yaml.dump(object);
        }
    }

    /** 将Yaml字符串解析为Map对象 **/
    public static Map<String, Object> parseAsMap(String string) {
        Map<String, Object> map = doParseAsMap(string);
        // explicit type argument string on jdk7
        return map != null ? map : new LinkedHashMap<String, Object>();
    }

    private static Map<String, Object> doParseAsMap(String string) {
        if (string == null) {
            return null;
        }
        Yaml yaml = createLoadYaml();
        Object result = yaml.load(string);
        if (result == null) {
            return null;
        } else if (result instanceof Map) {
            Map<String, Object> map = MapTools.toJsonMap((Map<?, ?>) result);
            normalizeMap(map);
            return map;
        } else {
            String msg = "Expected format is map yaml, actual result type is {}: {}";
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR)
                    .setDetails(msg, result.getClass().getSimpleName(), string);
        }
    }

    /** 将Yaml字符串解析为Map数组 **/
    public static List<Map<String, Object>> parseAsMaps(String string) {
        List<Map<String, Object>> maps = doParseAsMaps(string);
        // explicit type argument string on jdk7
        return maps != null ? maps : new ArrayList<Map<String, Object>>();
    }

    private static List<Map<String, Object>> doParseAsMaps(String string) {
        if (string == null) {
            return null;
        }
        Yaml yaml = createLoadYaml();
        Object object = yaml.load(string);

        if (object == null) {
            return null;
        } else if (object instanceof Map) {
            Map<String, Object> map = MapTools.toJsonMap((Map<?, ?>) object);
            normalizeMap(map);
            List<Map<String, Object>> list = new ArrayList<>();
            list.add(map);
            return list;
        } else {
            List<Object> list = ConvertTools.parseList(object);
            List<Map<String, Object>> maps = MapTools.toJsonMaps(list);
            normalizeMaps(maps);
            return maps;
        }
    }

    private static <T> T doParseObject(Object object, Class<T> clazz, String description) {
        if (object == null) {
            return null;
        } else if (clazz.isInstance(object)) {
            return clazz.cast(object);
        } else if (object instanceof Map) {
            Map<String, Object> map = MapTools.toJsonMap((Map<?,?>) object);
            normalizeMap(map);
            return JsonTools.mapToBean(map, clazz);
        } else {
            String msg = "Expected format is {}, actual result type is {}: {}";
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR)
                    .setDetails(msg, clazz.getSimpleName(), object.getClass().getSimpleName(), description);
        }
    }

    /** 将Yaml字符串解析为Java对象 **/
    public static <T> T parseAsObject(String string, Class<T> clazz) {
        if (string == null) {
            return null;
        }
        Yaml yaml = createLoadYaml();
        Object result = yaml.load(string);
        return doParseObject(result, clazz, string);
    }

    /** 将Yaml字符串解析为Java对象列表 **/
    public static <T> List<T> parseAsObjects(String string, Class<T> clazz) {
        if (string == null) {
            return new ArrayList<>();
        }
        Yaml yaml = createLoadYaml();
        Object result = yaml.load(string);
        if (result == null) {
            return new ArrayList<>();
        } else if (clazz.isInstance(result)) {
            List<T> list = new ArrayList<>();
            list.add(clazz.cast(result));
            return list;
        } else {
            List<Object> list = ConvertTools.parseList(result);
            List<T> results = new ArrayList<>();
            for (Object item : list) {
                results.add(doParseObject(item, clazz, string));
            }
            return results;
        }
    }

    /**
     * 创建Yaml加载实例
     *
     * @return Yaml实例
     */
    private static Yaml createLoadYaml() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setAllowRecursiveKeys(true);
        // spring boot 是这么设置的
        options.setMaxAliasesForCollections(Integer.MAX_VALUE);
        return new Yaml(new SafeConstructor(options));
    }

    /**
     * 创建Yaml输出实例
     *
     * @param allowJson 文本较短时是否允许使用json格式输出
     * @return Yaml实例
     */
    private static Yaml createDumpYaml(boolean allowJson) {
        DumperOptions options = new DumperOptions();
        if (allowJson) {
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.AUTO);
        } else {
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        }
        return new Yaml(options);
    }

    /**
     * 规范化处理<br>
     * Yaml中的数组有时会解析成以数字序号为key的map, 因此加一个规范化处理<br>
     * { "0": "string1", "1": "string2", "2": "string3" }<br>
     * 处理成: [ "string1", "string2", "string3" ]<br>
     *
     * @param map Map对象
     */
    public static void normalizeMap(Map<String, Object> map) {
        MapTools.each(map, LIST_LIKENESS_CLEANER);
    }

    /**
     * 规范化处理<br>
     * Yaml中的数组有时会解析成以数字序号为key的map, 因此加一个规范化处理<br>
     * { "0": "string1", "1": "string2", "2": "string3" }<br>
     * 处理成: [ "string1", "string2", "string3" ]<br>
     *
     * @param maps Map列表
     */
    public static void normalizeMaps(List<Map<String, Object>> maps) {
        MapTools.each(maps, LIST_LIKENESS_CLEANER);
    }

    /**
     * 规范化成为一个新副本<br>
     * Yaml中的数组有时会解析成以数字序号为key的map, 因此加一个规范化处理<br>
     * { "0": "string1", "1": "string2", "2": "string3" }<br>
     * 处理成: [ "string1", "string2", "string3" ]<br>
     *
     * @param map Map对象
     * @return 返回Map对象的副本
     */
    public static Map<String, Object> normalizeAsCopy(Map<String, Object> map) {
        Map<String, Object> newer = ConvertTools.deepCopyObject(map);
        MapTools.each(newer, LIST_LIKENESS_CLEANER);
        return newer;
    }

    /**
     * 规范化成为一个新副本<br>
     * Yaml中的数组有时会解析成以数字序号为key的map, 因此加一个规范化处理<br>
     * { "0": "string1", "1": "string2", "2": "string3" }<br>
     * 处理成: [ "string1", "string2", "string3" ]<br>
     *
     * @param maps Map列表
     * @return 返回Map列表的副本
     */
    public static List<Map<String, Object>> normalizeAsCopy(List<Map<String, Object>> maps) {
        List<Map<String, Object>> newer = ConvertTools.deepCopyObject(maps);
        MapTools.each(newer, LIST_LIKENESS_CLEANER);
        return newer;
    }

    /**
     * 将对象解析为列表<br>
     * 如果是以连续数字序号为key的map, 将返回map.values()
     *
     * @param object 待解析的对象
     * @return 解析后的列表, 如果object=null将返回空列表
     * @since 5.6.230618
     */
    public static List<Object> parseList(Object object) {
        if (object instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) object;
            if (isListLikeness(map)) {
                return new ArrayList<>(map.values());
            }
        }
        return ConvertTools.parseList(object);
    }

    // 所有key是从0开始的连续整数, 就判定为类似数组
    // Yaml的数组有时会解析成以key为序号的map, 因此加一个特殊处理
    private static boolean isListLikeness(Map<?, ?> map) {
        if (map.isEmpty() || !(map instanceof LinkedHashMap)) {
            return false;
        }
        int index = 0;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            if (key instanceof Integer) {
                if (key.equals(index++)) {
                    continue;
                }
            } else if (key instanceof String && StringTools.isDigit((String) key)) {
                if (Integer.parseInt((String) key) == index++) {
                    continue;
                }
            }
            return false;
        }
        // 所有key是从0开始的连续整数
        return true;
    }

    private static final ListLikenessCleaner LIST_LIKENESS_CLEANER = new ListLikenessCleaner();

    /** Yaml的数组有时会解析成以key为序号的map, 因此加一个特殊处理 **/
    private static class ListLikenessCleaner implements MapWalker.EachInterceptor {
        @Override
        public void intercept(EachEntry entry) {
            if (entry.getValue() instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) entry.getValue();
                if (isListLikeness(map)) {
                    ArrayList<?> list = new ArrayList<>((map).values());
                    entry.setValue(list);
                }
            }
        }
    }
}
