package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库更新条件容器
 *
 * @author zhaohuihua
 * @version 20210606
 */
public class DbUpdateForFieldBase<T> extends DbUpdateBase<T> {

    protected DbUpdateForStartCore<T> start;
    private SkipType skipType;
    private String fieldName;

    protected DbUpdateForFieldBase(DbUpdateForStartCore<T> start, SkipType skipType, String fieldName) {
        super(start.root, start.items);
        this.start = start;
        this.skipType = skipType;
        this.fieldName = fieldName;
    }

    protected DbUpdateForStartCore<T> on(String operate, Object fieldValue) {
        if (skipType == SkipType.NONE || skipType == SkipType.BLANK_VALUE && !InnerUtils.isBlank(fieldValue)) {
            this.put(operate, fieldName, fieldValue);
        }
        return start;
    }

    /** SET :fieldName = :fieldValue **/
    public DbUpdateForStartCore<T> to(Object fieldValue) {
        return this.on(null, fieldValue);
    }

    /** SET :fieldName = :fieldName + :fieldValue **/
    public DbUpdateForStartCore<T> add(Object fieldValue) {
        return this.on("Add", fieldValue);
    }
}
