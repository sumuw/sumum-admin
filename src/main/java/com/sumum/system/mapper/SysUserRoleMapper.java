package com.sumum.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户和角色关联表 数据层
 *
 * @author sumum
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
