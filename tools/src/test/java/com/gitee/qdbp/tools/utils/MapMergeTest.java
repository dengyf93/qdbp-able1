package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.MapTools.MergeOptions;
import com.gitee.qdbp.tools.utils.MapTools.MergeMode;

@Test
public class MapMergeTest {

    @Test
    public void testAutoMergeSimpleList() {
        // q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,w,s,x,e,r,t,y,u,d,c
        List<String> a = StringTools.splits("q,w,e,r,t,y,u");
        List<String> b = StringTools.splits("w,s,x,e,t,d,c");
        List<Object> c = MapTools.merging(a, b);
        List<String> d = StringTools.splits("q,w,s,x,e,r,t,y,u,d,c");
        System.out.println("========= AUTO ===========");
        System.out.println(c);
        System.out.println(d);
        AssertTools.assertDeepEquals(c, d);
    }

    @Test
    public void testAppendMergeSimpleList() {
        MergeOptions options = new MergeOptions().setListMergeMode(MergeMode.APPEND);
        // q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,r,y,u,w,s,x,e,t,d,c
        List<String> a = StringTools.splits("q,w,e,r,t,y,u");
        List<String> b = StringTools.splits("w,s,x,e,t,d,c");
        List<String> c = MapTools.merging(a, b, options);
        List<String> d = StringTools.splits("q,r,y,u,w,s,x,e,t,d,c");
        System.out.println("========= APPEND ===========");
        System.out.println(c);
        System.out.println(d);
        AssertTools.assertDeepEquals(c, d);
    }

    @Test
    public void testPrependMergeSimpleList() {
        MergeOptions options = new MergeOptions().setListMergeMode(MergeMode.PREPEND);
        // q,w,e,r,t,y,u + w,s,x,e,t,d,c = w,s,x,e,t,d,c,q,r,y,u
        List<String> a = StringTools.splits("q,w,e,r,t,y,u");
        List<String> b = StringTools.splits("w,s,x,e,t,d,c");
        List<String> c = MapTools.merging(a, b, options);
        List<String> d = StringTools.splits("w,s,x,e,t,d,c,q,r,y,u");
        System.out.println("========= PREPEND ===========");
        System.out.println(c);
        System.out.println(d);
        AssertTools.assertDeepEquals(c, d);
    }

    @Test
    public void testOverrideMergeSimpleList() {
        MergeOptions options = new MergeOptions().setListMergeMode(MergeMode.OVERRIDE);
        // q,w,e,r,t,y,u + w,s,x,e,t,d,c = w,s,x,e,t,d,c
        List<String> a = StringTools.splits("q,w,e,r,t,y,u");
        List<String> b = StringTools.splits("w,s,x,e,t,d,c");
        List<String> c = MapTools.merging(a, b, options);
        List<String> d = StringTools.splits("w,s,x,e,t,d,c");
        AssertTools.assertDeepEquals(c, d);
    }

    @Test
    public void testMergeUserInfo() throws IOException {
        URL url = PathTools.findClassResource(MapMergeTest.class, "MapMergeTest.yml");
        String content = PathTools.downloadString(url);
        Map<String, Object> map = YamlTools.parseAsMap(content);
        Map<String, Object> object1 = MapTools.getSubMap(map, "object1");
        Map<String, Object> object2 = MapTools.getSubMap(map, "object2");

        Map<String, Object> expected = MapTools.getSubMap(map, "merged");

        MergeOptions options = new MergeOptions().addListItemKeys("id");
        Map<String, Object> object3 = MapTools.merging(object1, object2, options);

        JsonFeature.Serialization feature = JsonFeature.serialization().setPrettyFormat(true);
        System.out.println(JsonTools.toJsonString(object3, feature));

        AssertTools.assertDeepEquals(object3, expected);
    }

    @Test
    public void testDiffUserInfo() throws IOException {
        URL url = PathTools.findClassResource(MapMergeTest.class, "MapMergeTest.yml");
        String content = PathTools.downloadString(url);
        Map<String, Object> map = YamlTools.parseAsMap(content);
        Map<String, Object> object1 = MapTools.getSubMap(map, "object1");
        Map<String, Object> object2 = MapTools.getSubMap(map, "object2");

        Map<String, Object> expected = MapTools.getSubMap(map, "merged");

        MergeOptions options = new DiffOptions().addListItemKeys("id");
        Map<String, Object> object3 = MapTools.merging(object1, object2, options);

        JsonFeature.Serialization feature = JsonFeature.serialization().setPrettyFormat(true);
        System.out.println(JsonTools.toJsonString(object3, feature));

        // AssertTools.assertDeepEquals(object3, expected);
    }

    private static class DiffOptions extends MergeOptions {

        /** 决定新的字段值 (提供外部介入途径) **/
        @Override
        public <T> Object resolveNewValue(String fieldPath, T older, T newer) {
            System.out.println("NewValue: " + fieldPath);
            if (VerifyTools.equals(older, newer)) {
                return null;
            } else {
                return MapTools.create("oldValue", older, "newValue", newer);
            }
        }

        /** 决定旧的字段值 (提供外部介入途径) **/
        @Override
        public <T> Object resolveOldValue(String fieldPath, T older, T newer) {
            System.out.println("OldValue: " + fieldPath);
            if (VerifyTools.equals(older, newer)) {
                return null;
            } else {
                return MapTools.create("oldValue", older, "newValue", newer);
            }
        }
    }
}
