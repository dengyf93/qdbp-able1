package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库更新条件容器
 *
 * @author zhaohuihua
 * @version 20210606
 */
public class DbUpdateForFieldCore<T> extends DbUpdateForFieldBase<T> {

    public DbUpdateForFieldCore(DbUpdateForStartCore<T> start, String fieldName) {
        super(start, SkipType.NONE, fieldName);
    }

    protected DbUpdateForFieldCore(DbUpdateForStartCore<T> start, SkipType skipType, String fieldName) {
        super(start, skipType, fieldName);
    }

    /** SET :fieldName = NULL **/
    public DbUpdateForStartCore<T> toNull() {
        return this.on("ToNull", null);
    }
}
