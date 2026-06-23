package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sumum.system.domain.SysDept;
import com.sumum.system.mapper.SysDeptMapper;
import com.sumum.system.service.ISysDeptService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门 服务实现
 *
 * @author sumum
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements ISysDeptService {

    @Override
    public List<SysDept> selectDeptList(SysDept dept) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dept.getDeptName()), SysDept::getDeptName, dept.getDeptName());
        wrapper.eq(StrUtil.isNotBlank(dept.getStatus()), SysDept::getStatus, dept.getStatus());
        wrapper.eq(SysDept::getDelFlag, "0");
        wrapper.orderByAsc(SysDept::getParentId);
        wrapper.orderByAsc(SysDept::getOrderNum);
        return list(wrapper);
    }

    @Override
    public List<SysDept> selectDeptTree() {
        List<SysDept> allDepts = selectDeptList(new SysDept());
        return buildTree(allDepts);
    }

    @Override
    public SysDept selectDeptById(Long deptId) {
        return getById(deptId);
    }

    @Override
    public int insertDept(SysDept dept) {
        // 设置祖级列表
        SysDept parent = getById(dept.getParentId());
        if (parent != null) {
            dept.setAncestors(parent.getAncestors() + "," + parent.getDeptId());
        } else {
            dept.setAncestors("0");
        }
        dept.setCreateTime(LocalDateTime.now());
        return save(dept) ? 1 : 0;
    }

    @Override
    public int updateDept(SysDept dept) {
        dept.setUpdateTime(LocalDateTime.now());
        return updateById(dept) ? 1 : 0;
    }

    @Override
    public int deleteDeptById(Long deptId) {
        return removeById(deptId) ? 1 : 0;
    }

    @Override
    public boolean hasChildByDeptId(Long deptId) {
        return count(new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getParentId, deptId)
            .eq(SysDept::getDelFlag, "0")) > 0;
    }

    /**
     * 构建部门树
     */
    private List<SysDept> buildTree(List<SysDept> depts) {
        List<SysDept> trees = new ArrayList<>();
        List<Long> ids = depts.stream().map(SysDept::getDeptId).collect(Collectors.toList());
        
        for (SysDept dept : depts) {
            // 如果是顶级节点
            if (!ids.contains(dept.getParentId())) {
                trees.add(dept);
            }
        }

        for (SysDept tree : trees) {
            tree.setChildren(getChildren(tree, depts));
        }

        if (trees.isEmpty()) {
            trees = depts;
        }

        return trees;
    }

    /**
     * 获取子节点
     */
    private List<SysDept> getChildren(SysDept parent, List<SysDept> depts) {
        List<SysDept> children = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId() != null && dept.getParentId().equals(parent.getDeptId())) {
                children.add(dept);
            }
        }
        for (SysDept child : children) {
            child.setChildren(getChildren(child, depts));
        }
        return children;
    }
}
