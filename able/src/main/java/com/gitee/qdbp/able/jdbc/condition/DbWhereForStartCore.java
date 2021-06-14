package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForStartCore<T> extends DbWhereForStartAbstract<T> {

    protected T root;

    public DbWhereForStartCore(T root, DbItems items) {
        super(root, items, SkipType.NONE);
    }

    @Override
    protected DbWhereForStartCore<T> getStartWhere() {
        return this;
    }

    public T end() {
        return root;
    }

    /**
     * 只有当判断条件为true时才添加查询条件
     * 
     * @param ifValue 判断条件
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartContinue<T> ifTrue(boolean ifValue) {
        return new DbWhereForStartContinue<T>(this, ifValue ? SkipType.NONE : SkipType.SKIP);
    }

    /**
     * 只有当目标值不为空时才添加查询条件
     * 
     * @param value 目标值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartContinue<T> ifHasValue(Object value) {
        return new DbWhereForStartContinue<>(this, InnerUtils.isBlank(value) ? SkipType.SKIP : SkipType.NONE);
    }

    /**
     * 只有当字段值不为空时才添加查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartByField<T> ifHasValue() {
        return new DbWhereForStartByField<>(this, SkipType.BLANK_VALUE);
    }
}
