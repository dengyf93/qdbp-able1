package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库Update条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbUpdateForStartBase<T> extends DbUpdateBase<T> {

    private final DbUpdateForStartCore<T> start;
    protected final SkipType skipType;

    protected DbUpdateForStartBase(DbUpdateForStartCore<T> start, SkipType skipType) {
        super(start.root, start.items);
        this.start = start;
        this.skipType = skipType;
    }

    public DbUpdateForFieldCore<T> set(String fieldName) {
        return new DbUpdateForFieldCore<>(start, skipType, fieldName);
    }

}
