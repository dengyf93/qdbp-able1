package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.enums.MatchType;
import com.gitee.qdbp.able.jdbc.base.DbCondition;
import com.gitee.qdbp.able.jdbc.base.LogicCondition;
import com.gitee.qdbp.able.jdbc.base.MatchCondition;
import com.gitee.qdbp.able.jdbc.base.WhereCondition;

/**
 * 自定义条件
 *
 * @author zhaohuihua
 * @version 20210613
 */
public class BizCondition implements DbCondition, LogicCondition, MatchCondition {

    private final WhereCondition condition;
    /** 逻辑联连类型: AND / OR **/
    private final LogicType logicType;
    /** 匹配模式 **/
    private final MatchType matchType;

    public BizCondition(LogicType logicType, MatchType matchType, WhereCondition condition) {
        this.condition = condition;
        this.logicType = logicType;
        this.matchType = matchType;
    }

    public WhereCondition getWhereCondition() {
        return condition;
    }

    /** 逻辑联连类型: AND / OR **/
    @Override
    public LogicType getLogicType() {
        return logicType;
    }

    /** 匹配模式 **/
    @Override
    public MatchType getMatchType() {
        return matchType;
    }

    @Override
    public boolean isEmpty() {
        return condition == null ? true : condition.isEmpty();
    }
}
