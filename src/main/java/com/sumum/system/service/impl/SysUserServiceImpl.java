package com.sumum.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sumum.system.domain.SysUser;
import com.sumum.system.domain.SysUserRole;
import com.sumum.system.mapper.SysUserMapper;
import com.sumum.system.mapper.SysUserRoleMapper;
import com.sumum.system.service.ISysUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户 业务层实现
 *
 * @author sumum
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public SysUser selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    @Override
    public SysUser selectUserByPhone(String phone) {
        return userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhonenumber, phone)
                .eq(SysUser::getDelFlag, "0")
        );
    }

    @Override
    public SysUser selectUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public List<SysUser> selectUserList(SysUser user) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(user.getUserName()), SysUser::getUserName, user.getUserName());
        wrapper.like(StrUtil.isNotBlank(user.getNickName()), SysUser::getNickName, user.getNickName());
        wrapper.like(StrUtil.isNotBlank(user.getPhonenumber()), SysUser::getPhonenumber, user.getPhonenumber());
        wrapper.eq(StrUtil.isNotBlank(user.getStatus()), SysUser::getStatus, user.getStatus());
        wrapper.orderByAsc(SysUser::getUserId);
        return userMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public int insertUser(SysUser user) {
        // 加密密码
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        int rows = userMapper.insert(user);
        // 新增用户角色关联
        insertUserRole(user);
        return rows;
    }

    @Override
    @Transactional
    public int updateUser(SysUser user) {
        user.setUpdateTime(LocalDateTime.now());
        // 删除用户与角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getUserId()));
        // 新增用户与角色关联
        insertUserRole(user);
        return userMapper.updateById(user);
    }

    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds) {
        int count = 0;
        for (Long userId : userIds) {
            // 删除用户与角色关联
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
            count += userMapper.deleteById(userId);
        }
        return count;
    }

    @Override
    public int resetUserPwd(Long userId, String password) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(password));
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user);
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    private void insertUserRole(SysUser user) {
        Long[] roles = user.getRoleIds();
        if (roles != null) {
            for (Long roleId : roles) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(user.getUserId());
                ur.setRoleId(roleId);
                userRoleMapper.insert(ur);
            }
        }
    }
}
