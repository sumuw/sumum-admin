package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sumum.system.domain.SysOperLog;
import com.sumum.system.mapper.SysOperLogMapper;
import com.sumum.system.service.ISysOperLogService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 操作日志 服务实现
 *
 * @author sumum
 */
@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements ISysOperLogService {

    @Override
    public void insertOperlog(SysOperLog operLog) {
        save(operLog);
    }

    @Override
    public List<SysOperLog> selectOperLogList(SysOperLog operLog) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(operLog.getTitle()), SysOperLog::getTitle, operLog.getTitle());
        wrapper.like(StrUtil.isNotBlank(operLog.getOperName()), SysOperLog::getOperName, operLog.getOperName());
        wrapper.eq(operLog.getBusinessType() != null, SysOperLog::getBusinessType, operLog.getBusinessType());
        wrapper.eq(operLog.getStatus() != null, SysOperLog::getStatus, operLog.getStatus());
        wrapper.orderByDesc(SysOperLog::getOperTime);
        return list(wrapper);
    }

    @Override
    public int deleteOperLogByIds(Long[] operIds) {
        return removeByIds(Arrays.asList(operIds)) ? 1 : 0;
    }

    @Override
    public void cleanOperLog() {
        remove(new LambdaQueryWrapper<>());
    }
}
