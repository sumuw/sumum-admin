package com.sumum.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sumum.common.core.domain.R;
import com.sumum.common.core.domain.TableDataInfo;
import com.sumum.oss.domain.SysOss;
import com.sumum.oss.domain.SysOssConfig;
import com.sumum.oss.mapper.SysOssConfigMapper;
import com.sumum.oss.model.OssConfig;
import com.sumum.oss.model.OssResult;
import com.sumum.oss.service.ISysOssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传Controller
 *
 * @author sumum
 */
@RestController
@RequestMapping("/system/oss")
public class SysOssController {

    @Autowired
    private ISysOssService ossService;

    @Autowired
    private SysOssConfigMapper ossConfigMapper;

    /**
     * 上传文件（最简调用）
     */
    @PostMapping("/upload")
    public R<OssResult> upload(@RequestParam("file") MultipartFile file) {
        OssResult result = ossService.upload(file);
        if (result.isSuccess()) {
            return R.ok(result, "上传成功");
        }
        return R.fail(result.getErrorMsg());
    }

    /**
     * 上传文件（指定配置key）
     */
    @PostMapping("/upload/{configKey}")
    public R<OssResult> upload(@PathVariable String configKey, @RequestParam("file") MultipartFile file) {
        OssResult result = ossService.upload(configKey, file);
        if (result.isSuccess()) {
            return R.ok(result, "上传成功");
        }
        return R.fail(result.getErrorMsg());
    }

    /**
     * 获取文件列表
     */
    @PreAuthorize("@ss.hasPermi('system:oss:list')")
    @GetMapping("/list")
    public TableDataInfo<SysOss> list(SysOss oss,
                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SysOss> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOss> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(oss.getFileName() != null, SysOss::getFileName, oss.getFileName());
        wrapper.like(oss.getStorageType() != null, SysOss::getStorageType, oss.getStorageType());
        wrapper.orderByDesc(SysOss::getCreateTime);
        Page<SysOss> result = ossService.page(page, wrapper);
        return new TableDataInfo<>(result.getRecords(), result.getTotal());
    }

    /**
     * 删除文件
     */
    @PreAuthorize("@ss.hasPermi('system:oss:remove')")
    @DeleteMapping("/{ossIds}")
    public R<Void> delete(@PathVariable Long[] ossIds) {
        return ossService.deleteBatch(Arrays.asList(ossIds)) ? R.ok() : R.fail();
    }

    /**
     * 获取预签名URL
     */
    @GetMapping("/presigned/{ossId}")
    public R<String> getPresignedUrl(@PathVariable Long ossId,
                                     @RequestParam(defaultValue = "3600") Long expireTime) {
        String url = ossService.getPresignedUrl(ossId, expireTime);
        return url != null ? R.ok(url) : R.fail("获取URL失败");
    }

    // ========== OSS配置管理 ==========

    /**
     * 获取OSS配置列表
     */
    @PreAuthorize("@ss.hasPermi('system:oss:config:list')")
    @GetMapping("/config/list")
    public R<List<SysOssConfig>> configList() {
        List<SysOssConfig> list = ossConfigMapper.selectList(
            new LambdaQueryWrapper<SysOssConfig>().orderByAsc(SysOssConfig::getOssId)
        );
        return R.ok(list);
    }

    /**
     * 获取OSS配置详情
     */
    @PreAuthorize("@ss.hasPermi('system:oss:config:query')")
    @GetMapping("/config/{ossId}")
    public R<SysOssConfig> getConfig(@PathVariable Long ossId) {
        return R.ok(ossConfigMapper.selectById(ossId));
    }

    /**
     * 新增OSS配置
     */
    @PreAuthorize("@ss.hasPermi('system:oss:config:add')")
    @PostMapping("/config")
    public R<Void> addConfig(@RequestBody SysOssConfig config) {
        config.setConfigMode("DB");
        return ossConfigMapper.insert(config) > 0 ? R.ok() : R.fail();
    }

    /**
     * 修改OSS配置
     */
    @PreAuthorize("@ss.hasPermi('system:oss:config:edit')")
    @PutMapping("/config")
    public R<Void> editConfig(@RequestBody SysOssConfig config) {
        boolean success = ossConfigMapper.updateById(config) > 0;
        if (success) {
            ossService.refreshConfigCache();
        }
        return success ? R.ok() : R.fail();
    }

    /**
     * 删除OSS配置
     */
    @PreAuthorize("@ss.hasPermi('system:oss:config:remove')")
    @DeleteMapping("/config/{ossIds}")
    public R<Void> deleteConfig(@PathVariable Long[] ossIds) {
        return ossConfigMapper.deleteBatchIds(Arrays.asList(ossIds)) > 0 ? R.ok() : R.fail();
    }

    /**
     * 获取当前使用的OSS配置
     */
    @GetMapping("/config/current")
    public R<OssConfig> getCurrentConfig() {
        OssConfig config = ossService.getDefaultOssConfig();
        return config != null ? R.ok(config) : R.fail("未找到OSS配置");
    }
}
