package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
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
    /** KEY与节点的映射表 **/
    private final Map<String, Node<E>> keyNodeMaps;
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
        this.keyNodeMaps = maps;
        this.keysOfWithoutParent = keysOfWithoutParent;
        this.keyGetter = keyGetter;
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
        Node<E> node = keyNodeMaps.get(key);
        if (node != null) {
            // 考虑到有可能在外部修改key, 因此增加检查
            String nodeKey = keyGetter.apply(node.element);
            if (key.equals(nodeKey)) {
                return node;
            }
        }
        Iterator<Node<E>> iterator = container.depthFirstNodeIterator();
        while (iterator.hasNext()) {
            Node<E> next = iterator.next();
            String nextKey = keyGetter.apply(next.element);
            // 遍历时更新缓存中的对应关系
            keyNodeMaps.put(nextKey, next);
            if (key.equals(nextKey)) {
                return next;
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
        List<E> list = new ArrayList<>();
        for (Node<E> child : container.children) {
            child.fillAllChildren(childSetter);
            list.add(child.element);
        }
        return list;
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
     * @return 树形数据列表
     * @param <T> 数据类型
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

        /** 获取直接子级元素 **/
        public List<T> getChildElements() {
            List<T> elements = new ArrayList<>();
            for (Node<T> item : this.children) {
                elements.add(item.element);
            }
            return elements;
        }

        /** 增加子元素 **/
        public void addChildElement(T child) {
            addChildNode(new Node<>(child));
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

        /** 获取所有叶子元素 **/
        public List<T> getAllLeafElements() {
            Iterator<Node<T>> iterator = depthFirstNodeIterator();
            List<T> elements = new ArrayList<>();
            while (iterator.hasNext()) {
                Node<T> next = iterator.next();
                if (next.children.isEmpty()) {
                    elements.add(next.element);
                }
            }
            return elements;
        }

        /** 获取直接节点列表 **/
        protected List<Node<T>> getChildNodes() {
            return children;
        }

        /** 增加子级节点 **/
        protected void addChildNode(Node<T> child) {
            children.add(child);
            child.parent = this;
        }

        /** 获取父级节点 **/
        protected Node<T> getParentNode() {
            return parent == null ? null : parent;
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
            Iterator<Node<T>> iterator = this.depthFirstNodeIterator();
            List<T> myChildren = new ArrayList<>();
            while (iterator.hasNext()) {
                Node<T> node = iterator.next();
                if (node.parent == this) {
                    myChildren.add(node.element);
                } else {
                    List<Node<T>> children = node.children;
                    List<T> temp = new ArrayList<>();
                    for (Node<T> child : children) {
                        temp.add(child.element);
                    }
                    childSetter.accept(node.element, temp);
                }
            }
            childSetter.accept(this.element, myChildren);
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
