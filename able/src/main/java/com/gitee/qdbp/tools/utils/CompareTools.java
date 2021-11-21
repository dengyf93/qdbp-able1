package com.gitee.qdbp.tools.utils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.instance.ComplexComparator;
import com.gitee.qdbp.able.instance.MapFieldComparator;
import com.gitee.qdbp.able.jdbc.ordering.OrderType;
import com.gitee.qdbp.able.jdbc.ordering.Ordering;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;

/**
 * 比较工具类
 *
 * @author zhaohuihua
 * @version 20211118
 */
public class CompareTools {

    /** 静态工具类私有构造方法 **/
    private CompareTools() {
    }

    /**
     * 对Map列表进行排序
     *
     * @param list 列表数据
     * @param rules 排序规则, 如: dept desc, birthday asc, name desc
     */
    public static void sort(List<Map<String, Object>> list, String... rules) {
        if (list == null || list.isEmpty() || rules == null || rules.length == 0) {
            return;
        }
        Orderings orderings = new Orderings();
        for (String rule : rules) {
            orderings.addAll(Orderings.of(rule));
        }
        sort(list, orderings);
    }

    /**
     * 对Map列表进行排序
     *
     * @param list 列表数据
     * @param orderings 排序规则, e.g. Orderings.of("dept desc, birthday asc, name desc");
     */
    public static void sort(List<Map<String, Object>> list, Orderings orderings) {
        if (list == null || list.isEmpty() || orderings == null || orderings.isEmpty()) {
            return;
        }
        if (orderings.size() == 1) {
            Collections.sort(list, newMapFieldComparator(orderings.get(0)));
            return;
        }
        // dept desc, birthday asc, name desc
        ComplexComparator<Map<String, Object>> comparator = new ComplexComparator<>();
        for (Ordering ordering : orderings) {
            comparator.addComparator(newMapFieldComparator(ordering));
        }
        Collections.sort(list, comparator);
    }

    private static MapFieldComparator<String, Object> newMapFieldComparator(Ordering ordering) {
        String orderBy = ordering.getOrderBy();
        boolean ascending = !OrderType.DESC.equals(ordering.getOrderType());
        return new MapFieldComparator<>(orderBy, ascending);
    }

    /**
     * 升序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @return 小于返回-1/等于返回0/大于返回1
     */
    public static <T extends Comparable<T>> int ascCompare(T o1, T o2) {
        return compare(o1, o2, true, false);
    }

    /**
     * 升序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @param <T> 对象类型
     * @return 小于返回-1/等于返回0/大于返回1
     */
    public static <T extends Comparable<T>> int ascCompare(T o1, T o2, boolean nullsLow) {
        return compare(o1, o2, true, nullsLow);
    }

    /**
     * 降序比较 (空值排最后)
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @return 小于返回1/等于返回0/大于返回-1
     */
    public static <T extends Comparable<T>> int descCompare(T o1, T o2) {
        return compare(o1, o2, false, false);
    }

    /**
     * 降序比较
     *
     * @param o1 对象1
     * @param o2 对象2
     * @param <T> 对象类型
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     * @return 小于返回1/等于返回0/大于返回-1
     */
    public static <T extends Comparable<T>> int descCompare(T o1, T o2, boolean nullsLow) {
        return compare(o1, o2, false, nullsLow);
    }

    private static <T extends Comparable<T>> int compare(T o1, T o2, boolean ascending, boolean nullsLow) {
        if (o1 == o2) {
            return 0;
        }
        if (o1 == null) {
            return (nullsLow ? -1 : 1);
        }
        if (o2 == null) {
            return (nullsLow ? 1 : -1);
        }
        // 对比
        int result = o1.compareTo(o2);
        // 升序降序
        return ascending ? result : -result;
    }
}
