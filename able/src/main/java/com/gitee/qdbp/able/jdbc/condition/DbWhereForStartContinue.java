package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForStartContinue<T> extends DbWhereForStartAbstract<T> {

    protected DbWhereForStartCore<T> start;

    protected DbWhereForStartContinue(DbWhereForStartCore<T> start, SkipType skipType) {
        super(start.root, start.items, skipType);
        this.start = start;
    }

    @Override
    protected DbWhereForStartCore<T> getStartWhere() {
        return start;
    }
}
