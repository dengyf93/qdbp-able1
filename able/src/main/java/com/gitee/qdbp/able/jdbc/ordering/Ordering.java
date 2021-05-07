package com.gitee.qdbp.able.jdbc.ordering;

import java.io.Serializable;

/**
 * 排序信息<br>
 * userName asc<br>
 * userName(pinyin) asc, pluginType=pinyin<br>
 * orderState(decodeBy OrderList) asc, pluginType=decodeBy, pluginParams=OrderList<br>
 *
 * @author zhaohuihua
 * @version 151223
 */
public class Ordering implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 2099951019209473307L;

    /** 排序字段 **/
    private String orderBy;
    /** 排序类型 **/
    private OrderType orderType;
    /** 插件类型 **/
    private String pluginType;
    /** 插件参数 **/
    private String[] pluginParams;

    /** 获取排序字段 **/
    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    /** 设置排序字段 **/
    public String getOrderBy() {
        return orderBy;
    }

    /** 获取排序类型 **/
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    /** 设置排序字段 **/
    public OrderType getOrderType() {
        return orderType != null ? orderType : OrderType.ASC;
    }

    /** 插件类型 **/
    public String getPluginType() {
        return pluginType;
    }

    /** 插件类型 **/
    public void setPluginType(String pluginType) {
        this.pluginType = pluginType;
    }

    /** 插件参数 **/
    public String[] getPluginParams() {
        return pluginParams;
    }

    /** 插件参数 **/
    public void setPluginParams(String[] pluginParams) {
        this.pluginParams = pluginParams;
    }

    @Override
    public String toString() {
        return orderBy + " " + getOrderType();
    }
}
