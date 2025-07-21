package com.gitee.qdbp.able.map.build;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.LinkedListMap;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.able.map.walk.MapWalker.EachInterceptor;
import com.gitee.qdbp.able.model.entry.EachEntry;
import com.gitee.qdbp.tools.compare.CompareTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;
import com.gitee.qdbp.able.map.build.MapBuildOperator.ParseFieldResult;

/**
 * Map构建工具实例 (负责结构迭代下潜推进, 调用MapBuildOperator完成取值和转换)
 *
 * @author zhaohuihua
 * @version 20220912
 */
class MapBuildInstance implements MapBuilder {

    private static final String ELSE_FIELD = "else";
    private static final String THIS_FIELD = "this";
    private static final String OUTPUT_FIELD = "output";
    private static final String ORDER_BY_FIELD = "orderBy";

    private final BuildRegistry registry;

    public MapBuildInstance(BuildRegistry registry) {
        this.registry = registry;
    }

    @Override
    public BuildRegistry registry() {
        return registry;
    }

    @Override
    public MapBuildInstance copy() {
        return new MapBuildInstance(registry.copy());
    }

    @Override
    public Map<String, Object> building(Map<String, Object> source, String dataField,
            Map<String, Object> template, BuildOptions options) {
        Map<String, Object> root = new LinkedHashMap<>(source);
        if (VerifyTools.isNotBlank(dataField)) {
            root = MapTools.getSubMap(root, dataField);
        }
        if (!root.containsKey("$")) {
            root.put("$", source);
        }
        options = registry.getBuildOptionFinder().findBuildOptions(template, options);
        MapBuildOperator context = new MapBuildOperator(root, registry, options);
        // 判断有没有this字段
        String thisFieldName = getUnwrapFieldExpression(template, THIS_FIELD, null);
        if (VerifyTools.isBlank(thisFieldName)) {
            // 没有this字段, 直接处理
            Map<String, Object> result = doBuildMapByTemplate(context, template);
            // 处理批量查询取值
            doHandleBatchDelayResolver(result, context);
            return result;
        }
        // 有this字段, 先取this字段指向的字段值
        FieldResult field = context.findFieldValue(THIS_FIELD, thisFieldName, BuildOptions.MODE_B);
        if (field.getFieldValue() == null) {
            // this字段指向的字段值为空, 返回null
            return null;
        }
        // 处理this字段指向的对象
        if (VerifyTools.isPlainObject(field.getFieldValue())) {
            // this字段指向对象是PlainObject
            Map<String, Object> result = doBuildItemValueToMap(context, field, template);
            // 处理批量查询取值
            doHandleBatchDelayResolver(result, context);
            return result;
        } else if (VerifyTools.isCollection(field.getFieldValue())) {
            // this字段指向对象是Collection
            List<Map<String, Object>> maps = doBuildItemValueToMaps(context, field, template);
            LinkedListMap result = new LinkedListMap(maps);
            // 处理批量查询取值
            doHandleBatchDelayResolver(result, context);
            return result;
        } else {
            // this字段指向对象是primitive对象, 无法转换为Map, 返回null
            return null;
        }
    }

    /** 处理批量查询取值 **/
    private void doHandleBatchDelayResolver(Map<String, Object> result, MapBuildOperator context) {
        // 批量查询
        context.batchContainer.resolveFieldValues();
        // 处理批量规则的后续规则
        MapTools.each(result, new EachInterceptor() {
            public void intercept(EachEntry entry) {
                Object value = entry.getValue();
                if (value instanceof DelayResolver) {
                    DelayResolver delay = (DelayResolver) value;
                    entry.setValue(delay.resolveFieldValue());
                }
            }
        });
    }

    /** 将字段值转换为Map对象 **/
    private static Map<String, Object> doBuildItemValueToMap(MapBuildOperator operator, FieldResult item,
            Map<String, Object> template) {
        Map<String, Object> current = objectToMap(item.getFieldValue());
        BuildOptions options = operator.findBuildOptions(template);
        MapBuildOperator next = operator.next(item.getTargetField(), current, options);
        return doBuildMapByTemplate(next, template);
    }

    /** 将字段值转换为Map数组 **/
    private static List<Map<String, Object>> doBuildItemValueToMaps(MapBuildOperator operator, FieldResult item,
            Map<String, Object> template) {
        BuildOptions options = operator.findBuildOptions(template);
        List<?> list = ConvertTools.parseList(item.getFieldValue());
        List<Map<String, Object>> result = new ArrayList<>();
        int total = list.size();
        for (int i = 0; i < total; i++) {
            Object object = list.get(i);
            String fieldPath = item.getTargetField() + "[" + i + "]";
            if (VerifyTools.isPlainObject(object)) {
                Map<String, Object> childSource = objectToMap(object);
                EachState state = new EachState(i, total);
                MapBuildOperator next = operator.next(fieldPath, childSource, state, options);
                result.add(doBuildMapByTemplate(next, template));
            } else {
                result.add(null);
            }
        }
        return result;
    }

