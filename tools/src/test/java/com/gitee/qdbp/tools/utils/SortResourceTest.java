package com.gitee.qdbp.tools.utils;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.files.PathTools;

@Test
public class SortResourceTest {
    
    private static Logger log = LoggerFactory.getLogger(SortResourceTest.class);

    @Test
    public void testGetClasspathRelativePath() throws MalformedURLException {
        List<URL> urls = getTestUrls();
        log.debug("-- getClasspathRelativePath");
        for (URL url : urls) {
            String relativePath = PathTools.getClasspathRelativePath(url);
            log.debug(relativePath + '\t' + url.toString());
            if (relativePath.contains("resultCode")) {
                Assert.assertEquals(relativePath, "settings/i18n/resultCode.properties");
            } else {
                Assert.assertEquals(relativePath, "settings/i18n/base.properties");
            }
        }
    }

    @Test
    public void testSortResources() throws MalformedURLException {
        List<URL> urls = getTestUrls();
        PathTools.sortResources(urls);
        log.debug("-- sortResources");
        for (URL url : urls) {
            log.debug(url.toString());
        }
        AssertTools.assertDeepEquals(urls, getSortedUrls());
    }

    private List<URL> getTestUrls() throws MalformedURLException {
        List<URL> urls = new ArrayList<>();
        urls.add(new URL("jar:file:/home/project/vmall-core.jar!/settings/i18n/base.properties"));
        urls.add(new URL("file:/home/project/classes/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/vmall-system.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-jdbc-core.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/vmall-core.jar!/settings/i18n/resultCode.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-able.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-general-biz.jar!/settings/i18n/base.properties"));
        urls.add(new URL("file:/home/project/classes/settings/i18n/resultCode.properties"));
        return urls;
    }

    private List<URL> getSortedUrls() throws MalformedURLException {
        List<URL> urls = new ArrayList<>();
        urls.add(new URL("file:/home/project/classes/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/vmall-system.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/vmall-core.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-general-biz.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-jdbc-core.jar!/settings/i18n/base.properties"));
        urls.add(new URL("jar:file:/home/project/qdbp-able.jar!/settings/i18n/base.properties"));
        urls.add(new URL("file:/home/project/classes/settings/i18n/resultCode.properties"));
        urls.add(new URL("jar:file:/home/project/vmall-core.jar!/settings/i18n/resultCode.properties"));
        return urls;
    }
}
