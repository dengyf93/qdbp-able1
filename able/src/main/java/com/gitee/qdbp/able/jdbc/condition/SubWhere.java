package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.enums.MatchType;
import com.gitee.qdbp.able.jdbc.base.LogicCondition;
import com.gitee.qdbp.able.jdbc.base.MatchCondition;

/**
 * 子查询条件
 *
 * @author zhaohuihua
 * @version 190205
 */
public class SubWhere extends DbWhere implements LogicCondition, MatchCondition {

    /** SerialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 逻辑联连类型: AND / OR **/
    private LogicType logicType;
    /** 匹配模式 **/
    private MatchType matchType;

    protected SubWhere() {
    }

    protected SubWhere(LogicType logicType, MatchType matchType) {
        this.logicType = logicType;
        this.matchType = matchType;
    }

    /** 逻辑联连类型: AND / OR **/
    @Override
    public LogicType getLogicType() {
        return logicType;
    }

    /** 逻辑联连类型: AND / OR **/
    public void setLogicType(LogicType logicType) {
        this.logicType = logicType;
    }

    /** 匹配模式 **/
    @Override
    public MatchType getMatchType() {
        return matchType;
    }

    /** 匹配模式 **/
    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    /** {@inheritDoc} **/
    @Override
    public SubWhere copy() {
        SubWhere copies = newCopies();
        this.copyTo(copies);
        return copies;
    }

    protected void copyTo(SubWhere copies) {
        super.copyTo(copies);
        copies.logicType = this.logicType;
        copies.matchType = this.matchType;
    }

    /** {@inheritDoc} **/
    @Override
    protected SubWhere newCopies() {
        if (this.getClass() == SubWhere.class) { // 当前类
            return new SubWhere();
        } else { // 子类
            try {
                return this.getClass().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("CloneNotSupported, FailedToInvokeDefaultConstructor.");
            }
        }
    }
}
