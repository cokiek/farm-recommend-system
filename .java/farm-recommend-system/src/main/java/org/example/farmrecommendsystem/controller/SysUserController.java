package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.entity.SysUser;
import org.example.farmrecommendsystem.service.EmailVerifyCodeService;
import org.example.farmrecommendsystem.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private EmailVerifyCodeService emailVerifyCodeService;

    /**
     * 注册接口（支持邮箱验证码）
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return Result.error(400, "邮箱不能为空");
        }
        if (user.getVerifyCode() == null || user.getVerifyCode().trim().isEmpty()) {
            return Result.error(400, "验证码不能为空");
        }

        // 验证邮箱验证码
        if (!emailVerifyCodeService.verifyCode(user.getEmail(), user.getVerifyCode())) {
            return Result.error(400, "验证码错误或已过期");
        }

        // 设置邮箱到用户对象
        user.setEmail(user.getEmail());

        boolean success = sysUserService.register(user);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error(400, "用户名已存在");
        }
    }

    /**
     * 登录接口（返回JWT Token）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody SysUser loginForm) {
        String username = loginForm.getUsername();
        String password = loginForm.getPassword();

        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        Map<String, Object> loginResult = sysUserService.loginWithToken(username, password);
        if (loginResult != null) {
            return Result.success("登录成功", loginResult);
        } else {
            return Result.error(401, "用户名或密码错误");
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<SysUser> getUserInfo() {
        Long userId = UserContext.getCurrentUserId();
        SysUser user = sysUserService.getUserById(userId);
        if (user != null) {
            return Result.success("查询成功", user);
        }
        return Result.error(404, "用户不存在");
    }

    /**
     * 管理员：获取用户列表（分页）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> listUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        if (!UserContext.isAdmin()) {
            return Result.error(403, "无权限访问");
        }
        return Result.success("查询成功", sysUserService.listUsers(pageNum, pageSize));
    }

    /**
     * 管理员：更新用户信息
     */
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody SysUser user) {
        if (!UserContext.isAdmin()) {
            return Result.error(403, "无权限操作");
        }
        boolean success = sysUserService.updateUser(user);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 管理员：启用/禁用用户
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestParam Long userId, @RequestParam Integer status) {
        if (!UserContext.isAdmin()) {
            return Result.error(403, "无权限操作");
        }
        boolean success = sysUserService.updateStatus(userId, status);
        return success ? Result.success("操作成功") : Result.error("操作失败");
    }

    /**
     * 管理员：设置用户VIP
     */
    @PutMapping("/vip")
    public Result<String> updateVipStatus(@RequestParam Long userId, @RequestParam Integer vipStatus) {
        if (!UserContext.isAdmin()) {
            return Result.error(403, "无权限操作");
        }
        boolean success = sysUserService.updateVipStatus(userId, vipStatus);
        return success ? Result.success("VIP设置成功") : Result.error("VIP设置失败");
    }
}
