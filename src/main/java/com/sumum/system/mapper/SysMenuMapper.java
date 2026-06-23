package com.sumum.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单表 数据层
 *
 * @author sumum
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询菜单
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 查询系统所有权限
     *
     * @return 权限列表
     */
    List<String> selectAllPerms();

    /**
     * 查询系统所有菜单
     *
     * @return 菜单列表
     */
    List<SysMenu> selectMenusAll();
}
