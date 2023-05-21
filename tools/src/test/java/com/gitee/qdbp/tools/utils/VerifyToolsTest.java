package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * VerifyToolsTest
 *
 * @author zhaohuihua
 * @version 20230327
 */
@Test
public class VerifyToolsTest {

    @Test
    public void testJsonObjectString() {
        {
            boolean result = VerifyTools.isJsonObjectString("{}");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonObjectString("{  }");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonObjectString("{a:'11'}");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonObjectString("{aaa}");
            Assert.assertFalse(result);
        }
    }

    @Test
    public void testJsonArrayString() {
        {
            boolean result = VerifyTools.isJsonArrayString("{}");
            Assert.assertFalse(result);
        }
        {
            boolean result = VerifyTools.isJsonArrayString("[]");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonArrayString("[  ]");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonArrayString("[1,2,3]");
            Assert.assertTrue(result);
        }
        {
            boolean result = VerifyTools.isJsonArrayString("[ {a:'11'} ]");
            Assert.assertTrue(result);
        }
    }
}
