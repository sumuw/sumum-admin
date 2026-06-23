package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sumum.system.domain.SysRole;
import com.sumum.system.domain.SysRoleMenu;
import com.sumum.system.mapper.SysRoleMapper;
import com.sumum.system.mapper.SysRoleMenuMapper;
import com.sumum.system.service.ISysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色 业务层实现
 *
 * @author sumum
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<SysRole> selectRoleAll() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getDelFlag, "0")
                .orderByAsc(SysRole::getRoleSort));
    }

    @Override
    public SysRole selectRoleById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    @Override
    @Transactional
    public int insertRole(SysRole role) {
        role.setCreateTime(LocalDateTime.now());
        int rows = roleMapper.insert(role);
        // 新增角色菜单关联
        insertRoleMenu(role);
        return rows;
    }

    @Override
    @Transactional
    public int updateRole(SysRole role) {
        role.setUpdateTime(LocalDateTime.now());
        // 删除角色与菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, role.getRoleId()));
        // 新增角色与菜单关联
        insertRoleMenu(role);
        return roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public int deleteRoleByIds(Long[] roleIds) {
        int count = 0;
        for (Long roleId : roleIds) {
            // 删除角色与菜单关联
            roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
            count += roleMapper.deleteById(roleId);
        }
        return count;
    }

    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    private void insertRoleMenu(SysRole role) {
        Long[] menus = role.getMenuIds();
        if (menus != null) {
            for (Long menuId : menus) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(role.getRoleId());
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }
}
