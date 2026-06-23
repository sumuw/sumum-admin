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
 * 用户Excel实体类
 *
 * @author sumum
 */
@Data
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(20)
public class UserExcel implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "用户序号", index = 0)
    @ColumnWidth(10)
    private Long userId;

    @ExcelProperty(value = "用户名称", index = 1)
    @ColumnWidth(15)
    private String userName;

    @ExcelProperty(value = "用户昵称", index = 2)
    @ColumnWidth(15)
    private String nickName;

    @ExcelProperty(value = "部门", index = 3)
    @ColumnWidth(15)
    private String deptName;

    @ExcelProperty(value = "手机号码", index = 4)
    @ColumnWidth(15)
    private String phonenumber;

    @ExcelProperty(value = "邮箱", index = 5)
    @ColumnWidth(25)
    private String email;

    @ExcelProperty(value = "性别", index = 6)
    @ExcelDictConvert(dictType = "sys_user_sex")
    @ColumnWidth(10)
    private String sex;

    @ExcelProperty(value = "状态", index = 7)
    @ExcelDictConvert(dictType = "sys_normal_disable")
    @ColumnWidth(10)
    private String status;

    @ExcelProperty(value = "创建时间", index = 8)
    @ColumnWidth(20)
    private Date createTime;

    @ExcelProperty(value = "备注", index = 9)
    @ColumnWidth(30)
    private String remark;
}
