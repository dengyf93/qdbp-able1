package com.gitee.qdbp.tools.excel.json;

/**
 * 一对一合并, 将子数据所有字段合并至主数据, 如下示例的主数据会具有子数据的所有字段
 *
 * @author zhaohuihua
 * @version 181101
 */
public class MergeToField extends MergeMetadata {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

//    /**
//     * 将当前对象字段复制给目标对象
//     *
//     * @param instance 目标对象
//     */
//    public void copyTo(XMetadata instance) {
//        super.copyTo(instance);
//        if (instance instanceof MergeToField) {
//        }
//    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public MergeToField copy() {
        MergeToField instance = new MergeToField();
        this.copyTo(instance);
        return instance;
    }
}
