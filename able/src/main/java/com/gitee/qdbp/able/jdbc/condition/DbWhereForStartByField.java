package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForStartByField<T> extends DbWhereBase<T> {

    protected final DbWhereForStartCore<T> start;
    private final SkipType skipType;

    protected DbWhereForStartByField(DbWhereForStartCore<T> start, SkipType skipType) {
        super(start.root, start.items);
        this.start = start;
        this.skipType = skipType;
    }

    /**
     * AND查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldBase<T> and(String fieldName) {
        return new DbWhereForFieldBase<>(start, skipType, LogicType.AND, fieldName);
    }

    /**
     * OR查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldBase<T> or(String fieldName) {
        return new DbWhereForFieldBase<>(start, skipType, LogicType.OR, fieldName);
    }
}
