package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
abstract class DbWhereForStartAbstract<T> extends DbWhereBase<T> {

    protected SkipType skipType;

    protected DbWhereForStartAbstract(T root, DbItems where, SkipType skipType) {
        super(root, where);
        this.skipType = skipType;
    }

    protected abstract DbWhereForStartCore<T> getStartWhere();

    /**
     * AND查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldCore<T> and(String fieldName) {
        return new DbWhereForFieldCore<>(getStartWhere(), skipType, LogicType.AND, fieldName);
    }

    /**
     * OR查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldCore<T> or(String fieldName) {
        return new DbWhereForFieldCore<>(getStartWhere(), skipType, LogicType.OR, fieldName);
    }

    /**
     * AND查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldless<T> and() {
        return new DbWhereForFieldless<>(getStartWhere(), skipType, LogicType.AND);
    }

    /**
     * OR查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldless<T> or() {
        return new DbWhereForFieldless<>(getStartWhere(), skipType, LogicType.OR);
    }
}
