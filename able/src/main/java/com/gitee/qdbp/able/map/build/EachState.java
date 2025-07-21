package com.gitee.qdbp.able.map.build;

/**
 * 数组迭代状态
 *
 * @author zhaohuihua
 * @version 20250720
 */
class EachState {
    /** 当前序号 **/
    private final int index;
    /** 迭代总次数 **/
    private final int total;

    public EachState(int index, int total) {
        this.index = index;
        this.total = total;
    }

    /** 从0开始的序号 **/
    public int getIndex() {
        return index;
    }

    /** 从1开始的序号 **/
    public int getPosition() {
        return this.index + 1;
    }

    /** 迭代总次数 **/
    public int getTotal() {
        return total;
    }

    /** 是不是第1次迭代 **/
    public boolean isFirst() {
        return this.index <= 0;
    }

    /** 是不是最后1次迭代 **/
    public boolean isLast() {
        return this.index >= this.total - 1;
    }
}
