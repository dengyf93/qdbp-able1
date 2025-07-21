package com.gitee.qdbp.able.map.build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.KeyValue;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchItem;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResult;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildRegistry;
import com.gitee.qdbp.able.map.build.MapBuilder.DelayResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldInfo;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldMode;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldPair;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRuleParser;
import com.gitee.qdbp.able.model.entry.EntryItem;
import com.gitee.qdbp.tools.beans.MapPlus;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * Map构建操作类 (负责单一字段的取值和转换)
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

    /** 数组迭代状态 **/
    protected final EachState eachState;

    /** 实体映射选项 **/
    protected final BuildOptions options;

    /** Map构建参数注册中心 **/
    protected final BuildRegistry registry;

    /** 中间变量 **/
    protected final MapPlus variables;

    /** 批量查询的容器 **/
    protected final BatchContainer batchContainer;

    /**
     * 构造函数
     *
     * @param root 根节点数据
     * @param registry 构建参数注册中心
     * @param options 实体映射选项
     */
    public MapBuildOperator(Map<String, Object> root, BuildRegistry registry, BuildOptions options) {
        this(root, null, registry, options);
    }

    /**
     * 构造函数
     *
     * @param root 根节点数据
     * @param registry 构建参数注册中心
     * @param options 实体映射选项
     */
    public MapBuildOperator(Map<String, Object> root, EachState eachState, BuildRegistry registry, BuildOptions options) {
        this.parentPath = null;
        this.root = root;
        this.current = root;
        this.options = options;
        this.registry = registry;
        this.eachState = eachState;
        this.variables = new MapPlus();
        this.batchContainer = new BatchContainer();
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
            String parentPath, Map<String, Object> current, EachState eachState, BuildOptions options) {
        this.root = parent.root;
        this.parentPath = parentPath;
        this.current = current;
        this.eachState = eachState;
        this.options = options;
        this.registry = parent.registry;
        this.variables = parent.variables;
        this.batchContainer = parent.batchContainer;
    }

    /**
     * 进入下级, 重新构造上下文对象
     *
     * @param parentPath 上级字段路径
     * @param current 当前节点数据
     * @return 新的上下文对象
     */
    public MapBuildOperator next(String parentPath, Map<String, Object> current) {
        return new MapBuildOperator(this, parentPath, current, null, this.options);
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
        return new MapBuildOperator(this, parentPath, current, null, options);
    }

    /**
     * 进入下级, 重新构造上下文对象
     *
     * @param parentPath 上级字段路径
     * @param current 当前节点数据
     * @param state 数组迭代状态
     * @param options 实体映射选项
     * @return 新的上下文对象
     */
    public MapBuildOperator next(String parentPath, Map<String, Object> current, EachState state,
            BuildOptions options) {
        return new MapBuildOperator(this, parentPath, current, state, options);
    }

    /** 从模板中查找options **/
    public BuildOptions findBuildOptions(Map<String, Object> template) {
        return registry.getBuildOptionFinder().findBuildOptions(template, options);
    }

    /** 获取实际使用的options对象 (不会返回null) **/
    public BuildOptions realBuildOptions() {
        return VerifyTools.nvl(this.options, BuildOptions.MODE_A);
    }

    /** 获取实际使用的options对象 (不会返回null) **/
    public BuildOptions realBuildOptions(BuildOptions options) {
        return VerifyTools.nvl(options, this.options, BuildOptions.MODE_A);
    }

    /**
     * 解析字段值
     *
     * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
     * @param configValue 配置内容, 如 ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)
     * @param options 实体映射选项 (可为空)
     * @return 字段值
     */
    public ParseFieldResult parseFieldValue(String configField, String configValue, BuildOptions options) {
        // cashBalance: ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)
        FieldInfo fieldInfo = parseFieldInfo(configField, configValue);

        BuildOptions resolved = realBuildOptions(options);
        BuildOptions realOptions = VerifyTools.nvl(options, this.options);
        // 使用模式C时, 如果不存在targetField, targetField将作为返回值, 这与@nvl冲突, 因此只要有@nvl转换规则, 就强制使用模式B
        if (resolved.getMode() == FieldMode.C && fieldInfo.containsType("nvl")) {
            realOptions = resolved.copy().setMode(FieldMode.B);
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
     * 或: ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)<br>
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
        FieldMode mode = realBuildOptions(options).getMode();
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
            String currentPath = StringTools.concatFieldPaths(parentPath, "current");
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
            fieldPath = StringTools.concatFieldPaths(parentPath, realPath);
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
                fieldPath = StringTools.concatFieldPaths(parentPath, realPath);
            } else {
                List<Object> rootValues = findDepthArrayValues(root, "$." + targetField);
                if (!rootValues.isEmpty()) {
                    fieldValue = rootValues;
                    consumedName = null;
                    // 从root取值, 实际路径为绝对路径
                    // realPath = fieldPath = "$." + targetField;
                    // container = root;
                } else {
                    // 最后, 如果数组迭代状态不为空, 就判断是不是取状态数据
                    // ${state.index}取从0开始的序号, ${state.position}取从1开始的序号, ......
                    Object stateValue = tryFindEachStateValue(targetField);
                    if (stateValue != null) {
                        fieldValue = stateValue;
                        consumedName = null;
                    }
                }
            }
        }
        return new ParseFieldResult(configField, fieldPath, consumedName, fieldValue);
    }

    /** 跨越数组深层取值, 例如 a.b 从 { a: [ { b:1 }, { b:2 } ] } 取值为 [ 1, 2 ] **/
    protected List<Object> findDepthArrayValues(Object object, String fieldPath) {
        List<EntryItem> items = ReflectTools.findDepthValues(object, fieldPath);
        List<Object> result = new ArrayList<>();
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
     * 尝试获取数组迭代状态字段值<br>
     * ${state.index}取从0开始的序号<br>
     * ${state.position}取从1开始的序号<br>
     * ${state.total}取迭代总次数<br>
     * ${state.first}判断是不是第1次迭代<br>
     * ${state.first}判断是不是最后1次迭代<br>
     *
     * @param targetField 目标字段
     * @return 字段值
     */
    protected Object tryFindEachStateValue(String targetField) {
        if (eachState == null) {
            return null;
        }
        String type = null;
        if (targetField.startsWith("state.")) {
            type = StringTools.removePrefix(targetField, "state.");
        } else if (targetField.startsWith("$state$.")) {
            type = StringTools.removePrefix(targetField, "$state$.");
        }
        if (VerifyTools.isBlank(type)) {
            return null;
        }
        switch (type) {
            case "index":
                // ${state.index}取从0开始的序号
                return eachState.getIndex();
            case "position":
                // ${state.position}取从1开始的序号
                return eachState.getPosition();
            case "total":
                // ${state.total}取迭代总次数
                return eachState.getTotal();
            case "first":
                // ${state.first}判断是不是第1次迭代
                return eachState.isFirst();
            case "last":
                // ${state.first}判断是不是最后1次迭代
                return eachState.isLast();
            default:
                return null;
        }
    }

    /**
     * 根据转换条件转换字段值
     *
     * @param field 字段信息
     * @param fieldValue 字段值
     * @return 转换后的字段值
     */
    protected Object convertFieldValue(FieldInfo field, Object fieldValue) {
        List<FieldRule> converters = field.getConverters();
        for (int i = 0, z = converters.size(); i < z; i++) {
            FieldRule rule = converters.get(i);
            String type = rule.getRuleType();
            FieldResolver resolver = registry.findFieldRuleResolver(type);
            FieldContext context = new SimpleFieldContext(this, new FieldBase(field));
            if (resolver == null) {
                continue;
            }
            fieldValue = resolver.resolveFieldValue(fieldValue, rule, context);
            if (fieldValue instanceof BatchItem && resolver instanceof BatchResolver) {
                BatchItem<?,?> batchItem = (BatchItem<?,?>) fieldValue;
                if (VerifyTools.isBlank(batchItem.getFieldValue())) {
                    fieldValue = null;
                    continue;
                } else {
                    BatchResolver<?, ?> batchResolver = (BatchResolver<?, ?>) resolver;
                    // 后续的转换规则都需要等批量接口查询之后再执行
                    List<FieldRule> batchAfters = i < z - 1 ? converters.subList(i + 1, z) : null;
                    DelayItem delayItem = new DelayItem(context, batchAfters);
                    batchContainer.add(batchResolver, batchItem, delayItem);
                    fieldValue = delayItem;
                    break;
                }
            }
        }
        return fieldValue;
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

    protected static class SimpleFieldContext implements FieldContext {
        /** 操作类 **/
        private final MapBuildOperator operator;
        /** 字段信息 **/
        private final FieldPair field;

        private SimpleFieldContext(MapBuildOperator operator, FieldPair field) {
            this.operator = operator;
            this.field = field;
        }

        @Override
        public FieldPair field() {
            return field;
        }

        @Override
        public Map<String, Object> root() {
            return Collections.unmodifiableMap(operator.root);
        }

        @Override
        public Map<String, Object> current() {
            return Collections.unmodifiableMap(operator.current);
        }

        @Override
        public MapPlus variables() {
            return operator.variables;
        }

        @Override
        public FieldContext using(Map<String, Object> current) {
            Map<String, Object> container = MapTools.merging(operator.current, current);
            MapBuildOperator next = operator.next(operator.parentPath, container);
            return new SimpleFieldContext(next, field);
        }

        @Override
        public FieldResult parseFieldValue(String configField, String configValue) {
            return operator.parseFieldValue(configField, configValue, operator.options);
        }

        @Override
        public FieldResult parseFieldValue(String configField, String configValue, BuildOptions options) {
            return operator.parseFieldValue(configField, configValue, options);
        }

        @Override
        public KeyValue<Object> parseNewInstance(String exp) {
            if ("new Date()".equals(exp)) {
                return new KeyValue<Object>("date", new Date());
            }
            if (StringTools.isExists(exp, "new List<>()", "new ArrayList<>()", "new List()", "new ArrayList()")) {
                return new KeyValue<Object>("list", new ArrayList<>());
            }
            if (StringTools.isExists(exp, "new Set<>()", "new LinkedHashSet<>()")) {
                return new KeyValue<Object>("set", new LinkedHashSet<>());
            }
            if (StringTools.isExists(exp, "new Map<>()", "new HashMap<>()", "new Map()", "new HashMap()",
                    "new LinkedHashMap<>()", "new LinkedHashMap()")) {
                return new KeyValue<Object>("map", new HashMap<>());
            }
            return null;
        }

        @Override
        public Map<String, Object> parseJsonLikenessParams(FieldRule rule) {
            String ruleKey = field.getConfigField() + " -> @" + rule.getRuleType() + "()";
            Map<String, Object> map = new LinkedHashMap<>();
            for (String param : rule.getParams()) {
                map.putAll(RuleTools.parseJsonLikeness(ruleKey, param));
            }
            return map;
        }

        @Override
        public FieldResolver findFieldRuleResolver(String ruleType) {
            return operator.registry.findFieldRuleResolver(ruleType);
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

    protected static class DelayItem implements DelayResolver {
        protected final FieldContext context;
        protected final List<FieldRule> converters;
        protected Object fieldValue;

        public DelayItem(FieldContext context, List<FieldRule> converters) {
            this.context = context;
            this.converters = converters;
        }

        public void setFieldValue(Object fieldValue) {
            this.fieldValue = fieldValue;
        }

        public Object getFieldValue() {
            return this.fieldValue;
        }

        @Override
        public Object resolveFieldValue() {
            if (VerifyTools.isBlank(converters)) {
                return this.fieldValue;
            }
            Object fieldValue = this.fieldValue;
            for (FieldRule rule : converters) {
                String type = rule.getRuleType();
                FieldResolver resolver = context.findFieldRuleResolver(type);
                if (resolver == null) {
                    continue;
                }
                if (resolver instanceof BatchResolver) {
                    // 不支持多级BatchResolver, 直接跳过
                    continue;
                }
                fieldValue = resolver.resolveFieldValue(fieldValue, rule, context);
            }
            return fieldValue;
        }
    }

    /** 批量取值容器 **/
    protected static class BatchContainer {
        /** { BatchResolver: { groupKey: [fieldValue] } } **/
        private final Map<BatchResolver<Object, Object>, Map<Object, Set<Object>>> groups = new IdentityHashMap<>();
        /** { groupKey: { fieldValue: [LaterItem] } } **/
        private final Map<Object, Map<Object, List<DelayItem>>> delayItems = new LinkedHashMap<>();

        /** 增加待批量操作的字段项 **/
        public void add(BatchResolver<?, ?> batchResolver, BatchItem<?, ?> batchItem, DelayItem delayItem) {
            Object groupKey = batchItem.getGroupKey();
            Object sourceValue = batchItem.getFieldValue();

            { // 处理groups映射 (jdk7不支持computeIfAbsent)
                if (!groups.containsKey(batchResolver)) {
                    @SuppressWarnings("unchecked")
                    BatchResolver<Object, Object> resolver = (BatchResolver<Object, Object>) batchResolver;
                    LinkedHashMap<Object, Set<Object>> temp = new LinkedHashMap<>();
                    groups.put(resolver, temp);
                }
                Map<Object, Set<Object>> maps = groups.get(batchResolver);
                if (!maps.containsKey(groupKey)) {
                    LinkedHashSet<Object> temp = new LinkedHashSet<>();
                    maps.put(groupKey, temp);
                }
                maps.get(groupKey).add(sourceValue);
            }
            { // 处理laterItems映射 (jdk7不支持computeIfAbsent)
                if (!delayItems.containsKey(groupKey)) {
                    IdentityHashMap<Object, List<DelayItem>> temp = new IdentityHashMap<>();
                    delayItems.put(groupKey, temp);
                }
                Map<Object, List<DelayItem>> maps = delayItems.get(groupKey);
                if (!maps.containsKey(sourceValue)) {
                    ArrayList<DelayItem> temp = new ArrayList<>();
                    maps.put(sourceValue, temp);
                }
                maps.get(sourceValue).add(delayItem);
            }
        }

        /** 批量查询字段值 **/
        public void resolveFieldValues() {
            for (Map.Entry<BatchResolver<Object, Object>, Map<Object, Set<Object>>> entry : this.groups.entrySet()) {
                BatchResolver<Object, Object> resolver = entry.getKey();
                Map<Object, Set<Object>> groups = entry.getValue();
                for (Map.Entry<Object, Set<Object>> group : groups.entrySet()) {
                    Object groupKey = group.getKey();
                    Set<Object> sourceValues = group.getValue();
                    BatchResult<Object, Object> result = resolver.resolveFieldValues(groupKey, sourceValues);
                    Map<Object, List<DelayItem>> laterMaps = this.delayItems.get(groupKey);
                    for (Map.Entry<Object, List<DelayItem>> laterEntry : laterMaps.entrySet()) {
                        Object sourceValue = laterEntry.getKey();
                        Object targetValue = result.resolveFieldValue(groupKey, sourceValue);
                        if (targetValue == null) {
                            continue;
                        }
                        for (DelayItem laterItem : laterEntry.getValue()) {
                            laterItem.setFieldValue(targetValue);
                        }
                    }
                }
            }
        }
    }
}
