package com.gitee.qdbp.able.map.build;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.beans.KeyValue;
import com.gitee.qdbp.tools.beans.MapPlus;

/**
 * 根据模板构建Map
 *
 * @author zhaohuihua
 * @version 20250510
 */
public interface MapBuilder extends Copyable {

    /** 选项字段 **/
    String OPTION_FIELD = "$build$";

    /** 默认实例 **/
    MapBuilder defaults = new MapBuildInstance(MapBuildRegistry.defaults);

    /**
     * 根据模板构建Map
     *
     * @param source 源数据
     * @param dataField 数据字段, 如果不为空, 将会从source中取该字段对应的值作为源数据
     * @param template Map模板
     * @param options 取值选项
     * @return 构建完成的新Map
     */
    Map<String, Object> building(Map<String, Object> source, String dataField,
            Map<String, Object> template, BuildOptions options);

    /** 获取注册中心 **/
    BuildRegistry registry();

    /** 复制一个新实例 **/
    @Override
    MapBuilder copy();

    /** 字段解析配置对 **/
    // 例如 cashBalance: projectCashBalance
    interface FieldPair {
        /** 配置字段 (模板中冒号左侧的字段名) **/
        // 如 cashBalance
        String getConfigField();
        /** 查找目标字段 (模板中冒号右侧的字段名) **/
        // 如 projectCashBalance
        String getTargetField();
    }

    /** 字段解析结果 **/
    interface FieldResult extends FieldPair {
        /** 已消耗的字段名 (用于else排除字段, 如果是根据绝对路径取值的, 则该字段名为空 **/
        String getConsumedName();
        /** 获取字段值 **/
        Object getFieldValue();
        /** 设置字段值 **/
        void setFieldValue(Object fieldValue);
    }

    /** 字段解析转换规则 **/
    interface FieldRule {
        /** 规则类型 **/
        String getRuleType();
        /** 规则参数 **/
        List<String> getParams();
        /** 模拟成另一个转换规则 **/
        FieldRule mockAs(String ruleType, List<String> params);
    }

    /** 字段信息 **/
    // cashBalance: cashBalance    -> @nvl(0) -> @divide(10000,2) -> @append(万元)
    interface FieldInfo extends FieldPair {
        /** 转换规则 **/
        List<FieldRule> getConverters();
        /** 判断是否存在指定类型的转换规则 **/
        boolean containsType(String ruleType);
    }

    /** 字段信息解析器 **/
    interface FieldRuleParser {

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
        FieldInfo parseFieldInfo(String configField, String configValue);
    }

    /** Map构建参数注册中心 **/
    interface FieldRuleRegistry extends Copyable {

        /** 增加转换规则处理类 (使用@Supports注解标记ruleType) **/
        FieldRuleRegistry addFieldResolvers(List<FieldResolver> resolvers);

        /** 增加转换规则处理类 (使用@Supports注解标记ruleType) **/
        FieldRuleRegistry addFieldResolver(FieldResolver resolver);

        /** 增加转换规则处理类 **/
        FieldRuleRegistry addFieldResolver(String ruleType, FieldResolver resolver);

        /** 查找转换规则处理类 **/
        FieldResolver findFieldRuleResolver(String ruleType);

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        FieldRuleRegistry lockToUnmodifiable();

        /** 复制一个新实例 **/
        @Override
        FieldRuleRegistry copy();
    }

    /** 字段取值模式 **/
    enum FieldMode {
        /** 模式A: xxxField就是字符串, ${xxxField}才作为变量名取值 **/
        A,
        /** 模式B: xxxField作为变量名取值, 如果取不到, 返回null **/
        B,
        /** 模式C: xxxField先判断是否存在, 如果存在就根据变量名取值, 如果不存在作为字符串返回 **/
        C;

        /** 根据字符串转换为枚举项 **/
        public static FieldMode of(String mode) {
            for (FieldMode item : values()) {
                if (item.name().equalsIgnoreCase(mode)) {
                    return item;
                }
            }
            return null;
        }
    }

    /** Map构建参数注册中心 **/
    interface BuildRegistry extends FieldRuleRegistry {

        /** 增加转换规则处理类 (使用@Supports注解标记ruleType) **/
        @Override
        BuildRegistry addFieldResolver(FieldResolver resolver);

        /** 增加转换规则处理类 **/
        @Override
        BuildRegistry addFieldResolver(String ruleType, FieldResolver resolver);

        /** 查找转换规则处理类 **/
        @Override
        FieldResolver findFieldRuleResolver(String ruleType);

        /** 获取字段信息解析类 **/
        FieldRuleParser getFieldRuleParser();

        /** 设置字段信息解析类 **/
        BuildRegistry setFieldRuleParser(FieldRuleParser fieldParser);

