package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.StringWithAttrs;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.json.JsonService;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * JsonService实现类查找
 *
 * @author zhaohuihua
 * @version 20230126
 */
class JsonFactory {

    private static JsonService DEFAULT_JSON_SERVICE;
    private static ServiceException FIND_EXCEPTION;

    private static final String BASE_SERVICE_CLASS = "com.gitee.qdbp.json.JsonServiceForBase";

    public static boolean enabled() {
        if (DEFAULT_JSON_SERVICE == null && FIND_EXCEPTION == null) {
            doFindDefaultJsonService();
        }
        return DEFAULT_JSON_SERVICE != null;
    }

    public static void setDefaultJsonService(JsonService jsonService) {
        VerifyTools.requireNonNull(jsonService, "jsonService");
        DEFAULT_JSON_SERVICE = jsonService;
        FIND_EXCEPTION = null;
    }

    public static JsonService findDefaultJsonService() {
        if (DEFAULT_JSON_SERVICE == null && FIND_EXCEPTION == null) {
            doFindDefaultJsonService();
        }
        if (FIND_EXCEPTION != null) {
            throw FIND_EXCEPTION;
        } else {
            return DEFAULT_JSON_SERVICE;
        }
    }

    private static void doFindDefaultJsonService() {
        try {
            Class.forName(BASE_SERVICE_CLASS);
        } catch (ClassNotFoundException e) {
            FIND_EXCEPTION = new ServiceException(ResultCode.SERVER_INNER_ERROR).setDetails("Missing qdbp-json.jar");
            return;
        }

        try {
            DEFAULT_JSON_SERVICE = findConfigJsonService();
        } catch (ServiceException e) {
            FIND_EXCEPTION = e;
        } catch (Exception e) {
            FIND_EXCEPTION = new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        }
    }

    private static synchronized JsonService findConfigJsonService() {
        String configPath = "settings/global/json-service.yml";
        List<URL> urls = PathTools.scanResources(configPath);

        URL url = urls.get(0);
        String string;
        String path = PathTools.getJarRelativePath(url);
        try {
            string = PathTools.downloadString(url);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails(path);
        }
        Map<String, String> roots = RuleTools.splitRuleKeyValues(string).asMap();
        String rootValue = roots.get("json-service");
        if (VerifyTools.isBlank(rootValue)) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("json-service config missing --> " + path);
        }
        List<StringWithAttrs> contents = RuleTools.splitRuleWithAttrs(rootValue);
        if (contents.isEmpty()) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("json-service config error --> " + path);
        }
        List<String> names = new ArrayList<>();
        for (StringWithAttrs content : contents) {
            String name = StringTools.trimRight(content.getString(), ':', ' ');
            if (VerifyTools.isBlank(content.getAttrs())) {
                String msg = "json-service.{} config error --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, name, path);
            }
            Map<String, String> attrs = content.getAttrs().asMap();
            String serviceType = attrs.get("serviceClass");
            String requiredType = attrs.get("requiredClass");
            if (VerifyTools.isBlank(serviceType)) {
                String msg = "json-service.{} missing 'serviceClass' --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, name, path);
            }
            if (VerifyTools.isBlank(requiredType)) {
                String msg = "json-service.{} missing 'requiredClass' --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, name, path);
            }
            try {
                Class.forName(requiredType);
            } catch (ClassNotFoundException ignore) {
                // requiredClass不在jvm当中
                names.add(name);
                continue;
            }
            Class<?> serviceClass;
            try {
                serviceClass = Class.forName(serviceType);
            } catch (ClassNotFoundException e) {
                // serviceClass不在jvm当中
                String msg = "json-service.{}.serviceClass not found: {} --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR, e).setDetails(msg, name, serviceType, path);
            }
            if (!JsonService.class.isAssignableFrom(serviceClass)) {
                // serviceClass不是JsonService的子类
                String msg = "json-service.{}.serviceClass is not implements JsonService: {} --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, name, serviceType, path);
            }
            try {
                return (JsonService) serviceClass.newInstance();
            } catch (Exception e) {
                // 初始化服务类失败
                String msg = "json-service.{}.serviceClass new instance error: {} --> {}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR, e).setDetails(msg, name, serviceType, path);
            }
        }
        // 所有requiredClass都不在jvm当中
        String msg = "JsonService instance not found for [{}] --> {}";
        String traces = ConvertTools.joinToString(names);
        throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, traces, path);
    }
}
