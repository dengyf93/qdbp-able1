package com.gitee.qdbp.able.jdbc.base;

import com.gitee.qdbp.able.enums.LogicType;

/**
 * 带逻辑类型的条件 AND/OR
 *
 * @author zhaohuihua
 * @version 20201104
 */
public interface LogicCondition {

    LogicType getLogicType();
}
