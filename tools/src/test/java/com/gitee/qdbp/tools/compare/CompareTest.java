package com.gitee.qdbp.tools.compare;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.function.BaseFunction;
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
        List<Integer> list = Arrays.asList(3, 7, 2, 3, 9, 6, null, 1, 3, 0, 2, 7);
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
        List<Integer> list = Arrays.asList(3, 7, 2, 3, 9, 6, null, 1, 3, 0, 2, 7);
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
        List<Integer> list = Arrays.asList(3, 7, 2, 3, 9, 6, null, 1, 3, 0, 2, 7);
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
        List<Integer> list = Arrays.asList(3, 7, 2, 3, 9, 6, null, 1, 3, 0, 2, 7);
        Collections.sort(list, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
                return CompareTools.descCompare(a, b, true);
            }
        });
        System.out.println("DescAndNullsToFirst");
        System.out.println(list);
        AssertTools.assertDeepEquals(list, Arrays.asList(null, 9, 7, 7, 6, 3, 3, 3, 2, 2, 1, 0));
    }

    @Test(priority = 5)
    public void testObjects() {
        List<Item1> items = new ArrayList<>();
        items.add(new Item1(10, 15));
        items.add(new Item2(null, 8));
        items.add(new Item2(5, null));
        items.add(new Item1(10, 13));
        items.add(new Item2(5, 8));
        items.add(new Item1(10, null));
        items.add(new Item1(10, 8));
        Collections.sort(items);
        System.out.println(items);
    }

    @Test(priority = 6)
    public void testObjects2() {
        List<Item1> items = new ArrayList<>();
        items.add(new Item1(10, 15));
        items.add(new Item2(null, 8));
        items.add(new Item2(5, null));
        items.add(new Item1(10, 13));
        items.add(new Item2(5, 8));
        items.add(new Item1(10, null));
        items.add(new Item1(10, 8));
        Collections.sort(items, new Comparator<Item1>() {
            public int compare(Item1 a, Item1 b) {
                return CompareTools.stream()
                        .asc(a, b, new BaseFunction<Item1, Integer>() {
                            public Integer apply(Item1 o) {
                                return o.start;
                            }
                        })
                        .asc(a, b, new BaseFunction<Item1, Integer>() {
                            public Integer apply(Item1 o) {
                                return o.end;
                            }
                        })
                        .compare();
            }
        });
        System.out.println(items);
    }

    @Test(priority = 7)
    public void testAscCompares() {
        {
            int result = CompareTools.stream()
                    .asc(2, 2)
                    .asc("3", "4")
                    .compare();
            Assert.assertEquals(result, -1);
        }
        {
            int result = CompareTools.stream()
                    .asc(2, 2)
                    .desc("3", "4")
                    .asc(4, 4)
                    .compare();
            Assert.assertEquals(result, 1);
        }
        {
            int result = CompareTools.stream()
                    .asc(2, 2)
                    .asc("3", "3")
                    .asc(4, 4)
                    .compare();
            Assert.assertEquals(result, 0);
        }
    }

    private static class Item1 implements Comparable<Item1> {
        private final Integer start;
        private final Integer end;

        public Item1(Integer start, Integer end) {
            this.start = start;
            this.end = end;
        }

        public Integer getStart() {
            return start;
        }

        public Integer getEnd() {
            return end;
        }

        @Override
        public int compareTo(Item1 o) {
            if (o == null) {
                return -1;
            }
            return CompareTools.stream()
                    .asc(start, o.getStart())
                    .asc(end, o.getEnd())
                    .compare();
        }

        @Override
        public String toString() {
            StringBuilder buffer = new StringBuilder();
            buffer.append(start).append('-').append(end);
            return buffer.toString();
        }
    }

    private static class Item2 extends Item1 {

        public Item2(Integer start, Integer end) {
            super(start, end);
        }
    }
}
