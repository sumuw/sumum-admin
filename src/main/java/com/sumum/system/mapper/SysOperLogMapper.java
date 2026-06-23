package com.sumum.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.system.domain.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 数据层
 *
 * @author sumum
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}
