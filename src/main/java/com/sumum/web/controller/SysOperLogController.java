package com.sumum.web.controller;

import com.sumum.common.core.domain.R;
import com.sumum.common.core.domain.TableDataInfo;
import com.sumum.system.domain.SysOperLog;
import com.sumum.system.service.ISysOperLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 操作日志记录
 *
 * @author sumum
 */
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperLogController {

    @Autowired
    private ISysOperLogService operLogService;

    /**
     * 获取操作日志列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    public TableDataInfo<SysOperLog> list(SysOperLog operLog,
                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        return new TableDataInfo<>(list, list.size());
    }

    /**
     * 删除操作日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    public R<Void> remove(@PathVariable Long[] operIds) {
        return operLogService.deleteOperLogByIds(operIds) > 0 ? R.ok() : R.fail();
    }

    /**
     * 清空操作日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        operLogService.cleanOperLog();
        return R.ok();
    }
}
