package com.gitee.qdbp.tools.compare;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import com.gitee.qdbp.able.instance.ComplexComparator;
import com.gitee.qdbp.able.instance.MapFieldComparator;
import com.gitee.qdbp.able.jdbc.ordering.OrderType;
import com.gitee.qdbp.able.jdbc.ordering.Ordering;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.tools.compare.diff_match_patch.Diff;
import com.gitee.qdbp.tools.compare.diff_match_patch.Operation;
import com.gitee.qdbp.tools.utils.VerifyTools;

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
    @SuppressWarnings("all")
    public static void sort(List<Map<String, Object>> list, Orderings orderings) {
        sort(list, orderings, false);
    }

    /**
     * 对Map列表进行排序
     *
     * @param list 列表数据
     * @param orderings 排序规则, e.g. Orderings.of("dept desc, birthday asc, name desc");
     * @param nullsLow 空值优先级: true=空值排最前, false=空值排最后
     */
    @SuppressWarnings("all")
    public static void sort(List<Map<String, Object>> list, Orderings orderings, boolean nullsLow) {
        if (list == null || list.isEmpty() || orderings == null || orderings.isEmpty()) {
            return;
        }
        if (orderings.size() == 1) {
            Collections.sort(list, newMapFieldComparator(orderings.get(0), nullsLow));
            return;
        }
        // dept desc, birthday asc, name desc
        ComplexComparator<Map<String, Object>> comparator = new ComplexComparator<>();
        for (Ordering ordering : orderings) {
            comparator.addComparator(newMapFieldComparator(ordering, nullsLow));
        }
        Collections.sort(list, comparator);
    }

    private static MapFieldComparator<String, Object> newMapFieldComparator(Ordering ordering, boolean nullsLow) {
        String orderBy = ordering.getOrderBy();
        boolean ascending = !OrderType.DESC.equals(ordering.getOrderType());
        return new MapFieldComparator<>(orderBy, nullsLow, ascending);
    }

    /** 链式比较多个字段 **/
    public static CompareStream stream() {
        return new CompareStream();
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

    protected static <T extends Comparable<T>> int compare(T o1, T o2, boolean ascending, boolean nullsLow) {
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

    /**
     * 文本比对
     *
     * @param source 原文本
     * @param target 目标文本
     * @param findMode 是否为查找模式
     * @param ignoreChars 忽略字符, 如标点符号
     * @return 差异信息
     */
    public static DiffInfo textCompare(String source, String target, boolean findMode, String ignoreChars) {
        diff_match_patch comparator = new diff_match_patch();
        LinkedList<Diff> results = comparator.diff_main(source, target);

        // 第1个equals, 如果能在紧跟的delete中找到, 则将此equals后移
        // 例如: {e:本期}{d:债务。持有人会议机制：本期}{e:的债务务融资工具}
        // 应为: {d:本期债务。持有人会议机制：}{e:本期}{e:的债务务融资工具}
        resolveStartMatches(results);

        // delete后面紧跟的insert, 判定为replace
        // 例如: {e:超过总表决权数额}{d:90}{i:85}{e:%的持有人同意}
        // 应为: {e:超过总表决权数额}{r:90,85}{e:%的持有人同意}

        // 如果replace的insert部分完全由ignoreWords组成, 则判定为like
        // 例如: {e:超过总表决权数额}{d:90%}{i:[___]}{e:的持有人同意}
        // 应为: {e:超过总表决权数额}{l:90%,[___]}{e:的持有人同意}

        // 如果findMode=true则为查找模式
        // 此时, 最前面和最后面的delete不计入差异

        Diff firstNode = null;
        Diff lastDelete = null;
        if (findMode) { // 查找
            for (Diff item : results) {
                if (firstNode == null) {
                    if (item.operation != Operation.DELETE) {
                        firstNode = item;
                    }
                } else {
                    if (item.operation == Operation.DELETE) {
                        if (lastDelete == null) {
                            lastDelete = item;
                        }
                    } else {
                        lastDelete = null;
                    }
                }
            }
        }

        boolean isMatched = true;
        int equalsTotal = 0;
        int prefixLength = 0;
        int suffixLength = 0;
        List<DiffItem> diffItems = new ArrayList<>();
        boolean firstBefore = firstNode != null;
        boolean lastAfter = false;
        Diff prevDelete = null;
        for (Diff item : results) {
            if (item == null) {
                continue;
            }
            if (item == lastDelete) {
                diffItems.add(newDiffItem(item));
                lastAfter = true;
                continue;
            }
            if (item == firstNode) {
                firstBefore = false;
            }
            if (firstBefore) {
                prefixLength += item.text.length();
                continue;
            }
            if (lastAfter) {
                suffixLength += item.text.length();
                continue;
            }

            if (item.operation == Operation.INSERT) {
                if (prevDelete != null) {
                    // 上一节点是删除, 当前节点是新增, 判定为替换
                    boolean isLike = isIgnoreWords(item.text, ignoreChars);
                    if (isLike) {
                        equalsTotal += item.text.length();
                        diffItems.add(new DiffItem(DiffType.like, prevDelete.text, item.text));
                    } else {
                        isMatched = false;
                        diffItems.add(new DiffItem(DiffType.replace, prevDelete.text, item.text));
                    }
                    prevDelete = null;
                    continue;
                }
            }
            if (prevDelete != null) {
                // 原文比目标多的部分
                boolean isLike = isIgnoreWords(prevDelete.text, ignoreChars);
                if (isLike) {
                    equalsTotal += prevDelete.text.length();
                    diffItems.add(new DiffItem(DiffType.like, prevDelete.text));
                } else {
                    isMatched = false;
                    diffItems.add(new DiffItem(DiffType.delete, prevDelete.text));
                }
                prevDelete = null;
            }
            if (item.operation == Operation.DELETE) {
                prevDelete = item;
                continue;
            }
            if (item.operation == Operation.INSERT) {
                // 原文比目标少的部分
                boolean isLike = isIgnoreWords(item.text, ignoreChars);
                if (isLike) {
                    equalsTotal += item.text.length();
                    diffItems.add(new DiffItem(DiffType.like, null, item.text));
                } else {
                    isMatched = false;
                    diffItems.add(new DiffItem(DiffType.insert, null, item.text));
                }
            } else {
                equalsTotal += item.text.length();
                diffItems.add(new DiffItem(DiffType.equals, item.text));
            }
        }
        if (prevDelete != null) {
            boolean isLike = isIgnoreWords(prevDelete.text, ignoreChars);
            if (isLike) {
                equalsTotal += prevDelete.text.length();
                diffItems.add(new DiffItem(DiffType.like, prevDelete.text));
            } else {
                isMatched = false;
                diffItems.add(new DiffItem(DiffType.delete, prevDelete.text));
            }
        }

        int sourceLength = source.length() - prefixLength - suffixLength;
        int targetLength = target.length();

        double score = 1.0D;
        if (!isMatched) {
            // 分数: 相等部分占目标长度的比率占75%, 相等部分占原文长度的比率占25%
            score = 0.75 * equalsTotal / targetLength + 0.25 * equalsTotal / sourceLength;
        }

        DiffInfo result = new DiffInfo();
        result.setMatched(isMatched);
        result.setScore(score);
        result.setDetails(diffItems);
        result.setStartIndex(prefixLength);
        result.setEndIndex(source.length() - suffixLength);
        return result;
    }

    /**
     * 生成差异描述HTML<br>
     * 建议配置对应的CSS样式<pre>
     * delete, insert, replace, like {
     *     cursor: pointer;
     * }
     * delete, insert, replace {
     *     background: #FFCCCC;
     * }
     * like {
     *     background: #CCFFCC;
     * }
     * delete {
     *     text-decoration: line-through;
     * }
     * </pre>
     *
     * @param diffItems 差异项
     * @param options 选项参数
     * @return 差异描述HTML
     */
    public static String buildDiffHtml(List<DiffItem> diffItems, DiffHtmlOptions options) {
        StringBuilder buffer = new StringBuilder();
        boolean span = options.isUseSpanTag();
        String insertPlaceholder = options.getInsertPlaceholder();
        String insertTitlePrefix = doEscapeXml(options.getInsertTitlePrefix());
        String replaceTitlePrefix = doEscapeXml(options.getReplaceTitlePrefix());
        String likeTitlePrefix = doEscapeXml(options.getLikeTitlePrefix());
        String deleteTitle = doEscapeXml(options.getDeleteTitle());
        String equalsTitle = doEscapeXml(options.getEqualsTitle());
        for (DiffItem item : diffItems) {
            DiffType type = item.getType();
            switch (type) {
                case delete: {
                    String text = doEscapeXml(item.getText());
                    appendHtmlTag(buffer, span, type, text, null, deleteTitle);
                    break;
                }
                case insert: {
                    String title = doEscapeXml(item.getReplacement());
                    appendHtmlTag(buffer, span, type, insertPlaceholder, insertTitlePrefix, title);
                    break;
                }
                case replace: {
                    String text = doEscapeXml(item.getText());
                    String title = doEscapeXml(item.getReplacement());
                    appendHtmlTag(buffer, span, type, text, replaceTitlePrefix, title);
                    break;
                }
                case like: {
                    String text = options.getInsertPlaceholder();
                    if (item.getText() != null) {
                        text = doEscapeXml(item.getText());
                    }
                    String title;
                    if (item.getText() != null && item.getReplacement() == null) {
                        // 有原文没有替换内容, 就是删除
                        title = deleteTitle;
                    } else {
                        title = doEscapeXml(item.getReplacement());
                    }
                    appendHtmlTag(buffer, span, type, text, likeTitlePrefix, title);
                    break;
                }
                case equals: {
                    String text = doEscapeXml(item.getText());
                    appendHtmlTag(buffer, span, type, text, null, equalsTitle);
                    break;
                }
                default: {
                    buffer.append(doEscapeXml(item.getText()));
                }
            }
        }
        return buffer.toString();
    }

    private static void appendHtmlTag(StringBuilder html, boolean useSpanTag, DiffType type, String text,
            String titlePrefix, String title) {
        html.append('<');
        if (useSpanTag) {
            html.append("span").append(' ').append("class=").append('"').append(type.name()).append('"');
        } else {
            html.append(type.name());
        }
        if (VerifyTools.isNotBlank(title)) {
            html.append(' ').append("title=").append('"');
            if (VerifyTools.isNotBlank(titlePrefix)) {
                html.append(titlePrefix);
            }
            html.append(title).append('"');
        }
        html.append('>');
        if (VerifyTools.isNotBlank(text)) {
            html.append(text);
        }
        html.append('<').append('/');
        if (useSpanTag) {
            html.append("span");
        } else {
            html.append(type.name());
        }
        html.append('>');
    }

    private static DiffItem newDiffItem(Diff diff) {
        return newDiffItem(diff.operation, diff.text);
    }

    private static DiffItem newDiffItem(Operation operation, String text) {
        DiffType type;
        if (operation == Operation.DELETE) {
            type = DiffType.delete;
        } else if (operation == Operation.INSERT) {
            type = DiffType.insert;
        } else {
            type = DiffType.equals;
        }
        return new DiffItem(type, text);
    }

    private static void resolveStartMatches(LinkedList<Diff> results) {
        if (results.isEmpty()) {
            return;
        }
        // 第1个equals, 如果能在紧跟的delete中找到, 则将此equals后移
        // 例如: {e:本期}{d:债务。持有人会议机制：本期}{e:的债务务融资工具}
        // 应为: {d:本期债务。持有人会议机制：}{e:本期}{e:的债务务融资工具}
        Diff firstEquals = null;
        Diff nextDelete = null;
        int nextDeleteIndex = -1;
        if (results.getFirst().operation == Operation.EQUAL) {
            firstEquals = results.getFirst();
        } else {
            ListIterator<Diff> iterator = results.listIterator();
            int index = -1;
            while (iterator.hasNext()) {
                Diff item = iterator.next();
                index++;
                if (item.operation == Operation.EQUAL) {
                    if (iterator.hasNext()) {
                        Diff next = iterator.next();
                        index++;
                        if (next.operation == Operation.DELETE) {
                            firstEquals = item;
                            nextDelete = next;
                            nextDeleteIndex = index;
                        }
                    }
                    break;
                }
            }
        }
        if (firstEquals == null || nextDelete == null) {
            return;
        }
        String firstText = firstEquals.text;
        int index = nextDelete.text.indexOf(firstText);
        if (index < 0) {
            return;
        }
        String nextText = nextDelete.text;
        firstEquals.operation = Operation.DELETE;
        nextDelete.text = nextText.substring(0, index);
        results.add(nextDeleteIndex + 1, new Diff(Operation.EQUAL, firstText));
        if (index + firstText.length() < nextText.length()) {
            String nextSuffix = nextText.substring(index + firstText.length());
            results.add(nextDeleteIndex + 2, new Diff(Operation.DELETE, nextSuffix));
        }
        // 合并相邻同类型的节点
        mergeAdjacentSameTypeNodes(results);
    }

    // 合并相邻同类型的节点
    private static void mergeAdjacentSameTypeNodes(LinkedList<Diff> results) {
        ListIterator<Diff> iterator = results.listIterator();
        if (!iterator.hasNext()) {
            return;
        }
        Diff last = iterator.next();
        while (iterator.hasNext()) {
            Diff item = iterator.next();
            if (last.operation == item.operation) {
                last.text = last.text + item.text;
                iterator.remove();
            } else {
                last = item;
            }
        }
    }

    private static boolean isIgnoreWords(String text, String ignoreChars) {
        if (VerifyTools.isAnyBlank(text, ignoreChars)) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (ignoreChars.indexOf(c) < 0) {
                return false;
            }
        }
        return true;
    }

    // & --> &amp;
    // < --> &lt;
    // > --> &gt;
    // " --> &#34;
    // ' --> &#39;
    // @ --> &#64;
    private static String doEscapeXml(String string) {
        if (string == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        char[] chars = string.toCharArray();
        for (char c : chars) {
            if (c == '&') {
                buffer.append("&amp;");
            } else if (c == '<') {
                buffer.append("&lt;");
            } else if (c == '>') {
                buffer.append("&gt;");
            } else if (c == '"') {
                buffer.append("&#34;");
            } else if (c == '\'') {
                buffer.append("&#39;");
            } else if (c == '\\') {
                buffer.append("&#92;");
            } else if (c == '@') {
                buffer.append("&#64;");
            } else if (c == '\r') {
                continue;
            } else if (c == '\n') {
                buffer.append("<br>");
            } else {
                buffer.append(c);
            }
        }
        return buffer.toString();
    }
}
