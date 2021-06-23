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
 * 函数: Orderings.of("pinyin(userName) asc");<br>
 * 函数: Orderings.of("include(u.userType,'GlobalDecode.userType') asc");<br>
 * 函数: Orderings.of("decode(t.orderState,'PAID',1,'CANCELED',2,10)");<br>
 * <pre>
 * 这里的函数写法几经重构, 最后采用数据库写法, 即 <b>函数名(字段名, 参数列表...)</b>
 * 这种写法优点是接近数据库语法, 学习成本小; 缺点是不利于定制开发, 写函数插件时不好判断哪些是字段哪些是参数
 * include(u.userType,'GlobalDecode.userType')   // u.userType
 * decode(t.orderState,'PAID',1,'CANCELED',2,10) // t.orderState
 * concat('test',t.orderState)                   // t.orderState
 * 写了几个辅助方法, 定制开发时可以使用: Ordering.isFieldParam(string); ordering.getOnlyStringParam();
 * 
 * 原本有考虑<b>字段名:函数名(参数列表)</b>的方案, 方便定制开发, 却不利于业务开发
 * u.userType:include(GlobalDecode.userType)
 * t.orderState:decode(?,'PAID',1,'CANCELED',2,10)
 * t.orderState:concat('test',?)
 * </pre>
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
            String word = sa.readWord();
            if (!sa.isLastReadSuccess()) {
                throw new IllegalArgumentException("OrderBy format error: " + sa.peekToEnd(index));
            }
            sa.skipWhitespace();
            char nextChar = sa.peekChar();
            if (nextChar == '.') { // t.userName
                String temp = sa.skipChar().readWord();
                if (!sa.isLastReadSuccess()) {
                    throw new IllegalArgumentException("OrderBy format error: " + sa.peekToEnd(index));
                }
                ordering.setOrderBy(word + '.' + temp);
            } else if (nextChar == '(') { // pinyin(userName)
                List<String> params = sa.readMethodParams();
                if (!sa.isLastReadSuccess()) {
                    throw new IllegalArgumentException("OrderBy format error: " + sa.peekToEnd(index));
                }
                ordering.setFunctionName(word);
                // 查找第1个没有单引号包围且不是数字/Boolean/null的字段
                // include(u.userType,'GlobalDecode.userType')   // u.userType
                // decode(t.orderState,'PAID',1,'CANCELED',2,10) // t.orderState
                // concat('test',t.orderState)                   // t.orderState
                for (String param : params) {
                    if (Ordering.isFieldParam(param)) {
                        ordering.setOrderBy(param);
                        break;
                    }
                }
                if (ordering.getOrderBy() != null && params.size() == 1) {
                    // 只有一个参数, 且这个参数是字段, 则清空参数列表
                    // pinyin(userName)
                    params.clear();
                }
                ordering.setFunctionParams(Collections.unmodifiableList(params));
            } else { // userName
                ordering.setOrderBy(word);
            }
            sa.skipWhitespace();
            if (!sa.isReadable()) {
                ordering.setOriginal(sa.peekFrom(index).trim());
            } else {
                if (sa.peekChar() == ',') {
                    ordering.setOriginal(sa.peekFrom(index).trim());
                    sa.skipChar();
                    continue;
                }
                String orderType = sa.readWord();
                if (!sa.isLastReadSuccess()) {
                    // 既不是逗号也不是单词
                    throw new IllegalArgumentException("OrderBy format error: " + sa.peekToEnd(index));
                }
                if ("ASC".equalsIgnoreCase(orderType)) {
                    ordering.setOrderType(OrderType.ASC);
                } else if ("DESC".equalsIgnoreCase(orderType)) {
                    ordering.setOrderType(OrderType.DESC);
                } else { // 既不是ASC也不是DESC
                    throw new IllegalArgumentException("OrderBy format error: " + sa.peekFrom(index));
                }
                sa.skipWhitespace();
                if (!sa.isReadable()) {
                    ordering.setOriginal(sa.peekFrom(index).trim());
                } else {
                    if (sa.peekChar() == ',') {
                        ordering.setOriginal(sa.peekFrom(index).trim());
                        sa.skipChar();
                    } else {
                        throw new IllegalArgumentException("OrderBy format error: " + sa.peekToEnd(index));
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
