package com.sumum.web.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.sumum.common.core.domain.R;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 服务器监控
 *
 * @author sumum
 */
@RestController
@RequestMapping("/monitor/server")
public class ServerController {

    /**
     * 获取服务器信息
     */
    @PreAuthorize("@ss.hasPermi('monitor:server:list')")
    @GetMapping()
    public R<Map<String, Object>> getInfo() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();

        // JVM信息
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapMemory = memory.getHeapMemoryUsage();
        MemoryUsage nonHeapMemory = memory.getNonHeapMemoryUsage();

        Map<String, Object> jvm = new HashMap<>();
        jvm.put("name", runtime.getVmName());
        jvm.put("version", runtime.getVmVersion());
        jvm.put("startTime", DateUtil.date(runtime.getStartTime()));
        jvm.put("runTime", DateUtil.formatBetween(System.currentTimeMillis() - runtime.getStartTime()));
        jvm.put("heapMax", cn.hutool.core.util.StrUtil.format("{} MB", heapMemory.getMax() / 1024 / 1024));
        jvm.put("heapUsed", cn.hutool.core.util.StrUtil.format("{} MB", heapMemory.getUsed() / 1024 / 1024));
        jvm.put("heapUsage", cn.hutool.core.util.StrUtil.format("{}%", Math.round(heapMemory.getUsed() * 100.0 / heapMemory.getMax())));
        jvm.put("nonHeapMax", cn.hutool.core.util.StrUtil.format("{} MB", nonHeapMemory.getMax() / 1024 / 1024));
        jvm.put("nonHeapUsed", cn.hutool.core.util.StrUtil.format("{} MB", nonHeapMemory.getUsed() / 1024 / 1024));
        result.put("jvm", jvm);

        // 系统信息
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        Map<String, Object> sys = new HashMap<>();
        sys.put("osName", os.getName());
        sys.put("osArch", os.getArch());
        sys.put("osVersion", os.getVersion());
        sys.put("processors", os.getAvailableProcessors());
        result.put("sys", sys);

        // 内存信息（简化版）
        Runtime runtimeObj = Runtime.getRuntime();
        Map<String, Object> mem = new HashMap<>();
        mem.put("total", cn.hutool.core.util.StrUtil.format("{} MB", runtimeObj.totalMemory() / 1024 / 1024));
        mem.put("free", cn.hutool.core.util.StrUtil.format("{} MB", runtimeObj.freeMemory() / 1024 / 1024));
        mem.put("used", cn.hutool.core.util.StrUtil.format("{} MB", (runtimeObj.totalMemory() - runtimeObj.freeMemory()) / 1024 / 1024));
        mem.put("usage", cn.hutool.core.util.StrUtil.format("{}%", Math.round((runtimeObj.totalMemory() - runtimeObj.freeMemory()) * 100.0 / runtimeObj.totalMemory())));
        result.put("mem", mem);

        return R.ok(result);
    }
}
