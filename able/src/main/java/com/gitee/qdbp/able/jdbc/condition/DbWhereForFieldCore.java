package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForFieldCore<T> extends DbWhereForFieldBase<T> {

    public DbWhereForFieldCore(DbWhereForStartCore<T> parent, SkipType skipType, LogicType logicType, String fieldName) {
        super(parent, skipType, logicType, fieldName);
    }

    /**
     * IS NULL条件<br>
     * [SQL] AND fieldName IS NULL
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> isNull() {
        return this.on("is null");
    }

    /**
     * IS NOT NULL条件<br>
     * [SQL] AND fieldName IS NOT NULL
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> isNotNull() {
        return this.on("is not null");
    }

}
