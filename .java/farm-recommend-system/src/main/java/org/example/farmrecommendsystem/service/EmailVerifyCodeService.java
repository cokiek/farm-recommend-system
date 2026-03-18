package org.example.farmrecommendsystem.service;

public interface EmailVerifyCodeService {
    /**
     * 发送验证码到邮箱
     */
    boolean sendVerifyCode(String email);

    /**
     * 验证验证码
     */
    boolean verifyCode(String email, String code);
}
