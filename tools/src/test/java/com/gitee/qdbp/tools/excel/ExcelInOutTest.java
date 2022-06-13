package com.gitee.qdbp.tools.excel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import com.alibaba.fastjson.JSONException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.tools.excel.model.RowInfo;
import com.gitee.qdbp.tools.excel.utils.MetadataTools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.PropertyTools;

public class ExcelInOutTest {

    private static class Callback extends ImportCallback {

        /** 版本序列号 **/
        private static final long serialVersionUID = 1L;

        private final int index;
        private final List<EmployeeInfo> employees = new ArrayList<>();

        public Callback(int index) {
            this.index = index;
        }

        @Override
        public void callback(Map<String, Object> map, RowInfo row) throws ServiceException {
            EmployeeInfo model;
            try {
                model = JsonTools.mapToBean(map, EmployeeInfo.class);
                employees.add(model);
            } catch (JSONException e) {
                throw new ServiceException(ExcelErrorCode.EXCEL_DATA_FORMAT_ERROR, e);
            }
            System.out.println(index + "\timport: " + JsonTools.toLogString(model));
        }
    }

    public static void main(String[] args) throws Exception {
        URL path = PathTools.findClassResource(ExcelInOutTest.class, "ExcelInOutTest.properties");
        System.out.println(path);
        Properties original = PropertyTools.load(path, "UTF-8");
        Properties common = PropertyTools.filter(original, "common."); // 公共配置
        Properties test1 = PropertyTools.filter(original, "test.1."); // 测试1的配置
        Properties test2 = PropertyTools.filter(original, "test.2."); // 测试2的配置
        test(PropertyTools.concat(new Properties(), common, test1), 1);
        test(PropertyTools.concat(new Properties(), common, test2), 2);
    }

    private static void test(Properties properties, int index) throws Exception {

        URL xlsx = PathTools.findClassResource(ExcelInOutTest.class, "员工信息导入." + index + ".xlsx");
        XMetadata metadata = MetadataTools.parseProperties(properties);
        XExcelParser parser = new XExcelParser(metadata);

        // 导入
        List<EmployeeInfo> employees;
        try (InputStream is = xlsx.openStream()) {
            Callback callback = new Callback(index);
            parser.parse(is, callback);
            int fail = callback.getFailed().size();
            int succ = callback.getTotal() - fail;
            String m = String.format("%s\tfinished: succ=%s, fail=%s", index, succ, fail);
            System.out.println(m + JsonTools.newlineLogs(callback));
            employees = callback.employees;
            if (succ != 8 || fail != 2) {
                throw new Exception("不符合预期结果: index=" + index + ", succ!=8, fail!=2");
            }
        }

        URL tpl = PathTools.findClassResource(ExcelInOutTest.class, "员工信息(模板)." + index + ".xlsx");
        String save = "D:/员工信息导出." + index + ".%s.xlsx";
        XExcelExporter exporter = new XExcelExporter(metadata);

        // 导出
        int count = 5;
        for (int i = 0; i < count; i++) {
            List<EmployeeInfo> list = new ArrayList<>();
            for (int j = i; j < count; j++) {
                list.addAll(employees);
            }
            new Runner(index, exporter, list, tpl, String.format(save, i + 1)).start();
        }
    }

    private static class Runner extends Thread {

        private final int index;
        private final XExcelExporter exporter;
        private final List<?> data;
        private final URL template;
        private final String savepath;

        public Runner(int index, XExcelExporter exporter, List<?> data, URL template, String savepath) {
            this.index = index;
            this.exporter = exporter;
            this.data = data;
            this.template = template;
            this.savepath = savepath;
        }

        public void run() {

            Date start = new Date();

            System.out.println(index + "\t" + this.getName() + " start --> " + DateTools.toNormativeString(start));

            File file = new File(savepath);
            try (InputStream input = template.openStream(); OutputStream out = new FileOutputStream(file)) {
                exporter.export(data, input, out);
                System.out.println(index + "\t" + this.getName() + " export successful, " + file.getAbsolutePath());
            } catch (IOException | ServiceException e) {
                e.printStackTrace();
            }

            System.out.println(index + "\t" + this.getName() + " done --> " + ConvertTools.toDuration(start, true));
        }
    }
}
