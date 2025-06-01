package com.gitee.qdbp.able.model.entry;

import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * 父容器为Object的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ObjectEntryItem extends BaseEntryItem {

    private final Object object;

    public ObjectEntryItem(Object object, String key, String name, Object value) {
        super(key, name, value);
        this.object = object;
    }

    @Override
    public boolean inCollection() {
        return false;
    }

    @Override
    public void resetValue(Object value) {
        if (object != null) {
            ReflectTools.setFieldValue(object, name, value);
            this.value = value;
        } else {
            throw new ServiceException(ResultCode.UNSUPPORTED_OPERATION)
                    .setDetails("Cannot set field value for null, --> " + key);
        }
    }

}