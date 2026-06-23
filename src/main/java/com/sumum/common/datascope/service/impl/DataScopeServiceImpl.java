package com.sumum.common.datascope.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sumum.common.datascope.service.DataScopeService;
import com.sumum.system.domain.SysDept;
import com.sumum.system.domain.SysRoleDept;
import com.sumum.system.mapper.SysDeptMapper;
import com.sumum.system.mapper.SysRoleDeptMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据权限服务实现
 *
 * @author sumum
 */
public class DataScopeServiceImpl implements DataScopeService {

    @Autowired
    private SysRoleDeptMapper roleDeptMapper;

    @Autowired
    private SysDeptMapper deptMapper;

    @Override
    public List<Long> getRoleDeptIds(Long roleId) {
        List<SysRoleDept> list = roleDeptMapper.selectList(
            new LambdaQueryWrapper<SysRoleDept>()
                .eq(SysRoleDept::getRoleId, roleId)
        );
        return list.stream()
            .map(SysRoleDept::getDeptId)
            .collect(Collectors.toList());
    }

    @Override
    public List<Long> getDeptAndChildIds(Long deptId) {
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);

        // 查询所有部门
        List<SysDept> allDepts = deptMapper.selectList(
            new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDelFlag, "0")
        );

        // 递归获取子部门
        findChildDepts(allDepts, deptId, deptIds);

        return deptIds;
    }

    /**
     * 递归查找子部门
     */
    private void findChildDepts(List<SysDept> allDepts, Long parentId, List<Long> deptIds) {
        for (SysDept dept : allDepts) {
            if (dept.getParentId() != null && dept.getParentId().equals(parentId)) {
                deptIds.add(dept.getDeptId());
                findChildDepts(allDepts, dept.getDeptId(), deptIds);
            }
        }
    }
}
