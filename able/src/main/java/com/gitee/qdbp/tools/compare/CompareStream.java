package com.gitee.qdbp.tools.compare;

import java.util.ArrayList;
import java.util.List;

/**
 * CompareStream
 *
 * @author zhaohuihua
 * @version 20220113
 */
public class CompareStream {
    private final List<CompareItem<?>> items = new ArrayList<>();

    protected CompareStream() {
    }

    /**
     * 升序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @return 返回对象自身用于链式调用
     */
    public <T extends Comparable<T>> CompareStream asc(T o1, T o2) {
        CompareItem<T> item = new CompareItem<T>(o1, o2, true, false);
        this.items.add(item);
        return this;
    }

    /**
     * 升序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @param <T> 对象类型
     * @return 返回对象自身用于链式调用
     */
    public <T extends Comparable<T>> CompareStream asc(T o1, T o2, boolean nullsLow) {
        CompareItem<T> item = new CompareItem<T>(o1, o2, true, nullsLow);
        this.items.add(item);
        return this;
    }

    /**
     * 降序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @return 返回对象自身用于链式调用
     */
    public <T extends Comparable<T>> CompareStream desc(T o1, T o2) {
        CompareItem<T> item = new CompareItem<T>(o1, o2, false, false);
        this.items.add(item);
        return this;
    }

    /**
     * 降序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @return 返回对象自身用于链式调用
     */
    public <T extends Comparable<T>> CompareStream desc(T o1, T o2, boolean nullsLow) {
        CompareItem<T> item = new CompareItem<T>(o1, o2, false, false);
        this.items.add(item);
        return this;
    }

    /**
     * 逐一比较对象, 遇到首个不为0的结果就返回
     *
     * @return 小于返回1/等于返回0/大于返回-1
     */
    public int compare() {
        for (CompareItem<?> item : items) {
            int result = item.compare();
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    private static class CompareItem<T extends Comparable<T>> {
        private final T o1;
        private final T o2;
        private final boolean ascending;
        private final boolean nullsLow;

        private CompareItem(T o1, T o2, boolean ascending, boolean nullsLow) {
            this.o1 = o1;
            this.o2 = o2;
            this.ascending = ascending;
            this.nullsLow = nullsLow;
        }

        public int compare() {
            return CompareTools.compare(o1, o2, ascending, nullsLow);
        }
    }
}
