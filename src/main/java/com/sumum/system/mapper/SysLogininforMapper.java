package com.sumum.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.system.domain.SysLogininfor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统访问日志 数据层
 *
 * @author sumum
 */
@Mapper
public interface SysLogininforMapper extends BaseMapper<SysLogininfor> {
}
