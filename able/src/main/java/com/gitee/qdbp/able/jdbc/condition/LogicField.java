package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.jdbc.base.LogicCondition;
import com.gitee.qdbp.tools.utils.VerifyTools;

class LogicField extends DbField implements LogicCondition {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    private final LogicType logicType;

    /** 构造函数 **/
    public LogicField(LogicType logicType) {
        this.logicType = logicType;
    }

    /** 构造函数 **/
    protected LogicField(LogicType logicType, DbField field) {
        super(field.getOperateType(), field.getFieldName(), field.getFieldValue());
        this.logicType = logicType;
    }

    /** 构造函数 **/
    public LogicField(LogicType logicType, String fieldName, Object fieldValue) {
        super(fieldName, fieldValue);
        this.logicType = logicType;
    }

    /** 构造函数 **/
    public LogicField(LogicType logicType, String operateType, String fieldName, Object fieldValue) {
        super(operateType, fieldName, fieldValue);
        this.logicType = logicType;
    }

    @Override
    public LogicType getLogicType() {
        return logicType;
    }

    @Override
    public LogicField copy() {
        LogicType logicType = this.getLogicType();
        String operateType = this.getOperateType();
        String fieldName = this.getFieldName();
        Object fieldValue = this.getFieldValue();
        return new LogicField(logicType, operateType, fieldName, fieldValue);
    }
    
    public static LogicField of(LogicType logicType, String fieldName, String operate, Object... fieldValues) {
        VerifyTools.nvl(fieldName, "fieldName");
        LogicField condition = new LogicField(logicType);
        condition.setFieldName(fieldName);
        condition.setOperateType(operate);
        if (fieldValues != null && fieldValues.length > 0) {
            if (fieldValues.length == 1) {
                condition.setFieldValue(fieldValues[0]);
            } else {
                condition.setFieldValue(fieldValues);
            }
        }
        return condition;
    }
}
