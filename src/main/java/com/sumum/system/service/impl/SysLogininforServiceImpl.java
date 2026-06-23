package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sumum.system.domain.SysLogininfor;
import com.sumum.system.mapper.SysLogininforMapper;
import com.sumum.system.service.ISysLogininforService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 系统访问日志 服务实现
 *
 * @author sumum
 */
@Service
public class SysLogininforServiceImpl extends ServiceImpl<SysLogininforMapper, SysLogininfor> implements ISysLogininforService {

    @Override
    public void insertLogininfor(SysLogininfor logininfor) {
        save(logininfor);
    }

    @Override
    public List<SysLogininfor> selectLogininforList(SysLogininfor logininfor) {
        LambdaQueryWrapper<SysLogininfor> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(logininfor.getUserName()), SysLogininfor::getUserName, logininfor.getUserName());
        wrapper.like(StrUtil.isNotBlank(logininfor.getIpaddr()), SysLogininfor::getIpaddr, logininfor.getIpaddr());
        wrapper.eq(StrUtil.isNotBlank(logininfor.getStatus()), SysLogininfor::getStatus, logininfor.getStatus());
        wrapper.orderByDesc(SysLogininfor::getLoginTime);
        return list(wrapper);
    }

    @Override
    public int deleteLogininforByIds(Long[] infoIds) {
        return removeByIds(Arrays.asList(infoIds)) ? 1 : 0;
    }

    @Override
    public void cleanLogininfor() {
        remove(new LambdaQueryWrapper<>());
    }
}
