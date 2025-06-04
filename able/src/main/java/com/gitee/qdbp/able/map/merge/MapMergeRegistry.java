package com.gitee.qdbp.able.map.merge;

import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeOptions;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeRegistry;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeUtils;
import com.gitee.qdbp.able.map.merge.MapMerger.RetrievalStrategy;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 合并工具的注册中心
 *
 * @author zhaohuihua
 * @version 20250531
 */
public class MapMergeRegistry implements MergeRegistry {

    /** 默认实例 **/
    public static final MapMergeRegistry defaults = new MapMergeRegistry();

    private final ModifyStatus modifyStatus = new ModifyStatus();

    /** 简单的合并选项 **/
    private final MergeOptions simpleOptions;
    /** 用于配置项的合并选项 **/
    private final MergeOptions configOptions;

    /** 合并工具类 **/
    private MergeUtils mergeUtils;
    /** 取值策略 **/
    private RetrievalStrategy retrievalStrategy;
    /** 合并选项查找类 **/
    private MergeOptions.Finder mergeOptionFinder;
    /** 默认的选项查找类 **/
    private MergeOptions.Finder defaultOptionFinder;

    public MapMergeRegistry() {
        this.simpleOptions = new MapMergeOptions(this).lockToUnmodifiable();
        this.configOptions = new MapMergeOptions(this)
                .setOptionFieldDefaults().setForceNullDefaults().lockToUnmodifiable();
    }

    @Override
    public RetrievalStrategy getRetrievalStrategy() {
        return retrievalStrategy != null ? retrievalStrategy : MapRetrievalStrategy.defaults;
    }

    @Override
    public MapMergeRegistry setRetrievalStrategy(RetrievalStrategy strategy) {
        this.modifyStatus.checkModifiable();
        this.retrievalStrategy = strategy;
        return this;
    }

    @Override
    public MergeUtils getMergeUtils() {
        return mergeUtils != null ? mergeUtils : MapMergeUtils.defaults;
    }

    @Override
    public MapMergeRegistry setMergeUtils(MergeUtils utils) {
        this.modifyStatus.checkModifiable();
        this.mergeUtils = utils;
        return this;
    }

    @Override
    public MergeOptions.Finder getMergeOptionFinder() {
        if (mergeOptionFinder != null) {
            return mergeOptionFinder;
        } else if (defaultOptionFinder != null) {
            return defaultOptionFinder;
        } else {
            defaultOptionFinder = new MapMergeOptions.Finder(this);
            return defaultOptionFinder;
        }
    }

    @Override
    public MapMergeRegistry setMergeOptionFinder(MergeOptions.Finder finder) {
        this.modifyStatus.checkModifiable();
        this.mergeOptionFinder = finder;
        return this;
    }

    @Override
    public MergeOptions getSimpleOptions() {
        return this.simpleOptions;
    }

    @Override
    public MergeOptions getConfigOptions() {
        return this.configOptions;
    }

    @Override
    public MapMergeRegistry lockToUnmodifiable() {
        this.modifyStatus.lockToUnmodifiable();
        return this;
    }

    @Override
    public MapMergeRegistry copy() {
        MapMergeRegistry instance = new MapMergeRegistry();
        instance.mergeUtils = ConvertTools.tryCopyObject(mergeUtils);
        instance.retrievalStrategy = ConvertTools.tryCopyObject(retrievalStrategy);
        instance.mergeOptionFinder = ConvertTools.tryCopyObject(mergeOptionFinder);
        return instance;
    }
}