        /** 获取构建选项解析类 **/
        BuildOptions.Finder getBuildOptionFinder();

        /** 设置构建选项解析类 **/
        BuildRegistry setBuildOptionFinder(BuildOptions.Finder finder);

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        BuildRegistry lockToUnmodifiable();

        /** 复制一个新实例 **/
        @Override
        BuildRegistry copy();
    }

    /** Map构建选项 **/
    interface BuildOptions extends Copyable {
        /** 模式A: xxxField就是字符串, ${xxxField}才作为变量名取值 **/
        BuildOptions MODE_A = MapBuildOptions.valueOf(FieldMode.A).lockToUnmodifiable();
        /** 模式B: xxxField作为变量名取值, 如果取不到, 返回null **/
        BuildOptions MODE_B = MapBuildOptions.valueOf(FieldMode.B).lockToUnmodifiable();
        /** 模式C: xxxField先判断是否存在, 如果存在就根据变量名取值, 如果不存在作为字符串返回 **/
        BuildOptions MODE_C = MapBuildOptions.valueOf(FieldMode.C).lockToUnmodifiable();

        /** 获取字段取值模式 **/
        FieldMode getMode();

        /** 设置字段取值模式 **/
        BuildOptions setMode(FieldMode mode);

        /** 获取是否填充其他字段 **/
        Boolean getFillElse();

        /** 设置是否填充其他字段 **/
        BuildOptions setFillElse(Boolean fillElse);

        /** 获取配置字段名 **/
        String getOptionField();

        /** 设置配置字段名 **/
        BuildOptions setOptionField(String optionField);

        /** 复制对象 **/
        @Override
        BuildOptions copy();

        /** 复制对象, 并从map获取选项 **/
        BuildOptions copyWith(Map<String, Object> map);

        /** 构建选项查找类 **/
        interface Finder {

            /** 从模板中查找构造选项 **/
            BuildOptions findBuildOptions(Map<String, Object> template, BuildOptions defaults);
        }
    }

    /** 字段解析上下文 **/
    interface FieldContext {

        /** 当前字段 **/
        FieldPair field();

        /** 根容器 **/
        Map<String, Object> root();

        /** 当前容器 **/
        Map<String, Object> current();

        /** 中间变量 **/
        MapPlus variables();

        /** 使用新的当前容器构建上下文对象 **/
        FieldContext using(Map<String, Object> current);

        /**
         * 解析字段值
         *
         * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
         * @param configValue 配置内容, 如 ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)
         * @return 字段值
         */
        FieldResult parseFieldValue(String configField, String configValue);

        /**
         * 解析字段值
         *
         * @param configField 配置字段, 模板冒号左侧的字段名, 用于出错时描述来源
         * @param configValue 配置内容, 如 ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)
         * @param options 实体映射选项 (可为空)
         * @return 字段值
         */
        FieldResult parseFieldValue(String configField, String configValue, BuildOptions options);

        /**
         * 解析实例值
         * @param expression 实例表达式, 如: new Date(), new List(), new Map()
         * @return 如果不符合实例表达式, 则返回null; 否则返回类型及实例对象
         */
        KeyValue<Object> parseNewInstance(String expression);

        /** 将参数解析为Map格式 **/
        Map<String, Object> parseJsonLikenessParams(FieldRule rule);

        /** 查找转换规则处理类 **/
        FieldResolver findFieldRuleResolver(String ruleType);
    }

    /** 字段取值接口 **/
    interface FieldResolver {

        /** 计算字段值 **/
        Object resolveFieldValue(Object value, FieldRule rule, FieldContext context);
    }

    /** 查询KEY **/
    interface QueryKey {
        /** 数据类型 **/
        String getDataType();
        /** 源字段名 **/
        String getSourceField();
        /** 目标字段名 **/
        String getTargetField();
    }

    /** 批量查询项: 字段取值中间结果, 等待汇总后批量查询 **/
    interface BatchItem<K, V> {

        /** 获取分组KEY (同一规则下相同的分组KEY将会汇总到一起批量查询) **/
        K getGroupKey();

        /** 获取字段值 **/
        V getFieldValue();
    }

    /** 字段批量取值接口 **/
    interface BatchResolver<K, V> extends FieldResolver {

        /** 计算字段值 **/
        BatchItem<K, V> resolveFieldValue(Object value, FieldRule rule, FieldContext context);

        /** 批量取值 **/
        BatchResult<K, V> resolveFieldValues(K key, Collection<V> values);
    }

    /** 批量取值结果 **/
    interface BatchResult<K, V> {

        /** 获取最终字段值 **/
        Object resolveFieldValue(K key, V value);
    }

    /** 延后取值对象 **/
    interface DelayResolver {

        /** 延后取值 **/
        Object resolveFieldValue();
    }
}
