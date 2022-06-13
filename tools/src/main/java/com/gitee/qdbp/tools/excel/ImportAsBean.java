package com.gitee.qdbp.tools.excel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.alibaba.fastjson.JSONException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.tools.excel.model.RowInfo;
import com.gitee.qdbp.tools.utils.JsonTools;

/**
 * Excel内容导入为JavaBean
 *
 * @author zhaohuihua
 * @version 20220612
 */
public class ImportAsBean<T> extends ImportCallback {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    private final Class<T> beanClass;
    private final List<T> contents = new ArrayList<>();

    /**
     * 构造函数
     *
     * @param beanClass Bean的类型
     */
    public ImportAsBean(Class<T> beanClass) {
        this.beanClass = beanClass;
    }

    /**
     * 从Excel导入的内容
     * @return JavaBean列表
     */
    public List<T> getContents() {
        return contents;
    }

    @Override
    public void callback(Map<String, Object> map, RowInfo row) throws ServiceException {
        try {
            T bean = JsonTools.mapToBean(map, beanClass);
            contents.add(bean);
        } catch (JSONException e) {
            throw new ServiceException(ExcelErrorCode.EXCEL_DATA_FORMAT_ERROR, e);
        }
    }
}
