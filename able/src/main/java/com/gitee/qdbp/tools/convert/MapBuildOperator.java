package com.gitee.qdbp.tools.convert;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import com.gitee.qdbp.able.matches.StringReplacer;
import com.gitee.qdbp.able.model.entry.EntryItem;
import com.gitee.qdbp.tools.beans.MapPlus;
import com.gitee.qdbp.tools.convert.MapBuilder.BuildOptions;
import com.gitee.qdbp.tools.convert.MapBuilder.BuildRegistry;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldContext;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldInfo;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldMode;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldPair;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldResolver;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldResult;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldRuleParser;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * Map构建操作类
 *
 * @author zhaohuihua
 * @version 20240909
 */
class MapBuildOperator {

    /** 根节点数据 **/
    protected final Map<String, Object> root;

    /** 上级字段路径 **/
    protected final String parentPath;

    /** 当前节点数据 **/
    protected final Map<String, Object> current;

    /** 实体映射选项 **/
    protected final BuildOptions options;

    /** Map构建参数注册中心 **/
    protected final BuildRegistry registry;

    /** 中间变量 **/
    protected final MapPlus variables;

    /** FieldOptions缓存 **/
    protected final Map<Map<String, Object>, BuildOptions> mapOptionCache;

    /**
     * 构造函数
     *
     * @param root 根节点数据
     * @param options 实体映射选项
     */
    public MapBuildOperator(Map<String, Object> root, BuildOptions options, BuildRegistry registry) {
        this.parentPath = null;
        this.root = root;
        this.current = root;
        this.options = options != null ? options : new MapBuildOptions();
        this.registry = registry != null ? registry : BuildRegistry.defaults;
        this.variables = new MapPlus();
        this.mapOptionCache = new IdentityHashMap<>();
    }

    /**
     * 内部构造函数
     *
     * @param parent 上级上下文
     * @param parentPath 上级字段路径
     * @param current 当前节点数据
     * @param options 实体映射选项
     */
    private MapBuildOperator(MapBuildOperator parent,
            String parentPath, Map<String, Object> current, BuildOptions options) {
        this.root = parent.root;
        this.parentPath = parentPath;
        this.current = current;
        this.options = options;
        this.registry = parent.registry;
        this.variables = parent.variables;
        this.mapOptionCache = parent.mapOptionCache;
    }

    /**
     * 进入下级, 重新构造上下文对象
     *
     * @param parentPath 上级字段路径
     * @param current 当前节点数据
     * @return 新的上下文对象
     */
    public MapBuildOperator next(String parentPath, Map<String, Object> current) {
        return new MapBuildOperator(this, parentPath, current, this.options);
    }

    /**
     * 进入下级, 重新构造上下文对象
     *
     * @param parentPath 上级字段路径
     * @param current 当前节点数据
     * @param options 实体映射选项
     * @return 新的上下文对象
     */
    public MapBuildOperator next(String parentPath, Map<String, Object> current, BuildOptions options) {
        return new MapBuildOperator(this, parentPath, current, options);
    }

    /**
     * 解析字段值
     *
     * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
     * @param configValue 配置内容, 如 ${cashBalance} -> @nvl(0) -> @rate(10000) -> @append(万元)
     * @param options 实体映射选项 (可为空)
     * @return 字段值
     */
    public ParseFieldResult parseFieldValue(String configField, String configValue, BuildOptions options) {
        // cashBalance: ${cashBalance} -> @nvl(0) -> @rate(10000) -> @append(万元)
        FieldInfo fieldInfo = parseFieldInfo(configField, configValue);

        // 使用模式C时, 如果不存在targetField, targetField将作为返回值, 这与@nvl冲突, 因此只要有@nvl转换规则, 就强制使用模式B
        BuildOptions realOptions = options;
        if (resolveFieldMode(options) == FieldMode.C && fieldInfo.containsType("nvl")) {
            realOptions = VerifyTools.nvl(options, this.options).copy().setMode(FieldMode.B);
        }
        ParseFieldResult fieldItem = findFieldValue(configField, fieldInfo.getTargetField(), realOptions);
        if (VerifyTools.isNotBlank(fieldInfo.getConverters())) {
            fieldItem.fieldValue = convertFieldValue(fieldInfo, fieldItem.fieldValue);
        }
        return fieldItem;
    }

