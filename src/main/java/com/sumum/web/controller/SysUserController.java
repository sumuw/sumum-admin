package com.sumum.web.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sumum.common.core.domain.R;
import com.sumum.common.core.domain.TableDataInfo;
import com.sumum.common.excel.ExcelUtils;
import com.sumum.framework.security.JwtUtils;
import com.sumum.system.domain.SysUser;
import com.sumum.system.domain.excel.UserExcel;
import com.sumum.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author sumum
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private ISysUserService userService;

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public TableDataInfo<SysUser> list(SysUser user,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(user.getUserName()), SysUser::getUserName, user.getUserName());
        wrapper.like(StrUtil.isNotBlank(user.getNickName()), SysUser::getNickName, user.getNickName());
        wrapper.like(StrUtil.isNotBlank(user.getPhonenumber()), SysUser::getPhonenumber, user.getPhonenumber());
        wrapper.eq(StrUtil.isNotBlank(user.getStatus()), SysUser::getStatus, user.getStatus());
        wrapper.orderByAsc(SysUser::getUserId);
        Page<SysUser> result = userService.page(page, wrapper);
        return new TableDataInfo<>(result.getRecords(), result.getTotal());
    }

    /**
     * 根据用户编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = "/{userId}")
    public R<SysUser> getInfo(@PathVariable Long userId) {
        return R.ok(userService.selectUserById(userId));
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysUser user) {
        // 校验用户名是否唯一
        SysUser existingUser = userService.selectUserByUserName(user.getUserName());
        if (existingUser != null) {
            return R.fail("新增用户'" + user.getUserName() + "'失败，用户名已存在");
        }
        return userService.insertUser(user) > 0 ? R.ok() : R.fail();
    }

    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PutMapping
    public R<Void> edit(@RequestBody SysUser user) {
        return userService.updateUser(user) > 0 ? R.ok() : R.fail();
    }

    /**
     * 删除用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @DeleteMapping("/{userIds}")
    public R<Void> remove(@PathVariable Long[] userIds) {
        return userService.deleteUserByIds(userIds) > 0 ? R.ok() : R.fail();
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @PutMapping("/resetPwd")
    public R<Void> resetPwd(@RequestBody SysUser user) {
        return userService.resetUserPwd(user.getUserId(), user.getPassword()) > 0 ? R.ok() : R.fail();
    }

    /**
     * 导出用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUser user) {
        List<SysUser> list = userService.selectUserList(user);
        List<UserExcel> excelList = list.stream().map(u -> {
            UserExcel excel = new UserExcel();
            excel.setUserId(u.getUserId());
            excel.setUserName(u.getUserName());
            excel.setNickName(u.getNickName());
            excel.setPhonenumber(u.getPhonenumber());
            excel.setEmail(u.getEmail());
            excel.setSex(u.getSex());
            excel.setStatus(u.getStatus());
            excel.setCreateTime(u.getCreateTime());
            excel.setRemark(u.getRemark());
            return excel;
        }).collect(Collectors.toList());
        ExcelUtils.export(response, "用户数据", UserExcel.class, excelList);
    }

    /**
     * 导入用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/import")
    public R<Void> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            List<UserExcel> list = ExcelUtils.importExcel(file.getInputStream(), UserExcel.class);
            // TODO: 转换并保存到数据库
            // List<SysUser> users = BeanUtil.copyToList(list, SysUser.class);
            // userService.saveBatch(users);
            return R.ok("导入成功，共" + list.size() + "条");
        } catch (Exception e) {
            return R.fail("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtils.exportTemplate(response, "用户导入模板", UserExcel.class);
    }
}
