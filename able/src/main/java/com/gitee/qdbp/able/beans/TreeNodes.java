package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import com.gitee.qdbp.able.function.BaseFunction;
import com.gitee.qdbp.able.function.BinaryConsumer;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 树形结构通用处理容器
 *
 * @author zhaohuihua
 * @version 20220813
 */
public class TreeNodes<E> {

    /** 容器节点 **/
    private final Node<E> container;
    /** 未找到上级的KEY **/
    private final List<String> keysOfWithoutParent;
    /** 获取KEY的方法 **/
    private final BaseFunction<E, String> keyGetter;

    public TreeNodes(List<E> list, BaseFunction<E, String> keyGetter, BaseFunction<E, String> parentGetter) {
        this(list, false, keyGetter, parentGetter);
    }

    public TreeNodes(List<E> list, boolean upgrade, BaseFunction<E, String> keyGetter,
            BaseFunction<E, String> parentGetter) {
        Node<E> container = new Node<>(null);
        String rootCode = "0";
        List<Node<E>> all = new ArrayList<>();
        // key - Node
        Map<String, Node<E>> maps = new ConcurrentHashMap<>();
        maps.put(rootCode, container); // 根节点

        for (E element : list) {
            Node<E> item = new Node<>(element);
            all.add(item);
            String key = keyGetter.apply(element);
            maps.put(key, item);
        }

        // 未找到上级的KEY
        List<String> keysOfWithoutParent = new ArrayList<>();
        for (Node<E> item : all) {
            String parentKey = parentGetter.apply(item.element);
            if (VerifyTools.isBlank(parentKey)) {
                maps.get(rootCode).addChildNode(item);
            } else if (maps.containsKey(parentKey)) {
                maps.get(parentKey).addChildNode(item);
            } else {
                String key = keyGetter.apply(item.element);
                keysOfWithoutParent.add(key);
                if (upgrade) {
                    container.addChildNode(item);
                }
            }
        }
        this.container = container;
        this.keysOfWithoutParent = keysOfWithoutParent;
        this.keyGetter = keyGetter;
    }

    /** 获取容器节点 **/
    public Node<E> container() {
        return this.container;
    }

    /** 获取容器节点 **/
    public Node<E> getContainer() {
        return this.container;
    }

    /** 获取所有根级元素 **/
    public List<E> getRootElements() {
        return this.container.getChildElements();
    }

    /** 获取所有叶子元素 **/
    public List<E> getAllLeafElements() {
        return container.getAllLeafElements();
    }

    /** 获取所有后代元素 **/
    public List<E> getAllDescendantElements() {
        return container.getAllDescendantElements();
    }

    /** 查找指定元素 **/
    public E findElement(String key) {
        Node<E> item = findNode(key);
        return item == null ? null : item.element;
    }

    /** 查找指定节点 **/
    public Node<E> findNode(String key) {
        Iterator<Node<E>> iterator = container.depthFirstNodeIterator();
        while (iterator.hasNext()) {
            Node<E> node = iterator.next();
            String nextKey = keyGetter.apply(node.element);
            if (key.equals(nextKey)) {
                return node;
            }
        }
        return null;
    }

    /** 获取KEY对应元素的父元素 **/
    public E findParentElement(String key) {
        Node<E> item = findNode(key);
        return item == null || item.parent == null ? null : item.parent.element;
    }

    /** 获取KEY对应元素的所有祖先元素 **/
    public List<E> findAllAncestorElements(String key) {
        return findAllAncestorElements(key, false);
    }

    /** 获取KEY对应元素的所有祖先元素, 可以指定是否包含指定KEY元素自身 **/
    public List<E> findAllAncestorElements(String key, boolean includeSelf) {
        Node<E> item = findNode(key);
        if (item == null) {
            return new ArrayList<>();
        }
        List<E> parents = item.getAllAncestorElements();
        if (includeSelf) {
            parents.add(item.element);
        }
        return parents;
    }

    /** 获取KEY对应元素的直接子元素 **/
    public List<E> findChildElements(String key) {
        Node<E> item = findNode(key);
        return item == null ? new ArrayList<E>() : item.getChildElements();
    }