    /**
     * 解析字段信息
     *
     * @param configField 配置字段, 模板中冒号左侧的字段名, 用于出错时描述来源
     * @param configValue 配置内容, 模板中冒号右侧的查找目标及转换规则配置<br>
     * 如: ${cashBalance} 或 $.cashBalance 或 ${../cashBalance}<br>
     * 或: ${cashBalance} -> @nvl(0) -> @rate(10000) -> @append(万元)<br>
     * 或: ${cashBalance} -> @append({ separator:' ', field:'termUnit -> @dict(TERM_UNIT)' })<br>
     * @return 字段对象
     */
    private FieldInfo parseFieldInfo(String configField, String configValue) {
        FieldRuleParser parser = registry.getFieldRuleParser();
        return parser.parseFieldInfo(configField, configValue);
    }

    /**
     * 查找字段值
     *
     * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
     * @param targetField 查找目标字段, 模板中冒号右侧的字段路径, 如: cashBalance 或 $.cashBalance 或 ${../cashBalance}
     * @param options 实体映射选项 (可为空)
     * @return 字段值
     */
    public ParseFieldResult findFieldValue(String configField, String targetField, BuildOptions options) {
        if (".".equals(targetField)) {
            return new ParseFieldResult(configField, targetField, null, current);
        }
        if (targetField.startsWith("$.")) {
            return doGetRootValue(configField, targetField, null);
        }

        String expression = RuleTools.unwrapFieldExpression(targetField);
        if (expression != null) {
            String rawString = StringParser.unwrapQuotationMark(expression);
            if (!rawString.equals(expression)) {
                // ${'xxxField'}, 字符串
                return new ParseFieldResult(configField, null, null, rawString);
            } else {
                // ${xxxField}, 按表达式取值, 取不到就返回null
                return doGetFieldValue(configField, expression, null);
            }
        }
        FieldMode mode = resolveFieldMode(options);
        if (mode == FieldMode.A) {
            // 模式A: xxxField就是字符串, ${xxxField}才作为变量名取值
            return new ParseFieldResult(configField, null, null, targetField);
        } else if (mode == FieldMode.B) {
            // 模式B: xxxField作为变量名取值, 如果取不到, 返回null
            return doGetFieldValue(configField, targetField, null);
        } else {
            // 模式C: xxxField先判断是否存在, 如果存在就根据变量名取值, 如果不存在作为字符串返回
            return doGetFieldValue(configField, targetField, targetField);
        }
    }

    /**
     * 获取实体转换模式
     *
     * @param options 指定转换选项, 如果为空, 就取this.options的值
     * @return 实体转换模式
     */
    private FieldMode resolveFieldMode(BuildOptions options) {
        FieldMode mode = options != null ? options.getMode() : this.options.getMode();
        return mode != null ? mode : FieldMode.A;
    }

    /**
     * 获取根节点字段值
     *
     * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
     * @param targetField 查找目标字段, 模板中冒号右侧的字段路径, 如: cashBalance 或 $.cashBalance 或 ${../cashBalance}
     * @param defaultValue 默认值
     * @return 字段值
     */
    private ParseFieldResult doGetRootValue(String configField, String targetField, String defaultValue) {
        String fieldPath = targetField.substring("$.".length());
        Object fieldValue = defaultValue;
        if (MapTools.containsKey(current, fieldPath)) {
            // 绝对路径, 从root取值
            fieldValue = MapTools.getValue(current, fieldPath);
        } else if (MapTools.containsKey(root, targetField)) {
            // 绝对路径, 从current下面的$预置变量取值
            fieldValue = MapTools.getValue(root, targetField);
        }
        return new ParseFieldResult(configField, targetField, null, fieldValue);
    }

