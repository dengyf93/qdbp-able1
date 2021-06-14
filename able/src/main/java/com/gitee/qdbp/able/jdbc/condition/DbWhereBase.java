package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.enums.MatchType;
import com.gitee.qdbp.able.jdbc.base.WhereCondition;
import com.gitee.qdbp.able.jdbc.condition.DbWhere.SubCondition;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * DbField收集器
 *
 * @author zhaohuihua
 * @version 20210606
 */
abstract class DbWhereBase<T> {

    protected T root;
    protected DbItems items;

    protected DbWhereBase(T root, DbItems items) {
        this.root = root;
        this.items = items;
    }

    /**
     * 增加条件
     * 
     * @param condition 条件
     */
    protected void put(DbField condition) {
        VerifyTools.requireNonNull(condition, "condition");
        if (condition instanceof LogicField) {
            this.items.put(condition);
        } else {
            this.items.put(new LogicField(LogicType.AND, condition));
        }
    }

    /**
     * 增加条件
     * 
     * @param fieldName 字段名称
     * @param operate 操作符
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    protected void put(LogicType logicType, String fieldName, String operate, Object... fieldValues) {
        LogicField condition = LogicField.of(logicType, fieldName, operate, fieldValues);
        this.items.put(condition);
    }

    /**
     * 增加子查询条件
     * 
     * @param logicType 逻辑类型 AND还是OR
     * @param matchType 匹配类型 正向匹配还是反向匹配
     * @param condition 条件构造器
     * @return 返回后续流式操作对象
     */
    protected void put(LogicType logicType, MatchType matchType, SubCondition condition) {
        SubWhere where = new SubWhere(logicType, matchType);
        condition.build(where);
        this.items.put(where);
    }

    /**
     * 增加自定义查询条件
     * 
     * @param logicType 逻辑类型 AND还是OR
     * @param matchType 匹配类型 正向匹配还是反向匹配
     * @param condition 条件对象
     * @return 返回后续流式操作对象
     */
    protected void put(LogicType logicType, MatchType matchType, WhereCondition condition) {
        BizCondition bizCondition = new BizCondition(logicType, matchType, condition);
        this.items.put(bizCondition);
    }
}
