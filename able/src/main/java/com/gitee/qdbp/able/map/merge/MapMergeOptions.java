package com.gitee.qdbp.able.map.merge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.able.exception.FormFieldException;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.able.map.merge.MapMerger.Customization;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeMode;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeOptions;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeRegistry;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeUtils;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.matches.StringMatcher.LogicType;
import com.gitee.qdbp.able.matches.StringMatcherParsers;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 数组合并选项<br>
 * $merge$: { mode:'append', keys:'type+code', orderBy:'sortIndex asc, createTime desc' }<br>
 *
 * @author zhaohuihua
 * @version 20240302
 * @since 5.6.240302
 */
class MapMergeOptions implements MergeOptions {

    private final ModifyStatus modifyStatus = new ModifyStatus();

    private final MergeRegistry registry;

    /** 选项字段名 (可为空, 如果为空则不允许从数据中获取选项) **/
    private String optionField;

    /** 列表的合并方式, 支持auto/append/prepend/override **/
    private MergeMode listMergeMode;
    /** 列表中对象的唯一性识别字段列表 **/
    private List<String> listItemKeys;
    /** 列表中对象的排序方式 **/
    private Orderings listOrderBy;
    /** 强制覆盖为空值的特殊值 (可为空) **/
    private List<String> forceNullValues;
    /** 忽略字段匹配规则 **/
    private StringMatcher ignoreFieldMatcher;
    /** 定制化规则 **/
    private Customization customization;

    /** 构造函数 **/
    public MapMergeOptions(MergeRegistry registry) {
        this.registry = registry;
    }

    @Override
    public MapMergeOptions copy() {
        MapMergeOptions instance = new MapMergeOptions(registry);
        this.copyTo(instance);
        return instance;
    }

    /** 将当前对象的属性复制给目标对象 **/
    protected void copyTo(MapMergeOptions target) {
        target.listMergeMode = this.listMergeMode;
        target.listItemKeys = ConvertTools.deepCopyObject(this.listItemKeys);
        target.listOrderBy = this.listOrderBy;
        target.optionField = this.optionField;
        target.forceNullValues = ConvertTools.deepCopyObject(this.forceNullValues);
        target.ignoreFieldMatcher = this.ignoreFieldMatcher;
    }

    /** 作为全局配置对象使用时, 可调用此方法锁定为不可修改状态 **/
    public MapMergeOptions lockToUnmodifiable() {
        this.modifyStatus.lockToUnmodifiable();
        return this;
    }

    @Override
    public void insertInto(List<?> list) {
        MergeUtils utils = registry.getMergeUtils();
        utils.insertMergeOptions(list, optionField, this);
    }

    /** 判断是不是合并选项 **/
    @Override
    public boolean isMergeOptions(Object object) {
        return object instanceof Map && ((Map<?, ?>) object).containsKey(optionField);
    }

    /** 获取列表的合并方式 **/
    @Override
    public MergeMode getListMergeMode() {
        return listMergeMode;
    }

    /** 设置列表的合并方式 **/
    @Override
    public MapMergeOptions setListMergeMode(MergeMode listMergeMode) {
        this.modifyStatus.checkModifiable();
        this.listMergeMode = listMergeMode;
        return this;
    }

    /** 设置列表的合并方式 **/
    @Override
    public MapMergeOptions setListMergeMode(String mode) {
        this.modifyStatus.checkModifiable();
        this.listMergeMode = MergeMode.of(mode);
        return this;
    }

    /** 获取列表中对象的唯一性识别字段列表 **/
    @Override
    public List<String> getListItemKeys() {
        return listItemKeys;
    }

    /** 设置列表中对象的唯一性识别字段列表 **/
    @Override
    public MapMergeOptions setListItemKeys(String... listItemKeys) {
        this.modifyStatus.checkModifiable();
        if (listItemKeys == null) {
            this.listItemKeys = null;
        } else {
            List<String> list = ConvertTools.toList(listItemKeys);
            this.setListItemKeys(list);
        }
        return this;
    }