    /**
     * 获取字段值
     *
     * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
     * @param targetField 查找目标字段, 模板中冒号右侧的字段路径, 如: cashBalance 或 $.cashBalance 或 ${../cashBalance}
     * @param defaultValue 默认值
     * @return 字段值
     */
    private ParseFieldResult doGetFieldValue(String configField, String targetField, String defaultValue) {
        Map<String, Object> container;
        String fieldPath;
        String realPath;
        String consumedName;
        if (targetField.startsWith("../")) {
            // currentPath=a1.b1.c1, targetField=../b2, realPath=a1.b2
            String currentPath = StringTools.concat('.', parentPath, "current");
            realPath = RuleTools.resolveRelativePath(currentPath, targetField);
            consumedName = null;
            // 转换后变成绝对路径, 从root取值
            fieldPath = "$." + realPath;
            container = root;
        }
        // 如果当前容器中没有, 但顶级容器中有, 就通过绝对路径从顶级容器中取值
        else if (!MapTools.containsKey(current, targetField) && MapTools.containsKey(root, "$." + targetField)) {
            consumedName = null;
            // 转换后变成绝对路径, 从root取值
            realPath = fieldPath = "$." + targetField;
            container = root;
        } else {
            // 相对路径, 从current取值
            container = current;
            if (targetField.startsWith("./")) {
                realPath = consumedName = targetField.substring("./".length());
            } else {
                realPath = consumedName = targetField;
            }
            fieldPath = StringTools.concat('.', parentPath, realPath);
        }
        Object fieldValue = defaultValue;
        if (MapTools.containsKey(container, realPath)) {
            fieldValue = MapTools.getValue(container, realPath);
        } else if (targetField.contains(".")) {
            // 跨越数组深层取值, 例如 a.b 从 { a: [ { b:1 }, { b:2 } ] } 取值为 [ 1, 2 ]
            List<Object> currValues = findDepthArrayValues(current, targetField);
            if (!currValues.isEmpty()) {
                fieldValue = currValues;
                realPath = consumedName = targetField;
                fieldPath = StringTools.concat('.', parentPath, realPath);
            } else {
                List<Object> rootValues = findDepthArrayValues(root, "$." + targetField);
                if (!rootValues.isEmpty()) {
                    fieldValue = rootValues;
                    consumedName = null;
                    // 从root取值, 实际路径为绝对路径
                    // realPath = fieldPath = "$." + targetField;
                    // container = root;
                }
            }
        }
        return new ParseFieldResult(configField, fieldPath, consumedName, fieldValue);
    }

