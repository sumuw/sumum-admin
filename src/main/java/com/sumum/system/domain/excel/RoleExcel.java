package com.sumum.system.domain.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.sumum.common.excel.annotation.ExcelDictConvert;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 角色Excel实体类
 *
 * @author sumum
 */
@Data
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(20)
public class RoleExcel implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "角色序号", index = 0)
    @ColumnWidth(10)
    private Long roleId;

    @ExcelProperty(value = "角色名称", index = 1)
    @ColumnWidth(20)
    private String roleName;

    @ExcelProperty(value = "权限字符", index = 2)
    @ColumnWidth(20)
    private String roleKey;

    @ExcelProperty(value = "显示顺序", index = 3)
    @ColumnWidth(10)
    private Integer roleSort;

    @ExcelProperty(value = "状态", index = 4)
    @ExcelDictConvert(dictType = "sys_normal_disable")
    @ColumnWidth(10)
    private String status;

    @ExcelProperty(value = "创建时间", index = 5)
    @ColumnWidth(20)
    private Date createTime;

    @ExcelProperty(value = "备注", index = 6)
    @ColumnWidth(30)
    private String remark;
}
