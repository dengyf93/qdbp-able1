package com.gitee.qdbp.able.map.merge;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.map.merge.MapMerger.Customization;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeMode;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeOptions;
import com.gitee.qdbp.able.map.merge.MapMerger.RetrievalStrategy;
import com.gitee.qdbp.able.matches.EndsStringMatcher;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;
import com.gitee.qdbp.tools.utils.YamlTools;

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
        MergeOptions options = MapTools.merger().registry().getSimpleOptions()
                .copy().setListMergeMode(MergeMode.APPEND);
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
        MergeOptions options = MapTools.merger().registry().getSimpleOptions()
                .copy().setListMergeMode(MergeMode.PREPEND);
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
        MergeOptions options = MapTools.merger().registry().getSimpleOptions()
                .copy().setListMergeMode(MergeMode.OVERRIDE);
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

        MergeOptions options = MapTools.merger().registry().getConfigOptions()
                .copy()
                .addListItemKeys("id")
                .setCustomization(MyCustomization.defaults)
                .lockToUnmodifiable();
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

        Map<String, Object> expected = MapTools.getSubMap(map, "diff");

        MapMerger merger = MapTools.merger().copy();
        merger.registry().setRetrievalStrategy(new DiffStrategy()).lockToUnmodifiable();

        MergeOptions options = MapTools.merger().registry().getConfigOptions()
                .copy()
                .addListItemKeys("id")
                .setIgnoreFieldMatcher(new EndsStringMatcher("AsJson"))
                .lockToUnmodifiable();
        Map<String, Object> object3 = merger.merging(object1, object2, options);

        System.out.println("=========== DIFF =============");
        System.out.println(YamlTools.toYamlString(object3));

        AssertTools.assertDeepEquals(object3, expected);
    }


    private static class MyCustomization implements Customization {

        public static final MyCustomization defaults = new MyCustomization();

        @Override
        public MergeOptions resolve(String fieldPath, MergeOptions defaults) {
            if (StringTools.endsWord(fieldPath, "AsJson")) {
                return defaults.copy().setListItemKeys("code");
            } else {
                return defaults;
            }
        }
    }

    private static class DiffStrategy implements RetrievalStrategy {

        @Override
        public Object resolveNewValue(String fieldPath, Object newer) {
            return resolveNewValue(fieldPath, null, newer);
        }

        @Override
        public Object resolveOldValue(String fieldPath, Object older) {
            return resolveOldValue(fieldPath, older, null);
        }

        /** 决定新的字段值 (提供外部介入途径) **/
        @Override
        public <T> Object resolveNewValue(String fieldPath, T older, T newer) {
            System.out.println("NewValue: " + fieldPath);
            String fieldName = StringTools.removePrefixAt(fieldPath, '.');
            if ("id".equals(fieldName)) {
                return newer != null ? newer : older;
            }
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
