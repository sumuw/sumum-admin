package com.sumum.common.excel;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.sumum.common.excel.annotation.ExcelDictConvert;
import com.sumum.common.excel.convert.DictConvert;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类
 * 基于EasyExcel封装的导入导出工具
 *
 * @author sumum
 */
@Slf4j
public class ExcelUtils {

    /**
     * 导出Excel
     *
     * @param response 响应
     * @param fileName 文件名（不含后缀）
     * @param clazz    Excel实体类
     * @param data     数据列表
     */
    public static <T> void export(HttpServletResponse response, String fileName, Class<T> clazz, List<T> data) {
        try {
            // 设置响应头
            setResponseHeader(response, fileName);

            // 写入Excel
            EasyExcel.write(response.getOutputStream(), clazz)
                .registerConverter(new DictConvert())
                .sheet("数据")
                .doWrite(data);
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败：" + e.getMessage());
        }
    }

    /**
     * 导出Excel（多Sheet）
     *
     * @param response  响应
     * @param fileName  文件名
     * @param sheetList 多Sheet数据 [{sheetName, clazz, data}]
     */
    public static void exportMultiSheet(HttpServletResponse response, String fileName, 
                                        List<SheetData<?>> sheetList) {
        try {
            setResponseHeader(response, fileName);

            ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).build();
            for (int i = 0; i < sheetList.size(); i++) {
                SheetData<?> sheetData = sheetList.get(i);
                WriteSheet writeSheet = EasyExcel.writerSheet(i, sheetData.getSheetName())
                    .head(sheetData.getClazz())
                    .registerConverter(new DictConvert())
                    .build();
                excelWriter.write(sheetData.getData(), writeSheet);
            }
            excelWriter.finish();
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败：" + e.getMessage());
        }
    }

    /**
     * 导出模板
     *
     * @param response 响应
     * @param fileName 文件名
     * @param clazz    Excel实体类
     */
    public static <T> void exportTemplate(HttpServletResponse response, String fileName, Class<T> clazz) {
        export(response, fileName, clazz, new ArrayList<>());
    }

    /**
     * 导入Excel
     *
     * @param inputStream 输入流
     * @param clazz       Excel实体类
     * @return 数据列表
     */
    public static <T> List<T> importExcel(InputStream inputStream, Class<T> clazz) {
        return EasyExcel.read(inputStream)
            .head(clazz)
            .registerConverter(new DictConvert())
            .sheet()
            .doReadSync();
    }

    /**
     * 导入Excel（带监听器，支持校验）
     *
     * @param inputStream 输入流
     * @param clazz       Excel实体类
     * @param listener    监听器
     */
    public static <T> void importExcel(InputStream inputStream, Class<T> clazz, 
                                       ExcelListener<T> listener) {
        EasyExcel.read(inputStream, clazz, listener)
            .registerConverter(new DictConvert())
            .sheet()
            .doRead();
    }

    /**
     * 设置响应头
     */
    private static void setResponseHeader(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
    }

    /**
     * Sheet数据封装
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class SheetData<T> {
        private String sheetName;
        private Class<T> clazz;
        private List<T> data;
    }
}
