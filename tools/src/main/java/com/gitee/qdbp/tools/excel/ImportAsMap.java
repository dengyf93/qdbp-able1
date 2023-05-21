package com.gitee.qdbp.tools.excel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.excel.model.RowInfo;

/**
 * Excel内容导入为JavaBean
 *
 * @author zhaohuihua
 * @version 20220612
 */
public class ImportAsMap extends ImportCallback {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    private final List<Map<String, Object>> contents = new ArrayList<>();

    /**
     * 从Excel导入的内容
     * @return JavaBean列表
     */
    public List<Map<String, Object>> getContents() {
        return contents;
    }

    @Override
    public void callback(Map<String, Object> map, RowInfo row) {
        contents.add(map);
    }
}
