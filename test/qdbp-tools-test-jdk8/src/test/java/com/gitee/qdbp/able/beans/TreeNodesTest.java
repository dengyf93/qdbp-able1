package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.function.BaseFunction;
import com.gitee.qdbp.tools.codec.CodeTools;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 树形节点测试类
 *
 * @author zhaohuihua
 * @version 20220813
 */
@Test
public class TreeNodesTest {

    static final CodeTools codeTools = new CodeTools(1, 2);

    public void test1() {
        List<String> list = generateTestData();

        TreeNodes<String> tree = new TreeNodes<>(list, new KeyGetter(), new ParentGetter());

        List<String> rootElements = tree.getRootElements();
        AssertTools.assertDeepEquals(rootElements, Arrays.asList("T01", "T02", "T03"));

        List<String> t01Children = tree.findChildElements("T02");
        AssertTools.assertDeepEquals(t01Children, Arrays.asList("T0201", "T0202", "T0203"));

        List<String> t020304Children = tree.findChildElements("T020304");
        Assert.assertEquals(t020304Children.size(), 0);

        List<String> t020304Ancestors = tree.findAllAncestorElements("T020304");
        AssertTools.assertDeepEquals(t020304Ancestors, Arrays.asList("T02", "T0203"));

        List<String> t02Descendants = tree.findAllDescendantElements("T02");
        AssertTools.assertDeepEquals(t02Descendants, Arrays.asList(
                "T0201", "T020101", "T020102", "T020103", "T020104",
                "T0202", "T020201", "T020202", "T020203", "T020204",
                "T0203", "T020301", "T020302", "T020303", "T020304"));

        { // 深度优先遍历
            TreeNodes.Node<String> t01Node = tree.findNode("T01");
            Iterator<TreeNodes.Node<String>> t01NodeIterator = t01Node.depthFirstNodeIterator();
            while (t01NodeIterator.hasNext()) {
                TreeNodes.Node<String> next = t01NodeIterator.next();
                String element = next.getElement();
                if (element.endsWith("04")) {
                    next.getParentNode().addChildElement(StringTools.replaceSuffix(element, "05"));
                }
            }
            List<String> t01Descendants = t01Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t01Descendants, Arrays.asList(
                    "T0101", "T010101", "T010102", "T010103", "T010104", "T010105",
                    "T0102", "T010201", "T010202", "T010203", "T010204", "T010205",
                    "T0103", "T010301", "T010302", "T010303", "T010304", "T010305"));

            Iterator<TreeNodes.Node<String>> t01NodeIterator2 = t01Node.depthFirstNodeIterator();
            while (t01NodeIterator2.hasNext()) {
                TreeNodes.Node<String> next = t01NodeIterator2.next();
                String element = next.getElement();
                if (element.contains("02")) {
                    t01NodeIterator2.remove();
                }
            }
            List<String> t01Descendants2 = t01Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t01Descendants2, Arrays.asList(
                    "T0101", "T010101", "T010103", "T010104", "T010105",
                    "T0103", "T010301", "T010303", "T010304", "T010305"));
        }

        { // 广度优先遍历
            TreeNodes.Node<String> t03Node = tree.findNode("T03");
            Iterator<TreeNodes.Node<String>> t03NodeIterator = t03Node.depthFirstNodeIterator();
            while (t03NodeIterator.hasNext()) {
                TreeNodes.Node<String> next = t03NodeIterator.next();
                String element = next.getElement();
                if (element.endsWith("04")) {
                    next.getParentNode().addChildElement(StringTools.replaceSuffix(element, "05"));
                }
            }
            List<String> t03Descendants = t03Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t03Descendants, Arrays.asList(
                    "T0301", "T030101", "T030102", "T030103", "T030104", "T030105",
                    "T0302", "T030201", "T030202", "T030203", "T030204", "T030205",
                    "T0303", "T030301", "T030302", "T030303", "T030304", "T030305"));

            Iterator<TreeNodes.Node<String>> t03NodeIterator2 = t03Node.depthFirstNodeIterator();
            while (t03NodeIterator2.hasNext()) {
                TreeNodes.Node<String> next = t03NodeIterator2.next();
                String element = next.getElement();
                if (element.contains("02")) {
                    t03NodeIterator2.remove();
                }
            }
            List<String> t03Descendants2 = t03Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t03Descendants2, Arrays.asList(
                    "T0301", "T030101", "T030103", "T030104", "T030105",
                    "T0303", "T030301", "T030303", "T030304", "T030305"));
        }

        tree.removeElements("T02");
        List<String> currElements = tree.getAllLeafElements();
        AssertTools.assertDeepEquals(currElements, Arrays.asList(
                "T010101", "T010103", "T010104", "T010105", "T010301", "T010303", "T010304", "T010305",
                "T030101", "T030103", "T030104", "T030105", "T030301", "T030303", "T030304", "T030305"));
    }

    public void test2() {
        List<TreeNode> beans = generateNodeData();
        TreeNodes<TreeNode> tree = new TreeNodes<>(beans, true,
                TreeNode::getCode, TreeNode::getParent);

        List<TreeNode> rootElements = tree.getRootElements();
        AssertTools.assertDeepEquals(rootElements, asTreeNodeList("T01", "T02", "T03"));

        List<TreeNode> t01Children = tree.findChildElements("T02");
        AssertTools.assertDeepEquals(t01Children, asTreeNodeList("T0201", "T0202", "T0203"));

        List<TreeNode> t020304Children = tree.findChildElements("T020304");
        Assert.assertEquals(t020304Children.size(), 0);

        List<TreeNode> t020304Ancestors = tree.findAllAncestorElements("T020304");
        AssertTools.assertDeepEquals(t020304Ancestors, asTreeNodeList("T02", "T0203"));

        List<TreeNode> t02Descendants = tree.findAllDescendantElements("T02");
        AssertTools.assertDeepEquals(t02Descendants, asTreeNodeList(
                "T0201", "T020101", "T020102", "T020103", "T020104",
                "T0202", "T020201", "T020202", "T020203", "T020204",
                "T0203", "T020301", "T020302", "T020303", "T020304"));

        { // 深度优先遍历
            TreeNodes.Node<TreeNode> t01Node = tree.findNode("T01");
            Iterator<TreeNodes.Node<TreeNode>> t01NodeIterator = t01Node.depthFirstNodeIterator();
            while (t01NodeIterator.hasNext()) {
                TreeNodes.Node<TreeNode> next = t01NodeIterator.next();
                TreeNode element = next.getElement();
                String nodeCode = element.getCode();
                if (nodeCode.endsWith("04")) {
                    String newCode = StringTools.replaceSuffix(nodeCode, "05");
                    next.getParentNode().addChildElement(new TreeNode(newCode));
                }
            }
            List<TreeNode> t01Descendants = t01Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t01Descendants, asTreeNodeList(
                    "T0101", "T010101", "T010102", "T010103", "T010104", "T010105",
                    "T0102", "T010201", "T010202", "T010203", "T010204", "T010205",
                    "T0103", "T010301", "T010302", "T010303", "T010304", "T010305"));

            Iterator<TreeNodes.Node<TreeNode>> t01NodeIterator2 = t01Node.depthFirstNodeIterator();
            while (t01NodeIterator2.hasNext()) {
                TreeNodes.Node<TreeNode> next = t01NodeIterator2.next();
                TreeNode element = next.getElement();
                String nodeCode = element.getCode();
                if (nodeCode.contains("02")) {
                    t01NodeIterator2.remove();
                }
            }
            List<TreeNode> t01Descendants2 = t01Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t01Descendants2, asTreeNodeList(
                    "T0101", "T010101", "T010103", "T010104", "T010105",
                    "T0103", "T010301", "T010303", "T010304", "T010305"));
        }

        { // 广度优先遍历
            TreeNodes.Node<TreeNode> t03Node = tree.findNode("T03");
            Iterator<TreeNodes.Node<TreeNode>> t03NodeIterator = t03Node.depthFirstNodeIterator();
            while (t03NodeIterator.hasNext()) {
                TreeNodes.Node<TreeNode> next = t03NodeIterator.next();
                TreeNode element = next.getElement();
                String nodeCode = element.getCode();
                if (nodeCode.endsWith("04")) {
                    String newCode = StringTools.replaceSuffix(nodeCode, "05");
                    next.getParentNode().addChildElement(new TreeNode(newCode));
                }
            }
            List<TreeNode> t03Descendants = t03Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t03Descendants, asTreeNodeList(
                    "T0301", "T030101", "T030102", "T030103", "T030104", "T030105",
                    "T0302", "T030201", "T030202", "T030203", "T030204", "T030205",
                    "T0303", "T030301", "T030302", "T030303", "T030304", "T030305"));

            Iterator<TreeNodes.Node<TreeNode>> t03NodeIterator2 = t03Node.depthFirstNodeIterator();
            while (t03NodeIterator2.hasNext()) {
                TreeNodes.Node<TreeNode> next = t03NodeIterator2.next();
                TreeNode element = next.getElement();
                String nodeCode = element.getCode();
                if (nodeCode.contains("02")) {
                    t03NodeIterator2.remove();
                }
            }
            List<TreeNode> t03Descendants2 = t03Node.getAllDescendantElements();
            AssertTools.assertDeepEquals(t03Descendants2, asTreeNodeList(
                    "T0301", "T030101", "T030103", "T030104", "T030105",
                    "T0303", "T030301", "T030303", "T030304", "T030305"));
        }

        tree.removeElements("T02");
        List<TreeNode> currElements = tree.getAllLeafElements();
        AssertTools.assertDeepEquals(currElements, asTreeNodeList(
                "T010101", "T010103", "T010104", "T010105", "T010301", "T010303", "T010304", "T010305",
                "T030101", "T030103", "T030104", "T030105", "T030301", "T030303", "T030304", "T030305"));
    }


    public void test3() {
        List<TreeNode> beans = generateNodeData();
        TreeNodes<TreeNode> tree = new TreeNodes<>(beans, TreeNode::getCode, TreeNode::getParent);
        List<TreeNode> treeList = tree.toTreeList(TreeNode::setChildren);
        AssertTools.assertDeepEquals(treeList, asTreeNodeList("T01", "T02", "T03"));
    }

    private List<TreeNode> generateNodeData() {
        List<String> list = generateTestData();
        List<TreeNode> beans = new ArrayList<>();
        for (String item : list) {
            beans.add(new TreeNode(item));
        }
        return beans;
    }

    private List<TreeNode> asTreeNodeList(String... codes) {
        List<TreeNode> beans = new ArrayList<>();
        for (String item : codes) {
            beans.add(new TreeNode(item));
        }
        return beans;
    }

    private List<String> generateTestData() {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            String si = codeTools.pad("T", i);
            list.add(si);
            for (int j = 1; j <= 3; j++) {
                String sj = codeTools.pad(si, j);
                list.add(sj);
                for (int k = 1; k <= 4; k++) {
                    String sk = codeTools.pad(sj, k);
                    list.add(sk);
                }
            }
        }
        return list;
    }

    private static class KeyGetter implements BaseFunction<String, String> {

        @Override
        public String apply(String s) {
            return s;
        }
    }

    private static class ParentGetter implements BaseFunction<String, String> {

        @Override
        public String apply(String s) {
            return codeTools.parent(s);
        }
    }
}
