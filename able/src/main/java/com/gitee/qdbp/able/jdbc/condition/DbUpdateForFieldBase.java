package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库更新条件容器
 *
 * @author zhaohuihua
 * @version 20210606
 */
public class DbUpdateForFieldBase<T> extends DbUpdateBase<T> {

    protected final DbUpdateForStartCore<T> start;
    private final SkipType skipType;
    private final String fieldName;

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

    /** SET fieldName = :fieldValue **/
    public DbUpdateForStartCore<T> to(Object fieldValue) {
        return this.on(null, fieldValue);
    }

    /** SET fieldName = fieldName + :fieldValue **/
    public DbUpdateForStartCore<T> add(Object fieldValue) {
        return this.on("Add", fieldValue);
    }

    /**
     * 自定义条件
     * 
     * @param operate 操作符
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartCore<T> when(String operate, Object fieldValue) {
        return this.on(operate, fieldValue);
    }
}