    /** 获取KEY对应元素的所有子元素 **/
    public List<E> findAllDescendantElements(String key) {
        return findAllDescendantElements(key, false);
    }

    /** 获取KEY对应元素的所有子元素, 可以指定是否包含指定KEY元素自身 **/
    public List<E> findAllDescendantElements(String key, boolean includeSelf) {
        Node<E> item = findNode(key);
        List<E> elements = new ArrayList<>();
        if (item == null) {
            return elements;
        }
        if (includeSelf) {
            elements.add(item.element);
        }
        elements.addAll(item.getAllDescendantElements());
        return elements;
    }

    /** 移除指定节点 **/
    public void removeElements(String... keys) {
        if (keys != null) {
            this.removeElements(Arrays.asList(keys));
        }
    }

    /** 移除指定节点 **/
    @SuppressWarnings("all")
    public void removeElements(final List<String> keys) {
        this.container.removeIf(new BaseFunction<Node<E>, Boolean>() {
            @Override
            public Boolean apply(Node<E> node) {
                return keys.contains(keyGetter.apply(node.element));
            }
        });
    }

    /** 移除匹配节点 **/
    public void removeIf(BaseFunction<Node<E>, Boolean> matcher) {
        this.container.removeIf(matcher);
    }

    /** 未找到上级的KEY **/
    public List<String> getKeysOfWithoutParent() {
        return this.keysOfWithoutParent;
    }

    /**
     * 转换为树形数据, 即从code+parent形式的平行列表转换为element+children形式的树形层级结构<br>
     * 使用方式:<br>
     * TreeNodes&lt;TreeNode&gt; tree = new TreeNodes&lt;&gt;(beans, TreeNode::getCode, TreeNode::getParent);<br>
     * List&lt;TreeNode&gt; list = tree.toTreeList(TreeNode::setChildren);<br>
     *
     * @param childSetter 子节点设置方法
     * @return 树形数据的根节点
     */
    public List<E> toTreeList(BinaryConsumer<E, List<E>> childSetter) {
        return container.toTreeList(childSetter);
    }

    /** 广度优先遍历 **/
    public Iterator<E> breadthFirstIterator() {
        return container.breadthFirstElementIterator();
    }

    /** 深度度优先遍历 **/
    public Iterator<E> depthFirstIterator() {
        return container.depthFirstElementIterator();
    }

    /**
     * 转换为树形数据, 即从code+parent形式的平行列表转换为element+children形式的树形层级结构<br>
     * 使用方式:<br>
     * List&lt;TreeNode&gt; list = TreeNodes.toTreeList(beans, <br>
     * &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;TreeNode::getCode, TreeNode::getParent, TreeNode::setChildren);<br>
     *
     * @param list 原始列表
     * @param keyGetter KEY的获取方法
     * @param parentGetter 上级的获取方法
     * @param childSetter 子级的设置方法
     * @param <T> 数据类型
     * @return 树形数据列表
     */
    public static <T> List<T> toTreeList(List<T> list, BaseFunction<T, String> keyGetter,
            BaseFunction<T, String> parentGetter, BinaryConsumer<T, List<T>> childSetter) {
        return toTreeList(list, false, keyGetter, parentGetter, childSetter);
    }

    public static <T> List<T> toTreeList(List<T> list, boolean upgrade, BaseFunction<T, String> keyGetter,
            BaseFunction<T, String> parentGetter, BinaryConsumer<T, List<T>> childSetter) {
        TreeNodes<T> tree = new TreeNodes<>(list, upgrade, keyGetter, parentGetter);
        return tree.toTreeList(childSetter);
    }

    public static class Node<T> {

        /** 本级 **/
        private final T element;
        /** 上级 **/
        private Node<T> parent;
        /** 子级 **/
        private final List<Node<T>> children;

        public Node(T element) {
            this.element = element;
            this.children = new ArrayList<>();
        }

        public boolean isLeaf() {
            return this.children.isEmpty();
        }

        public T getElement() {
            return element;
        }

