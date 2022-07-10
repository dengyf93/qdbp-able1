package com.gitee.qdbp.tools.excel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.List;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.tools.excel.utils.ExcelHelper;
import com.gitee.qdbp.tools.files.FileTools;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * Excel导出
 *
 * @author zhaohuihua
 * @version 160302
 */
public class XExcelExporter {

    private static final Logger log = LoggerFactory.getLogger(XExcelExporter.class);

    private final XMetadata metadata;

    public XExcelExporter(XMetadata metadata) {
        this.metadata = metadata;
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件路径
     * @param saveFile 保存的文件路径
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, File templateFile, File saveFile) throws ServiceException {
        FileTools.mkdirsIfNotExists(saveFile);
        try (InputStream input = new FileInputStream(templateFile)) {
            try (OutputStream output = new FileOutputStream(saveFile)) {
                export(data, input, output, null);
            } catch (FileNotFoundException e) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(saveFile.getPath());
            } catch (IOException e) {
                log.error("write excel error.", e);
                throw new ServiceException(FileErrorCode.FILE_WRITE_ERROR, e);
            }
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(templateFile.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param saveFile 保存的文件路径
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, URL templateFile, File saveFile) throws ServiceException {
        FileTools.mkdirsIfNotExists(saveFile);
        try (InputStream input = templateFile.openStream()) {
            try (OutputStream output = new FileOutputStream(saveFile)) {
                export(data, input, output, null);
            } catch (FileNotFoundException e) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(saveFile.getPath());
            } catch (IOException e) {
                log.error("write excel error.", e);
                throw new ServiceException(FileErrorCode.FILE_WRITE_ERROR, e);
            }
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(templateFile));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param output 输出流
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, File templateFile, OutputStream output) throws ServiceException {
        try (InputStream input = new FileInputStream(templateFile)) {
            this.export(data, input, output, null);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(templateFile.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param output 输出流
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, URL templateFile, OutputStream output) throws ServiceException {
        try (InputStream input = templateFile.openStream()) {
            this.export(data, input, output, null);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(templateFile));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param template 模板文件输入流
     * @param output 输出流
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, InputStream template, OutputStream output) throws ServiceException {
        this.export(data, template, output, null);
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件路径
     * @param saveFile 保存的文件路径
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, File templateFile, File saveFile, ExportCallback callback)
            throws ServiceException {
        FileTools.mkdirsIfNotExists(saveFile);
        try (InputStream input = new FileInputStream(templateFile)) {
            try (OutputStream output = new FileOutputStream(saveFile)) {
                export(data, input, output, callback);
            } catch (FileNotFoundException e) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(saveFile.getPath());
            } catch (IOException e) {
                log.error("write excel error.", e);
                throw new ServiceException(FileErrorCode.FILE_WRITE_ERROR, e);
            }
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(templateFile.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param saveFile 保存的文件路径
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, URL templateFile, File saveFile, ExportCallback callback) throws ServiceException {
        FileTools.mkdirsIfNotExists(saveFile);
        try (InputStream input = templateFile.openStream()) {
            try (OutputStream output = new FileOutputStream(saveFile)) {
                export(data, input, output, callback);
            } catch (FileNotFoundException e) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(saveFile.getPath());
            } catch (IOException e) {
                log.error("write excel error.", e);
                throw new ServiceException(FileErrorCode.FILE_WRITE_ERROR, e);
            }
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(templateFile));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param output 输出流
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, File templateFile, OutputStream output, ExportCallback callback)
            throws ServiceException {
        try (InputStream input = new FileInputStream(templateFile)) {
            this.export(data, input, output, callback);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(templateFile.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * Excel导出
     *
     * @param data 待导出的数据
     * @param templateFile 模板文件
     * @param output 输出流
     * @throws ServiceException 处理失败
     */
    public void export(List<?> data, URL templateFile, OutputStream output, ExportCallback callback)
            throws ServiceException {
        try (InputStream input = templateFile.openStream()) {
            this.export(data, input, output, callback);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(templateFile));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    public void export(List<?> data, InputStream template, OutputStream output, ExportCallback callback)
            throws ServiceException {

        if (callback == null) {
            callback = new ExportCallback();
        }

        try (Workbook wb = WorkbookFactory.create(template)) {

            callback.init(wb, metadata);
            Sheet sheet = wb.getSheetAt(0);

            if (callback.onSheetStart(sheet, metadata, data)) {
                ExcelHelper.fill(data, sheet, metadata, callback);
                callback.onSheetFinished(sheet, metadata, data);
            }

            // 计算所有公式
            // sheet.setForceFormulaRecalculation(true); // 设置Excel打开的时候计算
            wb.getCreationHelper().createFormulaEvaluator().evaluateAll(); // 事先计算

            callback.finish(wb, metadata);

            try {
                wb.write(output);
            } catch (FileNotFoundException e) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND);
            } catch (Exception e) {
                log.error("write excel error.", e);
                throw new ServiceException(FileErrorCode.FILE_WRITE_ERROR);
            }
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND);
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        } catch (Exception e) {
            // poi-ooxml-3.17: org.apache.poi.POIXMLException
            // poi-ooxml-4.1.2: org.apache.poi.ooxml.POIXMLException
            log.error("read excel error.", e);
            if ("InvalidFormatException".equals(e.getClass().getSimpleName())) {
                throw new ServiceException(FileErrorCode.FILE_FORMAT_ERROR, e);
            } else {
                throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
            }
        }
    }
}
