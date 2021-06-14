package com.gitee.qdbp.able.jdbc.condition;

/**
 * 数据库更新条件容器
 *
 * @author zhaohuihua
 * @version 20210606
 */
abstract class DbUpdateBase<T> {

    protected T root;
    protected DbItems items;

    protected DbUpdateBase(T root, DbItems items) {
        this.root = root;
        this.items = items;
    }

    protected void put(String operate, String fieldName, Object fieldValue) {
        this.items.put(operate, fieldName, fieldValue);
    }
}
