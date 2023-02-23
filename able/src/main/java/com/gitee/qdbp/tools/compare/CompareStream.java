package com.gitee.qdbp.tools.compare;

import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.able.function.BaseFunction;

/**
 * 流式比较容器
 *
 * @author zhaohuihua
 * @version 20220113
 */
public class CompareStream {
    private final List<CompareItem> items = new ArrayList<>();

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
        this.items.add(new CompareItemForObject<>(o1, o2, true, false));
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
        this.items.add(new CompareItemForObject<>(o1, o2, true, nullsLow));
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
        this.items.add(new CompareItemForObject<>(o1, o2, false, false));
        return this;
    }

    /**
     * 降序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @param <T> 对象类型
     * @return 返回对象自身用于链式调用
     */
    public <T extends Comparable<T>> CompareStream desc(T o1, T o2, boolean nullsLow) {
        this.items.add(new CompareItemForObject<>(o1, o2, false, false));
        return this;
    }

    /**
     * 先进行计算, 再对计算结果升序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param function 计算函数 (先对o1,o2进行计算再比较)
     * @param <T> 对象类型
     * @param <C> 中间计算结果类型
     * @return 返回对象自身用于链式调用
     */
    public <T, C extends Comparable<C>> CompareStream asc(T o1, T o2, BaseFunction<T, C> function) {
        this.items.add(new CompareItemForFunction<>(o1, o2, true, false, function));
        return this;
    }

    /**
     * 先进行计算, 再对计算结果升序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @param function 计算函数 (先对o1,o2进行计算再比较)
     * @param <T> 对象类型
     * @param <C> 中间计算结果类型
     * @return 返回对象自身用于链式调用
     */
    public <T, C extends Comparable<C>> CompareStream asc(T o1, T o2, boolean nullsLow,
            BaseFunction<T, C> function) {
        this.items.add(new CompareItemForFunction<>(o1, o2, true, nullsLow, function));
        return this;
    }

    /**
     * 先进行计算, 再对计算结果降序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param function 计算函数 (先对o1,o2进行计算再比较)
     * @param <T> 对象类型
     * @param <C> 中间计算结果类型
     * @return 返回对象自身用于链式调用
     */
    public <T, C extends Comparable<C>> CompareStream desc(T o1, T o2, BaseFunction<T, C> function) {
        this.items.add(new CompareItemForFunction<>(o1, o2, false, false, function));
        return this;
    }

    /**
     * 先进行计算, 再对计算结果降序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @param function 计算函数 (先对o1,o2进行计算再比较)
     * @param <T> 对象类型
     * @param <C> 中间计算结果类型
     * @return 返回对象自身用于链式调用
     */
    public <T, C extends Comparable<C>> CompareStream desc(T o1, T o2, boolean nullsLow,
            BaseFunction<T, C> function) {
        this.items.add(new CompareItemForFunction<>(o1, o2, false, false, function));
        return this;
    }

    /**
     * 逐一比较对象, 遇到首个不为0的结果就返回
     *
     * @return 小于返回1/等于返回0/大于返回-1
     */
    public int compare() {
        for (CompareItem item : items) {
            int result = item.compare();
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    private interface CompareItem {
        int compare();
    }

    private static class CompareItemForObject<T extends Comparable<T>> implements CompareItem {
        private final T o1;
        private final T o2;
        private final boolean ascending;
        private final boolean nullsLow;

        private CompareItemForObject(T o1, T o2, boolean ascending, boolean nullsLow) {
            this.o1 = o1;
            this.o2 = o2;
            this.ascending = ascending;
            this.nullsLow = nullsLow;
        }

        @Override
        public int compare() {
            return CompareTools.compare(o1, o2, ascending, nullsLow);
        }
    }

    private static class CompareItemForFunction<T, C extends Comparable<C>> implements CompareItem {
        private final T o1;
        private final T o2;
        private final boolean ascending;
        private final boolean nullsLow;
        private final BaseFunction<T, C> function;

        private CompareItemForFunction(T o1, T o2, boolean ascending, boolean nullsLow,
                BaseFunction<T, C> function) {
            this.o1 = o1;
            this.o2 = o2;
            this.ascending = ascending;
            this.nullsLow = nullsLow;
            this.function = function;
        }

        @Override
        public int compare() {
            C c1 = function.apply(o1);
            C c2 = function.apply(o2);
            return CompareTools.compare(c1, c2, ascending, nullsLow);
        }
    }
}