        /** 获取第一个子级元素 **/
        public T getFirstElement() {
            if (children.isEmpty()) {
                return null;
            } else {
                return this.children.get(0).element;
            }
        }

        /** 获取父级元素 **/
        public T getParentElement() {
            return parent == null ? null : parent.element;
        }

        /** 获取父级节点 **/
        public Node<T> getParentNode() {
            return parent == null ? null : parent;
        }

        /** 获取所有祖先元素 **/
        public List<T> getAllAncestorElements() {
            List<T> parents = new ArrayList<>();
            Node<T> temp = parent;
            while (temp != null && temp.element != null) {
                parents.add(temp.element);
                temp = temp.parent;
            }
            Collections.reverse(parents);
            return parents;
        }

        /** 获取所有祖先节点 **/
        public List<Node<T>> getAllAncestorNodes() {
            List<Node<T>> parents = new ArrayList<>();
            Node<T> temp = parent;
            while (temp != null && temp.element != null) {
                parents.add(temp);
                temp = temp.parent;
            }
            Collections.reverse(parents);
            return parents;
        }

        /** 获取直接子级元素 **/
        public List<T> getChildElements() {
            List<T> elements = new ArrayList<>();
            for (Node<T> item : this.children) {
                elements.add(item.element);
            }
            return elements;
        }

        /** 获取直接节点列表 **/
        public List<Node<T>> getChildNodes() {
            return children;
        }

        /** 增加子元素 **/
        public void addChildElement(T child) {
            addChildNode(new Node<>(child));
        }

        /** 增加子级节点 **/
        protected void addChildNode(Node<T> child) {
            children.add(child);
            child.parent = this;
        }

        /** 增加子级节点 **/
        protected void addChildNodes(List<Node<T>> children) {
            for (Node<T> child : children) {
                addChildNode(child);
            }
        }

        /** 获取后代元素 **/
        public List<T> getAllDescendantElements() {
            Iterator<T> iterator = depthFirstElementIterator();
            List<T> elements = new ArrayList<>();
            while (iterator.hasNext()) {
                T next = iterator.next();
                elements.add(next);
            }
            return elements;
        }

        /** 获取后代节点 **/
        public List<Node<T>> getAllDescendantNodes() {
            Iterator<Node<T>> iterator = depthFirstNodeIterator();
            List<Node<T>> nodes = new ArrayList<>();
            while (iterator.hasNext()) {
                Node<T> next = iterator.next();
                nodes.add(next);
            }
            return nodes;
        }

        /** 获取所有叶子元素 **/
        public List<T> getAllLeafElements() {
            Iterator<Node<T>> iterator = depthFirstNodeIterator();
            List<T> elements = new ArrayList<>();
            while (iterator.hasNext()) {
                Node<T> next = iterator.next();
                if (next.isLeaf()) {
                    elements.add(next.element);
                }
            }
            return elements;
        }

        /** 获取所有叶子节点 **/
        public List<Node<T>> getAllLeafNodes() {
            Iterator<Node<T>> iterator = depthFirstNodeIterator();
            List<Node<T>> nodes = new ArrayList<>();
            while (iterator.hasNext()) {
                Node<T> next = iterator.next();
                if (next.isLeaf()) {
                    nodes.add(next);
                }
            }
            return nodes;
        }

        /** 广度优先遍历元素 **/
        public Iterator<T> breadthFirstElementIterator() {
            return new BreadthFirstElementIterator<>(new BreadthFirstNodeIterator<>(this));
        }

        /** 深度度优先遍历元素 **/
        public Iterator<T> depthFirstElementIterator() {
            return new DepthFirstElementIterator<>(new DepthFirstNodeIterator<>(this));
        }

        /** 广度优先遍历节点 **/
        public Iterator<Node<T>> breadthFirstNodeIterator() {
            return new BreadthFirstNodeIterator<>(this);
        }

        /** 深度度优先遍历节点 **/
        public Iterator<Node<T>> depthFirstNodeIterator() {
            return new DepthFirstNodeIterator<>(this);
        }

