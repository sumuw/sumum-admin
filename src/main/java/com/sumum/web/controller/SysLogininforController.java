package com.sumum.web.controller;

import com.sumum.common.core.domain.R;
import com.sumum.common.core.domain.TableDataInfo;
import com.sumum.system.domain.SysLogininfor;
import com.sumum.system.service.ISysLogininforService;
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
 * 系统访问日志
 *
 * @author sumum
 */
@RestController
@RequestMapping("/monitor/logininfor")
public class SysLogininforController {

    @Autowired
    private ISysLogininforService logininforService;

    /**
     * 获取登录日志列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/list")
    public TableDataInfo<SysLogininfor> list(SysLogininfor logininfor,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        return new TableDataInfo<>(list, list.size());
    }

    /**
     * 删除登录日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @DeleteMapping("/{infoIds}")
    public R<Void> remove(@PathVariable Long[] infoIds) {
        return logininforService.deleteLogininforByIds(infoIds) > 0 ? R.ok() : R.fail();
    }

    /**
     * 清空登录日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        logininforService.cleanLogininfor();
        return R.ok();
    }
}
