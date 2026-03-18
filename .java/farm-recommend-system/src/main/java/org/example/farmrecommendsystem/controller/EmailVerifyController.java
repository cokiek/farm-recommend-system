package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.service.EmailVerifyCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class EmailVerifyController {

    @Autowired
    private EmailVerifyCodeService emailVerifyCodeService;

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/sendVerifyCode")
    public Result<String> sendVerifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.error(400, "邮箱地址不能为空");
        }

        // 验证邮箱格式
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            return Result.error(400, "邮箱格式不正确");
        }

        boolean success = emailVerifyCodeService.sendVerifyCode(email);
        if (success) {
            return Result.success("验证码已发送");
        } else {
            return Result.error(500, "发送失败，请稍后重试");
        }
    }

    /**
     * 验证邮箱验证码（注册时调用）
     */
    @PostMapping("/verifyCode")
    public Result<Map<String, Object>> verifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");

        if (email == null || email.trim().isEmpty()) {
            return Result.error(400, "邮箱地址不能为空");
        }
        if (code == null || code.trim().isEmpty()) {
            return Result.error(400, "验证码不能为空");
        }

        boolean valid = emailVerifyCodeService.verifyCode(email, code);
        Map<String, Object> result = new HashMap<>();
        result.put("valid", valid);

        if (valid) {
            return Result.success("验证成功", result);
        } else {
            return Result.error(400, "验证码错误或已过期");
        }
    }
}