        /** 设置所有后代元素的Children属性 **/
        public void fillAllChildren(BinaryConsumer<T, List<T>> childSetter) {
            if (this.element != null) {
                childSetter.accept(this.element, this.getChildElements());
            }
            Iterator<Node<T>> iterator = this.breadthFirstNodeIterator();
            while (iterator.hasNext()) {
                Node<T> node = iterator.next();
                childSetter.accept(node.element, node.getChildElements());
            }
        }

        /** 转换为带Children属性的List **/
        public List<T> toTreeList(BinaryConsumer<T, List<T>> childSetter) {
            List<T> list = new ArrayList<>();
            this.fillAllChildren(childSetter);
            if (this.element != null) {
                list.add(this.element);
            } else {
                for (Node<T> child : children) {
                    list.add(child.element);
                }
            }
            return list;
        }

        /** 移除匹配节点 **/
        public void removeIf(BaseFunction<Node<T>, Boolean> matcher) {
            Iterator<Node<T>> iterator = this.breadthFirstNodeIterator();
            while (iterator.hasNext()) {
                Node<T> node = iterator.next();
                if (matcher.apply(node)) {
                    iterator.remove();
                }
            }
        }

        /** 过滤子树 (包含匹配节点及祖先节点, 不包含后代节点) **/
        public Node<T> filterUpBy(BaseFunction<Node<T>, Boolean> matcher) {
            return filterBy(true, false, matcher);
        }

        /** 过滤子树 (包含匹配节点及后代节点, 不包含祖先节点) **/
        public Node<T> filterDownBy(BaseFunction<Node<T>, Boolean> matcher) {
            return filterBy(false, true, matcher);
        }

        /** 过滤子树 (包含匹配节点及祖先节点及后代节点) **/
        public Node<T> filterAllBy(BaseFunction<Node<T>, Boolean> matcher) {
            return filterBy(true, true, matcher);
        }

        /** 过滤子树 (包含匹配节点及祖先节点及后代节点) **/
        private Node<T> filterBy(boolean ancestor, boolean descendant, BaseFunction<Node<T>, Boolean> matcher) {
            // 需要保留的节点
            Map<Node<T>, ?> keepNodes = new LinkedHashMap<>();
            // 搜索符合条件的节点
            Iterator<Node<T>> searcher = this.breadthFirstNodeIterator();
            while (searcher.hasNext()) {
                Node<T> node = searcher.next();
                if (matcher.apply(node)) {
                    // 遇到匹配节点, 设置为保留节点
                    keepNodes.put(node, null);
                    if (ancestor) {
                        // 如果需要包含祖先节点, 就将祖先节点也设置为保留节点
                        for (Node<T> parent : node.getAllAncestorNodes()) {
                            keepNodes.put(parent, null);
                        }
                    }
                    if (descendant) {
                        // 如果需要包含后代节点, 就将后代节点也设置为保留节点
                        for (Node<T> child : node.getAllDescendantNodes()) {
                            keepNodes.put(child, null);
                        }
                    }
                }
            }
            // 根节点集合
            List<Node<T>> rootNodes = new ArrayList<>();
            // key=原节点, value=复制的新节点
            Map<Node<T>, Node<T>> nodeCopies = new LinkedHashMap<>();
            Iterator<Node<T>> iterator = this.breadthFirstNodeIterator();
            while (iterator.hasNext()) {
                Node<T> node = iterator.next();
                // 遇到保留节点
                if (keepNodes.containsKey(node)) {
                    // 复制副本
                    Node<T> newer = new Node<>(node.element);
                    nodeCopies.put(node, newer);
                    if (node.parent == null || !keepNodes.containsKey(node.parent)) {
                        // 这是一个新的顶级节点
                        rootNodes.add(newer);
                    } else {
                        // 这到一个子节点
                        Node<T> pNode = nodeCopies.get(node.parent);
                        // 遍历时一定是先遇到父节点再遇到子节点, 所以pNode不可能为空
                        // 将子节点加入父节点副本中
                        pNode.addChildNode(newer);
                    }
                }
            }
            Node<T> container = new Node<>(null);
            container.addChildNodes(rootNodes);
            return container;
        }

