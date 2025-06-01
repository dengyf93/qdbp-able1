package com.gitee.qdbp.able.map.merge;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.able.matches.StringMatcher;

/**
 * Map合并操作
 *
 * @author zhaohuihua
 * @version 20250531
 * @since 5.10.250601
 */
public interface MapMerger extends Copyable {

    String OPTION_FIELD = "$merge$";

    MapMerger defaults = new MapMergeInstance(MapMergeRegistry.defaults);

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b, MergeOptions options);

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    List<?> merging(Collection<?> a, Collection<?> b, MergeOptions options);

    /** 获取注册中心 **/
    MergeRegistry registry();

    /** 复制一个新实例 **/
    @Override
    MapMerger copy();

    /**
     * 数组合并方式<br>
     *
     * @author zhaohuihua
     * @version 20240302
     * @since 5.6.240302
     */
    enum MergeMode {
        /** 交织合并, a/b数组, 以b为准, a的元素向其中插入; q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,w,s,x,e,r,t,y,u,d,c **/
        AUTO,
        /** 向后追加, b追加到a的后面, 相同的元素合并到b在所在的位置; q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,r,y,u,w,s,x,e,t,d,c **/
        APPEND,
        /** 向前追加, b追加到a的前面, 相同的元素合并到b在所在的位置; q,w,e,r,t,y,u + w,s,x,e,t,d,c = w,s,x,e,t,d,c,q,r,y,u **/
        PREPEND,
        /** 覆盖, a/b数组, 只要存在b就取b数组 **/
        OVERRIDE;

        /** 根据字符串转换为枚举值 **/
        public static MergeMode of(String mode) {
            for (MergeMode item : MergeMode.values()) {
                if (item.name().equalsIgnoreCase(mode)) {
                    return item;
                }
            }
            return null;
        }
    }

    /** 注册中心 **/
    interface MergeRegistry extends Copyable {

        /** 获取合并取值策略 **/
        RetrievalStrategy getRetrievalStrategy();

        /** 设置合并取值策略 **/
        MergeRegistry setRetrievalStrategy(RetrievalStrategy strategy);

        /** 获取合并工具类 **/
        MergeUtils getMergeUtils();

        /** 设置合并工具类 **/
        MergeRegistry setMergeUtils(MergeUtils utils);

        /** 获取合并选项查找类 **/
        MergeOptions.Finder getMergeOptionFinder();

        /** 设置合并选项查找类 **/
        MergeRegistry setMergeOptionFinder(MergeOptions.Finder finder);

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        MapMergeRegistry lockToUnmodifiable();

        /** 复制一个新实例 **/
        @Override
        MergeRegistry copy();
    }

    /** 取值策略 **/
    interface RetrievalStrategy {

        /** 决定新的字段值 (提供外部介入途径) **/
        Object resolveNewValue(String fieldPath, Object newer);

        /** 决定旧的字段值 (提供外部介入途径) **/
        Object resolveOldValue(String fieldPath, Object older);

        /** 决定新的字段值 (提供外部介入途径) **/
        <T> Object resolveNewValue(String fieldPath, T older, T newer);

        /** 决定旧的字段值 (提供外部介入途径) **/
        <T> Object resolveOldValue(String fieldPath, T older, T newer);
    }

    /** 合并工具类 **/
    interface MergeUtils {

        /** 根据字符串转换为合并选项Map **/
        Map<String, Object> optionsWith(String string);

        /**
         * 使用keys指定的字段名对比查找对象在列表中的位置<br>
         * 如果keys为空或对比双方都不存在keys则对比全部字段<br>
         *
         * @param object 对象
         * @param list 列表
         * @param fieldNames 指定的字段名 (可为空,如果fieldNames为空或对比双方都不存在fieldNames则对比全部字段)
         * @return 返回所在位置, 从0开始, 未找到返回-1
         */
        int findObjectInList(Object object, List<?> list, List<String> fieldNames);

        /**
         * 从列表数据中查找合并选项
         *
         * @param fieldPath 当前字段路径
         * @param list 列表数据
         * @param optionField 选项字段
         * @return 查找的合并选项
         */
        Map<String, Object> findMergeOptions(String fieldPath, List<?> list, String optionField);

        /** 从map中清除合并选项 (如果找不到就返回null) **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        Map<String, Object> clearMergeOptions(List<?> list, String optionField);

        /** 插入合并规则 **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        void insertMergeOptions(List<?> list, String optionField, MergeOptions options);
    }

    /** 定制化规则 **/
    interface Customization {
        /** 根据字段信息定制化合并选项 **/
        MergeOptions resolve(String fieldPath, MergeOptions defaults);
    }

    /**
     * 数组合并选项<br>
     * $merge$: { mode:'append', keys:'type+code', orderBy:'sortIndex asc, createTime desc' }<br>
     *
     * @author zhaohuihua
     * @version 20240302
     * @since 5.6.240302
     */
    interface MergeOptions extends Copyable {

        /** 默认实例 **/
        MergeOptions defaults = new MapMergeOptions(MapMerger.defaults.registry()).lockToUnmodifiable();

        /** 用于配置项合并的实例 **/
        MergeOptions configs = new MapMergeOptions(MapMerger.defaults.registry())
                .setOptionFieldDefaults().setForceNullDefaults().lockToUnmodifiable();

        /** 判断是不是合并选项 **/
        boolean isMergeOptions(Object object);

        /** 获取列表的合并方式 **/
        MergeMode getListMergeMode();

        /** 设置列表的合并方式 **/
        MergeOptions setListMergeMode(MergeMode listMergeMode);

        /** 设置列表的合并方式 **/
        MergeOptions setListMergeMode(String mode);

        /** 获取列表中对象的唯一性识别字段列表 **/
        List<String> getListItemKeys();

        /** 设置列表中对象的唯一性识别字段列表 **/
        MergeOptions setListItemKeys(String... listItemKeys);

        /** 设置列表中对象的唯一性识别字段列表 **/
        MergeOptions setListItemKeys(List<String> listItemKeys);

        /** 增加列表中对象的唯一性识别字段列表 **/
        MergeOptions addListItemKeys(String... keys);

        /** 获取列表中对象的排序方式 **/
        Orderings getListOrderBy();

        /** 设置列表中对象的排序方式 **/
        MergeOptions setListOrderBy(Orderings listOrderBy);

        /** 设置列表中对象的排序方式 **/
        MergeOptions setOrderBy(String orderBy);

        /** 获取选项字段名 **/
        String getOptionField();

        /** 设置选项字段名 **/
        MergeOptions setOptionField(String optionField);

        /** 设置默认的选项字段名 **/
        MergeOptions setOptionFieldDefaults();

        /** 获取强制覆盖为空值的特殊值 **/
        List<String> getForceNullValues();

        /** 设置强制覆盖为空值的特殊值 **/
        MergeOptions setForceNullValues(List<String> forceNullValues);

        /** 增加强制覆盖为空值的特殊值 **/
        MergeOptions addForceNullValues(String... forceNullValues);

        /** 设置默认的强制覆盖为空值的特殊值 **/
        MergeOptions setForceNullDefaults();

        /** 判断是否为强制覆盖为空值的特殊值 **/
        boolean isForceNullValue(Object value);

        /** 获取忽略字段匹配规则 **/
        StringMatcher getIgnoreFieldMatcher();

        /** 设置忽略字段匹配规则 **/
        MergeOptions setIgnoreFieldMatcher(StringMatcher ignoreFieldMatcher);

        /** 获取定制化规则 **/
        Customization getCustomization();

        /** 设置定制化规则 **/
        MergeOptions setCustomization(Customization customization);

        /**
         * 导出为Map<br>
         * { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
         *
         * @return Map对象
         */
        Map<String, Object> exportAsMap();

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        MergeOptions lockToUnmodifiable();

        @Override
        MergeOptions copy();

        /**
         * 根据字符串转换为合并选项对象
         * @param string 参数字符串, 可以指定ListMergeMode, 或指定ListItemKeys
         * @return 合并选项对象
         * @deprecated 改为 {@link #copyWith(String)}
         */
        @Deprecated
        MergeOptions create(String string);

        /**
         * 根据Map转换为合并选项对象
         * @param map 参数: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
         * @return 合并选项对象
         * @deprecated 改为 {@link #copyWith(Map)}
         */
        @Deprecated
        MergeOptions create(Map<String, Object> map);

        /**
         * 根据字符串复制合并选项对象副本
         * @param string 参数字符串, 可以指定ListMergeMode, 或指定ListItemKeys
         * @return 合并选项对象
         */
        MergeOptions copyWith(String string);

        /**
         * 根据Map复制合并选项对象副本
         * @param map 参数:<br>
         * { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }<br>
         * mode支持auto/append/prepend/override
         * @return 合并选项对象
         */
        MergeOptions copyWith(Map<String, Object> map);

        /** 合并选项查找类 **/
        interface Finder {

            /** 从数组中查找合并选项 (如果找不到就返回this) **/
            MergeOptions findMergeOptions(String fieldPath, List<?> a, List<?> b, MergeOptions defaults);

            /** 从map中查找合并选项 (如果找不到就返回this) **/
            // 合并方式, mode支持auto/append/prepend/override
            // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
            MergeOptions findMergeOptions(String fieldPath, List<?> list, MergeOptions defaults);
        }
    }
}