    /** 跨越数组深层取值, 例如 a.b 从 { a: [ { b:1 }, { b:2 } ] } 取值为 [ 1, 2 ] **/
    protected List<Object> findDepthArrayValues(Object object, String fieldPath) {
        List<EntryItem> items = ReflectTools.findDepthValues(object, fieldPath);
        ArrayList<Object> result = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            return result;
        }
        if (items.size() == 1 && items.get(0).getValue() == null) {
            // 没找到也会返回一个EntryItem, 所以这里判断字段值是否为空
            return result;
        }
        for (EntryItem item : items) {
            // 只取路径中包含数组的值 (普通取值应该在前面MapTools.getValue取过了)
            if (item.getKey().contains("[") && item.getKey().contains("]")) {
                // 如果值是数组则去掉一层, 否则会返回 [ [ 1, 2 ] ]
                result.addAll(ConvertTools.parseList(item.getValue()));
            }
        }
        return result;
    }

    /**
     * 根据转换条件转换字段值
     *
     * @param field 字段信息
     * @param fieldValue 字段值
     * @return 转换后的字段值
     */
    protected Object convertFieldValue(FieldInfo field, Object fieldValue) {
        for (FieldRule rule : field.getConverters()) {
            String type = rule.getRuleType();
            FieldResolver resolver = registry.findFieldRuleResolver(type);
            FieldContext context = new SimpleFieldContext(new FieldBase(field));
            if (resolver != null) {
                fieldValue = resolver.resolveFieldValue(fieldValue, rule, context);
            }
        }
        return fieldValue;
    }

    /** 解析实体映射选项并缓存, 如果不存在则返回默认值 **/
    public BuildOptions parseBuildOptions(Map<String, Object> template) {
        if (mapOptionCache.containsKey(template)) {
            return mapOptionCache.get(template);
        } else {
            BuildOptions options = doFindBuildOptions(template);
            mapOptionCache.put(template, options);
            return options;
        }
    }

    /** 从模板中查找构建选项, 如果不存在则返回defaults **/
    protected BuildOptions doFindBuildOptions(Map<String, Object> template) {
        Object value = template.get(MapBuilder.OPTION_FIELD);
        Map<String, Object> newer = null;
        if (value instanceof String) {
            newer = new LinkedHashMap<>();
            newer.put("mode", value);
        } else if (value instanceof Map) {
            newer = MapTools.toJsonMap((Map<?, ?>) value);
        }
        if (newer == null) {
            return options;
        }
        return (options != null ? options : BuildOptions.MODE_A).copy(newer);
    }

    /** 字段基本信息 **/
    protected static class FieldBase implements FieldPair {
        /** 配置字段 (模板中冒号左侧的字段名) **/
        protected final String configField;
        /** 查找目标字段 (模板中冒号右侧的字段名) **/
        protected final String targetField;

        protected FieldBase(FieldPair field) {
            this.configField = field.getConfigField();
            this.targetField = field.getTargetField();
        }

        @Override
        public String getConfigField() {
            return configField;
        }

        @Override
        public String getTargetField() {
            return targetField;
        }

        @Override
        public String toString() {
            StringBuilder buffer = new StringBuilder();
            buffer.append(configField).append(':');
            if (VerifyTools.isNotBlank(targetField)) {
                buffer.append(' ').append(targetField);
            }
            return buffer.toString();
        }
    }

    protected class SimpleFieldContext implements FieldContext {
        /** 字段信息 **/
        private final FieldPair field;

        protected SimpleFieldContext(FieldPair field) {
            this.field = field;
        }

        @Override
        public FieldPair field() {
            return field;
        }

        @Override
        public Map<String, Object> current() {
            return MapBuildOperator.this.current;
        }

        @Override
        public MapPlus variables() {
            return MapBuildOperator.this.variables;
        }

        @Override
        public FieldResult parseFieldValue(String configField, String configValue) {
            return MapBuildOperator.this.parseFieldValue(configField, configValue, options);
        }

        @Override
        public FieldResult parseFieldValue(String configField, String configValue, BuildOptions options) {
            return MapBuildOperator.this.parseFieldValue(configField, configValue, options);
        }
    }

    /**
     * 正则替换规则
     *
     * @author zhaohuihua
     * @version 20250412
     */
    protected static class RegexpReplacer implements StringReplacer {
        private final Pattern pattern;
        private final String replacement;
        private final boolean global;

        protected RegexpReplacer(Pattern pattern, String replacement, boolean global) {
            this.pattern = pattern;
            this.replacement = replacement;
            this.global = global;
        }

        @Override
        public String replace(String string) {
            if (global) {
                return pattern.matcher(string).replaceAll(replacement);
            } else {
                return pattern.matcher(string).replaceFirst(replacement);
            }
        }
    }

    protected static class ParseFieldResult implements FieldResult {

        /** 配置字段 (模板中冒号左侧的字段名) **/
        protected final String configField;
        /** 查找目标字段 (模板中冒号右侧的字段名) **/
        protected final String targetField;
        /** 已消耗的字段名 (用于else排除字段, 如果是根据绝对路径取值的, 则该字段名为空 **/
        protected final String consumedName;
        /** 字段值 **/
        protected Object fieldValue;

        /** 构造函数 **/
        public ParseFieldResult(String configField, String targetField, String consumedName, Object fieldValue) {
            this.configField = configField;
            this.targetField = targetField;
            this.consumedName = consumedName;
            this.fieldValue = fieldValue;
        }

        @Override
        public String getConfigField() {
            return configField;
        }

        @Override
        public String getTargetField() {
            return targetField;
        }

        @Override
        public String getConsumedName() {
            return consumedName;
        }

        @Override
        public Object getFieldValue() {
            return fieldValue;
        }

        public void setFieldValue(Object fieldValue) {
            this.fieldValue = fieldValue;
        }
    }
}