        @Override
        public String toString() {
            return element == null ? "{root}" : element.toString();
        }
    }

    private static class BreadthFirstElementIterator<T> implements Iterator<T> {
        private final BreadthFirstNodeIterator<T> iterator;

        public BreadthFirstElementIterator(BreadthFirstNodeIterator<T> iterator) {
            this.iterator = iterator;
        }

        @Override
        public boolean hasNext() {
            return iterator.hasNext();
        }

        @Override
        public T next() {
            Node<T> next = iterator.next();
            return next == null ? null : next.element;
        }

        @Override
        public void remove() {
            iterator.remove();
        }
    }

    private static class DepthFirstElementIterator<T> implements Iterator<T> {
        private final DepthFirstNodeIterator<T> iterator;

        public DepthFirstElementIterator(DepthFirstNodeIterator<T> iterator) {
            this.iterator = iterator;
        }

        @Override
        public boolean hasNext() {
            return iterator.hasNext();
        }

        @Override
        public T next() {
            Node<T> next = iterator.next();
            return next == null ? null : next.element;
        }

        @Override
        public void remove() {
            iterator.remove();
        }
    }

    /**
     * 广度优先遍历<br>
     * 根节点自身不会参与遍历
     *
     * @author zhaohuihua
     * @version 170507
     */
    private static class BreadthFirstNodeIterator<T> implements Iterator<Node<T>> {

        private final Queue<Node<T>> queue;
        private Node<T> current;

        public BreadthFirstNodeIterator(Node<T> root) {
            queue = new LinkedList<>();
            if (!root.children.isEmpty()) {
                for (Node<T> child : root.children) {
                    queue.offer(child);
                }
            }
        }

        public boolean hasNext() {
            return !queue.isEmpty();
        }

        public Node<T> next() {
            Node<T> next = queue.poll();
            if (next == null) {
                current = null;
                return null;
            }
            if (next.children != null) {
                for (Node<T> i : next.children) {
                    queue.offer(i);
                }
            }
            current = next;
            return next;
        }

        public void remove() {
            if (current == null) {
                throw new IllegalStateException("Call remove() must be after the next().");
            }

            // 先将当前节点从父节点的children中删除
            current.parent.children.remove(current);
            if (!current.children.isEmpty()) {
                // 再把当前节点的子节点从队列中删除
                // 因为当前节点的子节点在调用next()时已经加到遍历队列中了(孙子节点还没有加到队列中)
                queue.removeAll(current.children);
            }
            current = null;
        }
    }

    /**
     * 深度优先遍历<br>
     * 根节点自身不会参与遍历
     *
     * @author zhaohuihua
     * @version 170801
     */
    private static class DepthFirstNodeIterator<T> implements Iterator<Node<T>> {

        private final Queue<Node<T>> queue;
        private Node<T> current;

        public DepthFirstNodeIterator(Node<T> root) {
            queue = new LinkedList<>();
            if (!root.children.isEmpty()) {
                for (Node<T> child : root.children) {
                    recursiveOffer(child);
                }
            }
        }

        private void recursiveOffer(Node<T> self) {
            queue.offer(self);
            if (!self.children.isEmpty()) {
                for (Node<T> child : self.children) {
                    recursiveOffer(child);
                }
            }
        }

        public boolean hasNext() {
            return !queue.isEmpty();
        }

        public Node<T> next() {
            Node<T> next = queue.poll();
            current = next;
            return next;
        }

        public void remove() {
            if (current == null) {
                throw new IllegalStateException("Call remove() must be after the next().");
            }

            // 先将当前节点从父节点的children中删除
            current.parent.children.remove(current);
            if (!current.children.isEmpty()) {
                // 将所有后代节点从队列中删除
                removeAllChildren(current);
            }
            current = null;
        }

        // 将所有后代节点从队列中删除
        private void removeAllChildren(Node<T> self) {
            for (Node<T> child : self.children) {
                queue.remove(child);
                removeAllChildren(child);
            }
        }
    }
}
