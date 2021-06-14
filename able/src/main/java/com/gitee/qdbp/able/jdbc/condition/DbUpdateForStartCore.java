package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库Update条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbUpdateForStartCore<T> extends DbUpdateBase<T> {

    public DbUpdateForStartCore(T root, DbItems items) {
        super(root, items);
    }

    public T end() {
        return root;
    }

    public DbUpdateForFieldCore<T> set(String fieldName) {
        return new DbUpdateForFieldCore<>(this, fieldName);
    }

    /**
     * 只有当判断条件为true时才添加查询条件
     * 
     * @param ifValue 判断条件
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartBase<T> ifTrue(boolean ifValue) {
        return new DbUpdateForStartBase<T>(this, ifValue ? SkipType.NONE : SkipType.SKIP);
    }

    /**
     * 只有当目标值不为空时才添加查询条件
     * 
     * @param value 目标值
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartBase<T> ifHasValue(Object value) {
        return new DbUpdateForStartBase<>(this, InnerUtils.isBlank(value) ? SkipType.SKIP : SkipType.NONE);
    }

    /**
     * 只有当字段值不为空时才添加查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartByField<T> ifHasValue() {
        return new DbUpdateForStartByField<>(this, SkipType.BLANK_VALUE);
    }
}
