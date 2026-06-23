package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.sumum.system.domain.SysMenu;
import com.sumum.system.mapper.SysMenuMapper;
import com.sumum.system.service.ISysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单 业务层实现
 *
 * @author sumum
 */
@Service
public class SysMenuServiceImpl implements ISysMenuService {

    @Autowired
    private SysMenuMapper menuMapper;

    @Override
    public List<String> selectPermsByUserId(Long userId) {
        return menuMapper.selectPermsByUserId(userId);
    }

    @Override
    public List<SysMenu> selectMenusByUserId(Long userId) {
        return menuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<String> selectAllPerms() {
        return menuMapper.selectAllPerms();
    }

    @Override
    public List<SysMenu> selectMenusAll() {
        return menuMapper.selectMenusAll();
    }

    @Override
    public List<SysMenu> selectMenuTree() {
        List<SysMenu> menus = menuMapper.selectMenusAll();
        return buildTree(menus);
    }

    @Override
    public SysMenu selectMenuById(Long menuId) {
        return menuMapper.selectById(menuId);
    }

    @Override
    public int insertMenu(SysMenu menu) {
        menu.setCreateTime(LocalDateTime.now());
        return menuMapper.insert(menu);
    }

    @Override
    public int updateMenu(SysMenu menu) {
        menu.setUpdateTime(LocalDateTime.now());
        return menuMapper.updateById(menu);
    }

    @Override
    public int deleteMenuById(Long menuId) {
        return menuMapper.deleteById(menuId);
    }

    /**
     * 构建菜单树
     *
     * @param menus 菜单列表
     * @return 菜单树
     */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        List<SysMenu> trees = new ArrayList<>();
        List<Long> ids = menus.stream().map(SysMenu::getMenuId).collect(Collectors.toList());
        for (SysMenu menu : menus) {
            // 如果是顶级节点
            if (!ids.contains(menu.getParentId())) {
                trees.add(menu);
            }
        }
        for (SysMenu tree : trees) {
            tree.setChildren(getChildren(tree, menus));
        }
        if (trees.isEmpty()) {
            trees = menus;
        }
        return trees;
    }

    /**
     * 获取子节点
     *
     * @param parent 父节点
     * @param menus 所有菜单
     * @return 子节点
     */
    private List<SysMenu> getChildren(SysMenu parent, List<SysMenu> menus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId().equals(parent.getMenuId())) {
                children.add(menu);
            }
        }
        for (SysMenu child : children) {
            child.setChildren(getChildren(child, menus));
        }
        return children;
    }
}