    /** 将字段值[item.getFieldValue()]转换为Object数组 **/
    private static List<Object> doBuildItemValueToObjects(MapBuildOperator operator, FieldResult item,
            Map<String, Object> template) {
        BuildOptions options = operator.findBuildOptions(template);
        List<?> list = ConvertTools.parseList(item.getFieldValue());
        List<Object> result = new ArrayList<>();
        int total = list.size();
        for (int i = 0; i < total; i++) {
            Object object = list.get(i);
            String fieldPath = item.getTargetField() + "[" + i + "]";
            if (VerifyTools.isPlainObject(object)) {
                Map<String, Object> childSource = objectToMap(object);
                EachState state = new EachState(i, total);
                MapBuildOperator nextContext = operator.next(fieldPath, childSource, state, options);
                result.add(doBuildMapByTemplate(nextContext, template));
            } else {
                result.add(object);
            }
        }
        return result;
    }

    /** 将context.current根据模板转换为Map对象 **/
    private static Map<String, Object> doBuildMapByTemplate(MapBuildOperator context, Map<String, Object> template) {
        if (VerifyTools.isBlank(template)) {
            return context.current;
        }
        BuildOptions options = context.realBuildOptions();
        Map<String, Object> result = new LinkedHashMap<>();
        // 记录哪些字段已消耗, fillElse时跳过这些字段
        Map<String, ?> consumed = new HashMap<>();
        for (Map.Entry<String, Object> entry : template.entrySet()) {
            // cashBalance: cashBalanceAmount -> @nvl(0) -> @rate(1000) -> @append(万元)
            // 模板中, 左侧的cashBalance是configField(配置字段名), 右侧整串是configValue(配置内容)
            // 右侧的cashBalanceAmount是targetField(待查找的目标字段名)
            String configField = entry.getKey();
            String optionField = VerifyTools.nvl(options.getOptionField(), MapBuilder.OPTION_FIELD);
            if (StringTools.isExists(configField, ELSE_FIELD, THIS_FIELD, optionField)) {
                continue;
            }
            consumed.put(configField, null);
            if (entry.getValue() instanceof String) {
                // 解析普通字段
                String configValue = (String) entry.getValue();
                FieldResult item = context.parseFieldValue(configField, configValue, null);
                result.put(configField, item.getFieldValue());
                consumed.put(item.getConsumedName(), null);
            } else if (entry.getValue() instanceof Map) {
                // 解析Map类型的字段
                Map<String, Object> childTemplate = MapTools.toJsonMap((Map<?, ?>) entry.getValue());
                // 复制模板 (doResolveTemplateOptions方法会修改模板内容,移除options的部分)
                childTemplate = ConvertTools.deepCopyObject(childTemplate);
                Map<String, Object> childOptions = doResolveTemplateOptions(childTemplate);
                String thisFieldName = getUnwrapFieldExpression(childOptions, THIS_FIELD, null);

                FieldResult field;
                BuildOptions modeB = options.copy().setMode(FieldMode.B);
                if (VerifyTools.isNotBlank(thisFieldName)) {
                    field = context.parseFieldValue(THIS_FIELD, thisFieldName, modeB);
                    // 如果根据configField未找到值, 就应该返回null
                    // 如果想要取不到值就置空, 即使结构字段与取值字段一致也要配置this
                } else {
                    field = context.parseFieldValue(configField, configField, modeB);
                    // 如果根据configField未找到值, 则置为空map, 以便将模板中的字段往空map中赋值
                    // 因为这个节点可能只是结构而不是取值
                    if (field.getFieldValue() == null) {
                        field.setFieldValue(new LinkedHashMap<>());
                    }
                }
                // 目标值只支持Map或List<Map>
                if (VerifyTools.isPlainObject(field.getFieldValue())) {
                    // fieldValue是PlainObject, 将字段值转换为Map对象
                    Map<String, Object> foundValue = doBuildItemValueToMap(context, field, childTemplate);
                    Object outputValue = doConvertOutputValue(context, foundValue, childOptions);
                    result.put(configField, outputValue);
                    consumed.put(field.getConsumedName(), null);
                } else if (VerifyTools.isCollection(field.getFieldValue())) {
                    // fieldValue是Collection, 将字段值转换为Map数组
                    List<Object> foundValue = doBuildItemValueToObjects(context, field, childTemplate);
                    Object outputValue = doConvertOutputValues(context, foundValue, childOptions);
                    result.put(configField, outputValue);
                    consumed.put(field.getConsumedName(), null);
                } else {
                    result.put(configField, field.getFieldValue());
                }
            } else {
                result.put(configField, entry.getValue());
            }
        }
        // 要不要填充其他字段(默认为false)
        if (needFillMapElseValues(template, options)) {
            for (Map.Entry<String, Object> entry : context.current.entrySet()) {
                String fieldName = entry.getKey();
                if (StringTools.isExists(fieldName, "i", "$")) {
                    continue;
                }
                if (!result.containsKey(fieldName) && !consumed.containsKey(fieldName)) {
                    result.put(fieldName, entry.getValue());
                }
            }
        }
        return result;
    }

