package com.gitee.qdbp.able.map.build;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldMode;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.VerifyTools;


/**
 * Map构建选项
 *
 * @author zhaohuihua
 * @version 20230725
 */
class MapBuildOptions implements BuildOptions, Serializable {

    private static final long serialVersionUID = -6120823188515897727L;

    private final ModifyStatus modifyStatus = new ModifyStatus();

    /** 配置字段名 **/
    private String optionField;

    /** 字段取值模式 **/
    private FieldMode mode;

    /** 是否填充其他字段 **/
    private Boolean fillElse;

    @Override
    public String getOptionField() {
        return optionField;
    }

    @Override
    public MapBuildOptions setOptionField(String optionField) {
        this.modifyStatus.checkModifiable();
        this.optionField = optionField;
        return this;
    }

    /** 获取字段取值模式 **/
    @Override
    public FieldMode getMode() {
        return mode;
    }

    /** 设置字段取值模式 **/
    @Override
    public MapBuildOptions setMode(FieldMode mode) {
        this.modifyStatus.checkModifiable();
        this.mode = mode;
        return this;
    }

    /** 获取是否填充其他字段 **/
    @Override
    public Boolean getFillElse() {
        return fillElse;
    }

    /** 设置是否填充其他字段 **/
    @Override
    public MapBuildOptions setFillElse(Boolean fillElse) {
        this.modifyStatus.checkModifiable();
        this.fillElse = fillElse;
        return this;
    }

    /** 作为全局配置对象使用时, 可调用此方法锁定为不可修改状态 **/
    public MapBuildOptions lockToUnmodifiable() {
        this.modifyStatus.lockToUnmodifiable();
        return this;
    }

    @Override
    public MapBuildOptions copy() {
        MapBuildOptions options = new MapBuildOptions();
        options.setMode(mode);
        options.setFillElse(fillElse);
        return options;
    }

    /** 根据指定的参数复制对象 **/
    @Override
    public MapBuildOptions copyWith(Map<String, Object> map) {
        MapBuildOptions options = this.copy();
        if (map.containsKey("mode")) {
            FieldMode mode = FieldMode.of(MapTools.getString(map, "mode"));
            if (mode != null) {
                options.setMode(mode);
            }
        }
        if (map.containsKey("fillElse")) {
            Boolean fillElse = MapTools.getValue(map, "fillElse", Boolean.class);
            if (fillElse != null) {
                options.setFillElse(fillElse);
            }
        }
        return options;
    }

    /**
     * 根据字段取值模式返回实体映射选项
     *
     * @param mode 字段取值模式
     * @return 实体映射选项
     */
    public static MapBuildOptions valueOf(FieldMode mode) {
        return new MapBuildOptions().setMode(mode);
    }

    /**
     * 构建选项解析类
     *
     * @author zhaohuihua
     * @version 20250523
     */
    public static class Finder implements BuildOptions.Finder {

        /** 默认实例 **/
        public static final Finder defaults = new Finder();

        /** 从模板中查找构建选项, 如果不存在则返回defaults **/
        @Override
        public BuildOptions findBuildOptions(Map<String, Object> template, BuildOptions defaults) {
            String optionField = defaults == null ? null : defaults.getOptionField();
            String key = VerifyTools.nvl(optionField, MapBuilder.OPTION_FIELD);
            Object value = MapTools.getValue(template, key);
            Map<String, Object> newer = null;
            if (value instanceof String) {
                newer = new LinkedHashMap<>();
                newer.put("mode", value);
            } else if (value instanceof Map) {
                newer = MapTools.toJsonMap((Map<?, ?>) value);
            }
            if (VerifyTools.isBlank(newer)) {
                return defaults;
            } else {
                return (defaults != null ? defaults : BuildOptions.MODE_A).copyWith(newer);
            }
        }
    }

}