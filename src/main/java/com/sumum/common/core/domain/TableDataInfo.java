package com.sumum.common.core.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装
 *
 * @author sumum
 */
@Data
public class TableDataInfo<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 列表数据 */
    private List<T> rows;

    /** 消息 */
    private String msg;

    public TableDataInfo() {}

    public TableDataInfo(List<T> list, long total) {
        this.rows = list;
        this.total = total;
    }
}
