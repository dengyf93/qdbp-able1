package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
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

    private static final CodeTools codeTools = new CodeTools(1, 2);

    public void test() {
        List<String> list = generateTestData();

        TreeNodes<String> container = new TreeNodes<>(list, true, new KeyGetter(), new ParentGetter());

        List<String> rootElements = container.getRootElements();
        AssertTools.assertDeepEquals(rootElements, Arrays.asList("T01", "T02"));

        List<String> t01Children = container.findChildElements("T02");
        AssertTools.assertDeepEquals(t01Children, Arrays.asList("T0201", "T0202", "T0203"));

        List<String> t020304Children = container.findChildElements("T020304");
        Assert.assertEquals(t020304Children.size(), 0);

        List<String> t020304Parents = container.findAllAncestorElements("T020304");
        AssertTools.assertDeepEquals(t020304Parents, Arrays.asList("T02", "T0203"));

        List<String> t02Descendants = container.findAllDescendantElements("T02");
        AssertTools.assertDeepEquals(t02Descendants, Arrays.asList(
                "T0201", "T020101", "T020102", "T020103", "T020104",
                "T0202", "T020201", "T020202", "T020203", "T020204",
                "T0203", "T020301", "T020302", "T020303", "T020304"));

        TreeNodes.Node<String> t01Node = container.findNode("T01");
        Iterator<TreeNodes.Node<String>> t01NodeIterator = t01Node.depthFirstNodeIterator();
        while(t01NodeIterator.hasNext()) {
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
        while(t01NodeIterator2.hasNext()) {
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

    private List<String> generateTestData() {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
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

    private static class KeyGetter implements Callable<String, String> {

        @Override
        public String call(String s) {
            return s;
        }
    }

    private static class ParentGetter implements Callable<String, String> {

        @Override
        public String call(String s) {
            return codeTools.parent(s);
        }
    }
}
