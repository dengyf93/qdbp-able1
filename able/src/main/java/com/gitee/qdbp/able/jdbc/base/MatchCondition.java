package com.gitee.qdbp.able.jdbc.base;

import com.gitee.qdbp.able.enums.MatchType;

/**
 * 带匹配类型的条件 肯定/否定
 *
 * @author zhaohuihua
 * @version 20201104
 */
public interface MatchCondition {

    MatchType getMatchType();
}
