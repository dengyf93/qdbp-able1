package com.gitee.qdbp.tools.excel.condition;

import java.util.List;

/**
 * 单元格值包含指定文本的判断条件
 *
 * @author zhaohuihua
 * @version 181104
 * @deprecated 改为 {@linkplain CellValueCondition}
 */
@Deprecated
public class CellValueContainsTextCondition extends CellValueCondition {

    public CellValueContainsTextCondition() {
    }

    public CellValueContainsTextCondition(Item... items) {
        super(items);
    }

    public CellValueContainsTextCondition(List<Item> items) {
        super(items);
    }

}