    /** 设置列表中对象的唯一性识别字段列表 **/
    @Override
    public MapMergeOptions setListItemKeys(List<String> listItemKeys) {
        this.modifyStatus.checkModifiable();
        if (VerifyTools.isNotBlank(listItemKeys) && VerifyTools.isAnyBlank(listItemKeys.toArray())) {
            throw new FormFieldException("keys", ResultCode.PARAMETER_IS_REQUIRED)
                    .setDetails("keys item must not be null.");
        }
        this.listItemKeys = listItemKeys;
        return this;
    }

    /** 增加列表中对象的唯一性识别字段列表 **/
    @Override
    public MapMergeOptions addListItemKeys(String... keys) {
        this.modifyStatus.checkModifiable();
        if (VerifyTools.isBlank(keys)) {
            return this;
        }
        if (this.listItemKeys == null) {
            this.listItemKeys = new ArrayList<>();
        }
        this.listItemKeys.addAll(Arrays.asList(keys));
        return this;
    }

    /** 获取列表中对象的排序方式 **/
    @Override
    public Orderings getListOrderBy() {
        return listOrderBy;
    }

    /** 设置列表中对象的排序方式 **/
    @Override
    public MapMergeOptions setListOrderBy(Orderings listOrderBy) {
        this.modifyStatus.checkModifiable();
        this.listOrderBy = listOrderBy;
        return this;
    }

    /** 设置列表中对象的排序方式 **/
    @Override
    public MapMergeOptions setListOrderBy(String orderBy) {
        this.modifyStatus.checkModifiable();
        this.listOrderBy = Orderings.of(orderBy);
        return this;
    }

    /** 获取选项字段名 **/
    @Override
    public String getOptionField() {
        return optionField;
    }

    /** 设置选项字段名 **/
    @Override
    public MapMergeOptions setOptionField(String optionField) {
        this.modifyStatus.checkModifiable();
        this.optionField = optionField;
        return this;
    }

    /** 设置默认的选项字段名 **/
    @Override
    public MapMergeOptions setOptionFieldDefaults() {
        this.modifyStatus.checkModifiable();
        this.optionField = MapMerger.OPTION_FIELD;
        return this;
    }

    /** 获取强制覆盖为空值的特殊值 **/
    @Override
    public List<String> getForceNullValues() {
        return forceNullValues;
    }

    /** 设置强制覆盖为空值的特殊值 **/
    @Override
    public MapMergeOptions setForceNullValues(List<String> forceNullValues) {
        this.modifyStatus.checkModifiable();
        this.forceNullValues = forceNullValues;
        return this;
    }

    /** 增加强制覆盖为空值的特殊值 **/
    @Override
    public MapMergeOptions addForceNullValues(String... forceNullValues) {
        this.modifyStatus.checkModifiable();
        if (VerifyTools.isBlank(forceNullValues)) {
            return this;
        }
        if (this.forceNullValues == null) {
            this.forceNullValues = new ArrayList<>();
        }
        this.forceNullValues.addAll(Arrays.asList(forceNullValues));
        return this;
    }

    /** 设置默认的强制覆盖为空值的特殊值 **/
    @Override
    public MapMergeOptions setForceNullDefaults() {
        this.modifyStatus.checkModifiable();
        this.forceNullValues = new ArrayList<>(Arrays.asList("NULL", "null"));
        return this;
    }

    /** 判断是否为强制覆盖为空值的特殊值 **/
    @Override
    public boolean isForceNullValue(Object value) {
        return forceNullValues != null && value != null && forceNullValues.contains(value.toString());
    }

    /** 获取忽略字段匹配规则 **/
    @Override
    public StringMatcher getIgnoreFieldMatcher() {
        return ignoreFieldMatcher;
    }

    /** 设置忽略字段匹配规则 **/
    @Override
    public MapMergeOptions setIgnoreFieldMatcher(StringMatcher ignoreFieldMatcher) {
        this.modifyStatus.checkModifiable();
        this.ignoreFieldMatcher = ignoreFieldMatcher;
        return this;
    }

    @Override
    public Customization getCustomization() {
        return customization;
    }

    @Override
    public MergeOptions setCustomization(Customization customization) {
        this.customization = customization;
        return this;
    }

    /** 根据字符串转换为合并选项对象 **/
    @Override
    public MapMergeOptions create(String string) {
        return copyWith(string);
    }

