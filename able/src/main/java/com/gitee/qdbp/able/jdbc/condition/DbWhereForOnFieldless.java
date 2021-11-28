package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForOnFieldless<T> extends DbWhereForFieldless<T> {

    public DbWhereForOnFieldless(DbWhereForStartCore<T> start, SkipType skipType) {
        super(start, skipType, LogicType.AND);
    }

    /**
     * AND查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldCore<T> and(String fieldName) {
        return new DbWhereForFieldCore<>(start, skipType, LogicType.AND, fieldName);
    }

    /**
     * OR查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldCore<T> or(String fieldName) {
        return new DbWhereForFieldCore<>(start, skipType, LogicType.OR, fieldName);
    }

    /**
     * OR查询条件
     *
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldless<T> or() {
        return new DbWhereForFieldless<>(start, skipType, LogicType.OR);
    }

    /**
     * 只有当判断条件为true时才添加查询条件
     * 
     * @param ifValue 判断条件
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartContinue<T> ifTrue(boolean ifValue) {
        return new DbWhereForStartContinue<>(start, ifValue ? SkipType.NONE : SkipType.SKIP);
    }

    /**
     * 只有当目标值不为空时才添加查询条件
     * 
     * @param value 目标值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartContinue<T> ifHasValue(Object value) {
        return new DbWhereForStartContinue<>(start, InnerUtils.isBlank(value) ? SkipType.SKIP : SkipType.NONE);
    }

    /**
     * 只有当字段值不为空时才添加查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartByField<T> ifHasValue() {
        return new DbWhereForStartByField<>(start, SkipType.BLANK_VALUE);
    }
}