    /** 从模板中获取转换选项 **/
    // this:
    // orderBy: level asc
    // output: -> @toJsonString()
    private static Map<String, Object> doResolveTemplateOptions(Map<String, Object> template) {
        Map<String, Object> options = new LinkedHashMap<>();
        if (template.containsKey(THIS_FIELD)) {
            options.put(THIS_FIELD, template.remove(THIS_FIELD));
        }
        { // 解析output选项
            String flag = "$" + OUTPUT_FIELD + "$";
            String key = template.containsKey(flag) ? flag : OUTPUT_FIELD;
            String prefix = "->";
            String value = MapTools.getString(template, key);
            if (value != null && value.startsWith(prefix)) {
                template.remove(key);
                options.put(OUTPUT_FIELD, value);
            }
        }
        { // 解析orderBy选项
            String flag = "$" + ORDER_BY_FIELD + "$";
            String key = template.containsKey(flag) ? flag : ORDER_BY_FIELD;
            String value = MapTools.getString(template, key);
            if (value != null) {
                template.remove(key);
                options.put(ORDER_BY_FIELD, value);
            }
        }
        return options;
    }

    /** 根据配置的输出选项转换数据 **/
    // output: -> @toJsonString()
    private static Object doConvertOutputValue(MapBuildOperator operator, Object data, Map<String, Object> options) {
        String output = MapTools.getString(options, OUTPUT_FIELD);
        if (VerifyTools.isBlank(output)) {
            return data;
        }
        String field = "value";
        String expression = "${" + field + "} " + output;
        Map<String, Object> current = MapTools.create(field, data);
        MapBuildOperator next = operator.next(operator.parentPath, current);
        ParseFieldResult result = next.parseFieldValue(field, expression, BuildOptions.MODE_A);
        return result.getFieldValue();
    }

    /** 根据配置的输出选项转换数据 **/
    // orderBy: level asc
    // output: -> @toJsonString()
    private static Object doConvertOutputValues(MapBuildOperator operator, List<Object> objects, Map<String, Object> options) {
        List<?> list = objects;
        String orderBy = MapTools.getString(options, ORDER_BY_FIELD);
        if (VerifyTools.isNotBlank(orderBy) && VerifyTools.isNotBlank(objects)) {
            // 数组排序
            list = doSortObjects(objects, orderBy);
        }
        return doConvertOutputValue(operator, list, options);
    }

    /** 数组排序 **/
    private static List<?> doSortObjects(List<Object> objects, String orderBy) {
        boolean isAllMaps = true;
        boolean isAllNulls = true;
        List<Map<String, Object>> maps = new ArrayList<>();
        for (Object object : objects) {
            if (object == null) {
                maps.add(null);
                continue;
            }
            isAllNulls = false;
            if (object instanceof Map) {
                maps.add(MapTools.toJsonMap((Map<?, ?>) object));
                continue;
            }
            isAllMaps = false;
        }
        if (isAllNulls || !isAllMaps) {
            // 全是null无需排序, 或不全是Map无法排序
            return objects;
        }
        Orderings orderings = Orderings.of(orderBy);
        CompareTools.sort(maps, orderings);
        return maps;
    }

    private static boolean needFillMapElseValues(Map<String, Object> template, BuildOptions options) {
        if (template.get(ELSE_FIELD) != null) {
            return MapTools.getValue(template, ELSE_FIELD, false, boolean.class);
        } else if (options.getFillElse() != null) {
            return options.getFillElse();
        } else {
            return countRealMapKeys(template, options) == 0;
        }
    }

    private static int countRealMapKeys(Map<String, Object> template, BuildOptions options) {
        List<String> keys = new ArrayList<>();
        String optionField = VerifyTools.nvl(options.getOptionField(), MapBuilder.OPTION_FIELD);
        for (String key : template.keySet()) {
            if (StringTools.isNotExists(key, ELSE_FIELD, THIS_FIELD, optionField)) {
                keys.add(key);
            }
        }
        return keys.size();
    }

    private static String getUnwrapFieldExpression(Map<String, Object> map, String key, String defaultValue) {
        if (map == null || map.isEmpty()) {
            return defaultValue;
        }
        String value = MapTools.getString(map, key);
        if (VerifyTools.isBlank(value)) {
            return defaultValue;
        }
        String expression = RuleTools.unwrapFieldExpression(value);
        return expression != null ? expression : value;
    }

    private static Map<String, Object> objectToMap(Object object) {
        if (object instanceof Map) {
            return MapTools.toJsonMap((Map<?, ?>) object);
        } else {
            return JsonTools.beanToMap(object);
        }
    }
}