    /** 根据Map转换为合并选项对象 **/
    @Override
    public MapMergeOptions create(Map<String, Object> map) {
        return copyWith(map);
    }

    @Override
    public MapMergeOptions copyWith(String string) {
        MergeUtils utils = registry.getMergeUtils();
        Map<String, Object> map = utils.optionsWith(string);
        return copyWith(map);
    }

    @Override
    public MapMergeOptions copyWith(Map<String, Object> map) {
        MapMergeOptions result = this.copy();
        if (VerifyTools.isBlank(map)) {
            return result;
        }
        String mode = MapTools.getString(map, "mode");
        if (VerifyTools.isNotBlank(mode)) {
            result.setListMergeMode(mode);
        }
        String keys = MapTools.getString(map, "keys||key");
        if (VerifyTools.isNotBlank(keys)) {
            result.setListItemKeys(StringTools.splits(keys, '+'));
        }
        String orderBy = MapTools.getString(map, "orderBy");
        if (VerifyTools.isNotBlank(orderBy)) {
            result.setListOrderBy(orderBy);
        }
        List<String> nullValues = MapTools.getStrings(map, "nullValue||forceNullValue");
        if (VerifyTools.isNotBlank(nullValues)) {
            result.setForceNullValues(nullValues);
        }
        String ignoreFields = MapTools.getString(map, "ignoreField||ignoreFields");
        if (VerifyTools.isNotBlank(ignoreFields)) {
            StringMatcher matcher = StringMatcherParsers.simple()
                    .parseMatchers(ignoreFields, LogicType.OR, "equals");
            result.setIgnoreFieldMatcher(matcher);
        }
        return result;
    }

    @Override
    public Map<String, Object> exportAsMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        if (VerifyTools.isNotBlank(listMergeMode)) {
            map.put("mode", listMergeMode.name().toLowerCase());
        }
        if (listItemKeys != null && listItemKeys.size() == 1) {
            map.put("key", listItemKeys.get(0));
        } else if (listItemKeys != null && listItemKeys.size() > 1) {
            map.put("keys", ConvertTools.joinToString(listItemKeys, '+'));
        }
        if (VerifyTools.isNotBlank(listOrderBy)) {
            map.put("orderBy", listOrderBy.toString());
        }
        if (VerifyTools.isNotBlank(forceNullValues)) {
            map.put("nullValue", ConvertTools.joinToString(forceNullValues));
        }
        // if (VerifyTools.isNotBlank(ignoreFieldMatcher)) {
        //     map.put("ignoreField", ignoreFieldMatcher.toString());
        // }
        return map;
    }

    /** 合并选项查找类 **/
    public static class Finder implements MergeOptions.Finder {

        private final MapMergeRegistry registry;

        public Finder(MapMergeRegistry registry) {
            this.registry = registry;
        }

        /** 从数组中查找合并选项 (如果找不到就返回this) **/
        @Override
        public MergeOptions findMergeOptions(String fieldPath, List<?> a, List<?> b, MergeOptions defaults) {
            String optionField = defaults == null ? null : defaults.getOptionField();
            if (VerifyTools.isBlank(optionField)) {
                return defaults;
            }
            MergeUtils utils = registry.getMergeUtils();
            Map<String, Object> aOptions = utils.findMergeOptions(fieldPath, a, optionField);
            Map<String, Object> bOptions = utils.findMergeOptions(fieldPath, b, optionField);
            if (VerifyTools.isAllBlank(aOptions, bOptions)) {
                return defaults;
            }
            return defaults.copyWith(aOptions).copyWith(bOptions);
        }

        /** 从map中查找合并选项 (如果找不到就返回this) **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        @Override
        public MergeOptions findMergeOptions(String fieldPath, List<?> list, MergeOptions defaults) {
            String optionField = defaults == null ? null : defaults.getOptionField();
            if (VerifyTools.isBlank(optionField)) {
                return defaults;
            }
            MergeUtils utils = registry.getMergeUtils();
            Map<String, Object> newer = utils.findMergeOptions(fieldPath, list, optionField);
            if (VerifyTools.isBlank(newer)) {
                return defaults;
            } else {
                return defaults.copyWith(newer);
            }
        }
    }

}