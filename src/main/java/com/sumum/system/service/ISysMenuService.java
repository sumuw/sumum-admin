package com.sumum.system.service;

import com.sumum.system.domain.SysMenu;

import java.util.List;

/**
 * 菜单 业务层
 *
 * @author sumum
 */
public interface ISysMenuService {

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> selectPermsByUserId(Long userId);

    /**
     * 根据用户ID查询菜单
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(Long userId);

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

    /**
     * 查询菜单树
     *
     * @return 菜单树
     */
    List<SysMenu> selectMenuTree();

    /**
     * 根据菜单ID查询菜单
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    SysMenu selectMenuById(Long menuId);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 结果
     */
    int insertMenu(SysMenu menu);

    /**
     * 修改菜单
     *
     * @param menu 菜单信息
     * @return 结果
     */
    int updateMenu(SysMenu menu);

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int deleteMenuById(Long menuId);
}
