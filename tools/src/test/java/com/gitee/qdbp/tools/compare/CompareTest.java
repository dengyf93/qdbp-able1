package com.gitee.qdbp.tools.compare;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.AssertTools;

/**
 * CompareTest
 *
 * @author zhaohuihua
 * @version 20211119
 */
@Test
public class CompareTest {

    @Test(priority = 1)
    public void testAscAndNullsToLast() {
        List<Integer> list = Arrays.asList(3,7,2,3,9,6,null,1,3,0,2,7);
        Collections.sort(list, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                return CompareTools.ascCompare(a, b);
            }
        });
        System.out.println("AscAndNullsToLast");
        System.out.println(list);
        AssertTools.assertDeepEquals(list, Arrays.asList(0, 1, 2, 2, 3, 3, 3, 6, 7, 7, 9, null));
    }

    @Test(priority = 2)
    public void testAscAndNullsToFirst() {
        List<Integer> list = Arrays.asList(3,7,2,3,9,6,null,1,3,0,2,7);
        Collections.sort(list, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                return CompareTools.ascCompare(a, b, true);
            }
        });
        System.out.println("AscAndNullsToFirst");
        System.out.println(list);
        AssertTools.assertDeepEquals(list, Arrays.asList(null, 0, 1, 2, 2, 3, 3, 3, 6, 7, 7, 9));
    }

    @Test(priority = 3)
    public void testDescAndNullsToLast() {
        List<Integer> list = Arrays.asList(3,7,2,3,9,6,null,1,3,0,2,7);
        Collections.sort(list, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                return CompareTools.descCompare(a, b);
            }
        });
        System.out.println("DescAndNullsToLast");
        System.out.println(list);
        AssertTools.assertDeepEquals(list, Arrays.asList(9, 7, 7, 6, 3, 3, 3, 2, 2, 1, 0, null));
    }

    @Test(priority = 4)
    public void testDescAndNullsToFirst() {
        List<Integer> list = Arrays.asList(3,7,2,3,9,6,null,1,3,0,2,7);
        Collections.sort(list, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                return CompareTools.descCompare(a, b, true);
            }
        });
        System.out.println("DescAndNullsToFirst");
        System.out.println(list);
        AssertTools.assertDeepEquals(list, Arrays.asList(null, 9, 7, 7, 6, 3, 3, 3, 2, 2, 1, 0));
    }
}
