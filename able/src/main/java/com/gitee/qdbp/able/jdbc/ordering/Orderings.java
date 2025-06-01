package com.gitee.qdbp.able.jdbc.ordering;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.ConvertTools;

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
    public static final Orderings NONE = new Orderings(true);

    private final boolean readonly;

    /** 默认构造函数 **/
    public Orderings() {
        this.readonly = false;
    }

    private Orderings(boolean readonly) {
        this.readonly = readonly;
    }

    /** 构造函数, orderings=排序字段 **/
    public Orderings(String orderings) {
        this.readonly = false;
        this.addAll(of(orderings));
    }

    /** 增加升序排序字段 **/
    public Orderings asc(String orderBy) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            Ordering ordering = new Ordering();
            ordering.setOrderBy(orderBy);
            ordering.setOrderType(OrderType.ASC);
            this.add(ordering);
            return this;
        }
    }

    /** 增加降序排序字段 **/
    public Orderings desc(String orderBy) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            Ordering ordering = new Ordering();
            ordering.setOrderBy(orderBy);
            ordering.setOrderType(OrderType.DESC);
            this.add(ordering);
            return this;
        }
    }

    @Override
    public void trimToSize() {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            super.trimToSize();
        }
    }

    @Override
    public void ensureCapacity(int minCapacity) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            super.ensureCapacity(minCapacity);
        }
    }

    @Override
    public Ordering set(int index, Ordering e) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.set(index, e);
        }
    }

    @Override
    public boolean add(Ordering e) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.add(e);
        }
    }

    @Override
    public void add(int index, Ordering e) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            super.add(index, e);
        }
    }

    @Override
    public Ordering remove(int index) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.remove(index);
        }
    }

    @Override
    public boolean remove(Object o) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.remove(o);
        }
    }

    @Override
    public void clear() {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            super.clear();
        }
    }

    @Override
    public boolean addAll(Collection<? extends Ordering> c) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.addAll(c);
        }
    }

    @Override
    public boolean addAll(int index, Collection<? extends Ordering> c) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.addAll(index, c);
        }
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            super.removeRange(fromIndex, toIndex);
        }
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (readonly) {
            throw new UnsupportedOperationException("read only");
        } else {
            return super.removeAll(c);
        }
    }

    @Override
    public String toString() {
        if (this.isEmpty()) {
            return null;
        }
        List<String> results = new ArrayList<>();
        for (Ordering ordering : this) {
            if (ordering.getOriginal() != null) {
                results.add(ordering.getOriginal());
            } else {
                results.add(ordering.getOrderBy() + ' ' + ordering.getOrderType());
            }
        }
        return ConvertTools.joinToString(results, ", ");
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
}
