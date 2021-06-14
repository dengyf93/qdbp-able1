package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.enums.MatchType;
import com.gitee.qdbp.able.jdbc.base.WhereCondition;
import com.gitee.qdbp.able.jdbc.condition.DbWhere.SubCondition;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForFieldless<T> extends DbWhereBase<T> {

    protected DbWhereForStartCore<T> start;
    protected SkipType skipType;
    protected LogicType logicType;

    protected DbWhereForFieldless(DbWhereForStartCore<T> start, SkipType skipType, LogicType logicType) {
        super(start.root, start.items);
        this.start = start;
        this.skipType = skipType;
        this.logicType = logicType;
    }

    /**
     * 子查询条件
     * 
     * @param logicType 逻辑类型 AND还是OR
     * @param matchType 匹配类型 正向匹配还是反向匹配
     * @param condition 条件构造器
     * @return 返回后续流式操作对象
     */
    protected DbWhereForStartCore<T> on(MatchType matchType, SubCondition condition) {
        if (skipType == SkipType.NONE || skipType == SkipType.BLANK_VALUE && condition != null) {
            this.put(logicType, matchType, condition);
        }
        return start;
    }

    /**
     * 自定义查询条件
     * 
     * @param condition 条件对象
     * @param logicType 逻辑类型 AND还是OR
     * @param matchType 匹配类型 正向匹配还是反向匹配
     * @return 返回后续流式操作对象
     */
    protected DbWhereForStartCore<T> on(MatchType matchType, WhereCondition condition) {
        if (skipType == SkipType.NONE || skipType == SkipType.BLANK_VALUE && condition != null) {
            this.put(logicType, matchType, condition);
        }
        return start;
    }

    /**
     * 子查询条件<pre>
    // [SQL] AND ( USER_NAME LIKE '%'||keyword||'%' OR REAL_NAME LIKE '%'||keyword||'%' )
    where.and().subCondition(new SubCondition() { // 子条件
        public void build(DbWhere w) {
            w.on("userName").like(entity.getKeyword())
                .or("realName").like(entity.getKeyword());
        }
    });
    // JDK8
    where.and().subCondition((w) -> { // 子条件
        w.on("userName").like(entity.getKeyword())
            .or("realName").like(entity.getKeyword());
    });</pre>
     * 
     * @param condition 条件构造器
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> subCondition(SubCondition condition) {
        return this.on(MatchType.Positive, condition);
    }

    /**
     * 否定子查询条件<pre>
    // [SQL] AND NOT ( USER_NAME LIKE '%'||keyword||'%' OR REAL_NAME LIKE '%'||keyword||'%' )
    where.and().notSubCondition(new SubCondition() { // 子条件
        public void build(DbWhere w) {
            w.on("userName").like(entity.getKeyword())
                .or("realName").like(entity.getKeyword());
        }
    });
    // JDK8
    where.and().notSubCondition((w) -> { // 子条件
        w.onLike("userName", entity.getKeyword())
            .orLike("realName", entity.getKeyword());
    });</pre>
     * 
     * @param condition 条件构造器
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notSubCondition(SubCondition condition) {
        return this.on(MatchType.Negative, condition);
    }

    /**
     * 自定义查询条件
     * 
     * @param condition 条件对象
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> bizCondition(WhereCondition condition) {
        return this.on(MatchType.Positive, condition);
    }

    /**
     * 自定义查询条件
     * 
     * @param condition 条件对象
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notBizCondition(WhereCondition condition) {
        return this.on(MatchType.Negative, condition);
    }
}
