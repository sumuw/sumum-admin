package com.sumum.common.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel导入监听器
 * 支持数据校验和错误收集
 *
 * @author sumum
 */
@Slf4j
public class ExcelListener<T> extends AnalysisEventListener<T> {

    /** 数据列表 */
    private List<T> dataList = new ArrayList<>();

    /** 错误列表 */
    private List<String> errorList = new ArrayList<>();

    /** 当前行号 */
    private int currentRow = 0;

    @Override
    public void invoke(T data, AnalysisContext context) {
        currentRow++;
        // 可以在这里添加数据校验逻辑
        if (validate(data)) {
            dataList.add(data);
        }
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        log.debug("表头：{}", headMap);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.debug("导入完成，共{}条数据，{}条错误", dataList.size(), errorList.size());
    }

    /**
     * 数据校验（子类可重写）
     */
    protected boolean validate(T data) {
        return true;
    }

    /**
     * 添加错误信息
     */
    protected void addError(int row, String message) {
        errorList.add("第" + row + "行：" + message);
    }

    /**
     * 是否有错误
     */
    public boolean hasErrors() {
        return !errorList.isEmpty();
    }

    /**
     * 获取数据列表
     */
    public List<T> getDataList() {
        return dataList;
    }

    /**
     * 获取错误列表
     */
    public List<String> getErrorList() {
        return errorList;
    }

    /**
     * 获取错误数量
     */
    public int getErrorCount() {
        return errorList.size();
    }
}
