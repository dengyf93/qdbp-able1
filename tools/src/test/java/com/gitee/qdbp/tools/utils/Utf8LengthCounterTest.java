package com.gitee.qdbp.tools.utils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class Utf8LengthCounterTest {

    @Test
    public void testUtf8Length() {
        Charset utf8 = StandardCharsets.UTF_8;
        AllCodepointsIterator iterator = new AllCodepointsIterator();
        while (iterator.hasNext()) {
            String test = new String(Character.toChars(iterator.next()));
            Assert.assertEquals(test.getBytes(utf8).length, StringTools.getUtf8Length(test));
        }
    }

    private static class AllCodepointsIterator {

        // see http://unicode.org/glossary/
        private static final int MAX = 0x10FFFF;
        private static final int SURROGATE_FIRST = 0xD800;
        private static final int SURROGATE_LAST = 0xDFFF;
        private int codepoint = 0;

        public boolean hasNext() {
            return codepoint < MAX;
        }

        public int next() {
            int ret = codepoint;
            codepoint = next(codepoint);
            return ret;
        }

        private int next(int codepoint) {
            while (codepoint++ < MAX) {
                if (codepoint == SURROGATE_FIRST) {
                    codepoint = SURROGATE_LAST + 1;
                }
                if (!Character.isDefined(codepoint)) {
                    continue;
                }
                return codepoint;
            }
            return MAX;
        }
    }
}
