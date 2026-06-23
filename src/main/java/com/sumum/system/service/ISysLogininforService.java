package com.sumum.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sumum.system.domain.SysLogininfor;

import java.util.List;

/**
 * 系统访问日志 服务层
 *
 * @author sumum
 */
public interface ISysLogininforService extends IService<SysLogininfor> {

    /**
     * 新增系统访问日志
     *
     * @param logininfor 访问日志对象
     */
    void insertLogininfor(SysLogininfor logininfor);

    /**
     * 查询系统访问日志集合
     *
     * @param logininfor 访问日志对象
     * @return 登录日志集合
     */
    List<SysLogininfor> selectLogininforList(SysLogininfor logininfor);

    /**
     * 批量删除系统访问日志
     *
     * @param infoIds 需要删除的登录日志ID
     * @return 结果
     */
    int deleteLogininforByIds(Long[] infoIds);

    /**
     * 清空系统访问日志
     */
    void cleanLogininfor();
}
