package com.gitee.qdbp.able.jdbc.ordering;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import com.gitee.qdbp.tools.parse.StringAccess;

/**
 * 排序工具类<br>
 * Orderings orderings = new Orderings("name asc, createTime desc");<br>
 * Orderings orderings = Orderings.of("name asc, createTime desc");<br>
 * List&lt;Ordering&gt; orderings = new Orderings().asc("name").desc("createTime").list();<br>
 * 插件: Orderings.of("productName(pinyin) asc, orderState(decodeBy OrderList) asc");<br>
 *
 * @author zhaohuihua
 * @version 160411
 */
public class Orderings extends ArrayList<Ordering> implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 不排序 **/
    public static final Orderings NONE = new EmptyOrderings();

    /** 默认构造函数 **/
    public Orderings() {
    }

    /** 构造函数, orderings=排序字段 **/
    public Orderings(String orderings) {
        this.addAll(of(orderings));
    }

    /** 增加升序排序字段 **/
    public Orderings asc(String orderBy) {
        Ordering ordering = new Ordering();
        ordering.setOrderBy(orderBy);
        ordering.setOrderType(OrderType.ASC);
        this.add(ordering);
        return this;
    }

    /** 增加降序排序字段 **/
    public Orderings desc(String orderBy) {
        Ordering ordering = new Ordering();
        ordering.setOrderBy(orderBy);
        ordering.setOrderType(OrderType.DESC);
        this.add(ordering);
        return this;
    }

    /** 解析排序字段 **/
    public static Orderings of(String text) {
        if (text == null || text.trim().length() == 0) {
            return null;
        }
        Orderings container = new Orderings();
        StringAccess sa = new StringAccess(text);
        while (sa.skipWhitespace().isReadable() && sa.isLastReadSuccess()) {
            int index = sa.readerIndex();
            Ordering ordering = new Ordering();
            container.add(ordering);
            String orderBy = sa.readWord();
            if (!sa.isLastReadSuccess()) {
                throw new IllegalArgumentException("OrderBy format error: " + sa.readToEnd(index));
            }
            if (sa.skipWhitespace().peekChar() == '.') {
                String temp = sa.skipChar().readWord();
                if (!sa.isLastReadSuccess()) {
                    throw new IllegalArgumentException("OrderBy format error: " + sa.readToEnd(index));
                }
                orderBy += '.' + temp;
            }
            ordering.setOrderBy(orderBy);
            // userName (pinyin)
            // orderState (decodeBy OrderList)
            if (sa.skipWhitespace().peekChar() == '(') {
                List<String> params = sa.readMethodParams(' ');
                if (!sa.isLastReadSuccess()) {
                    throw new IllegalArgumentException("OrderBy format error: " + sa.readToEnd(index));
                }
                if (params.isEmpty()) {
                    throw new IllegalArgumentException("OrderBy format error: " + sa.readFrom(index));
                }
                String pluginType = params.remove(0);
                ordering.setPluginType(pluginType);
                if (!params.isEmpty()) {
                    ordering.setPluginParams(params.toArray(new String[0]));
                }
            }
            sa.skipWhitespace();
            if (sa.isReadable()) {
                if (sa.peekChar() == ',') {
                    sa.skipChar();
                    continue;
                }
                String orderType = sa.readWord();
                if (!sa.isLastReadSuccess()) {
                    // 既不是逗号也不是单词
                    throw new IllegalArgumentException("OrderBy format error: " + sa.readToEnd(index));
                }
                if ("asc".equalsIgnoreCase(orderType)) {
                    ordering.setOrderType(OrderType.ASC);
                } else if ("desc".equalsIgnoreCase(orderType)) {
                    ordering.setOrderType(OrderType.DESC);
                } else { // 既不是asc也不是desc
                    throw new IllegalArgumentException("OrderBy format error: " + sa.readFrom(index));
                }
                sa.skipWhitespace();
                if (sa.isReadable()) {
                    if (sa.peekChar() == ',') {
                        sa.skipChar();
                    } else {
                        throw new IllegalArgumentException("OrderBy format error: " + sa.readToEnd(index));
                    }
                }
            }
        }
        return container;
    }

    private static class EmptyOrderings extends Orderings {

        private static final long serialVersionUID = 8842843931221139166L;

        @Override
        public Iterator<Ordering> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public ListIterator<Ordering> listIterator() {
            return Collections.emptyListIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return c.isEmpty();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            if (a.length > 0) a[0] = null;
            return a;
        }

        @Override
        public Ordering get(int index) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof List) && ((List<?>) o).isEmpty();
        }

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        @SuppressWarnings("unchecked")
        public List<Ordering> subList(int fromIndex, int toIndex) {
            return (List<Ordering>) Collections.EMPTY_LIST;
        }

        @Override
        public void trimToSize() {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public void ensureCapacity(int minCapacity) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public Ordering set(int index, Ordering e) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public boolean add(Ordering e) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public void add(int index, Ordering e) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public Ordering remove(int index) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public boolean addAll(Collection<? extends Ordering> c) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public boolean addAll(int index, Collection<? extends Ordering> c) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        protected void removeRange(int fromIndex, int toIndex) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException("read only");
        }

        // Preserves singleton property
        private Object readResolve() {
            return Collections.EMPTY_LIST;
        }
    }
}
