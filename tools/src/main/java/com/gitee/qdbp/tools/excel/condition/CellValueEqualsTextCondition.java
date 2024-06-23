package com.gitee.qdbp.tools.excel.condition;

import java.util.List;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 单元格值等于指定文本的判断条件
 *
 * @author zhaohuihua
 * @version 181104
 * @deprecated 改为 {@linkplain CellValueCondition}
 */
@Deprecated
public class CellValueEqualsTextCondition extends CellValueCondition {

    public CellValueEqualsTextCondition() {
    }

    public CellValueEqualsTextCondition(Item... items) {
        super(items);
    }

    public CellValueEqualsTextCondition(List<Item> items) {
        super(items);
    }

}
