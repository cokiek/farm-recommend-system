package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.entity.EmailVerifyCode;
import org.example.farmrecommendsystem.mapper.EmailVerifyCodeMapper;
import org.example.farmrecommendsystem.service.EmailVerifyCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class EmailVerifyCodeServiceImpl implements EmailVerifyCodeService {

    @Autowired
    private EmailVerifyCodeMapper emailVerifyCodeMapper;

    @Autowired
    private JavaMailSender mailSender;

    private static final int CODE_EXPIRE_MINUTES = 5;

    @Override
    public boolean sendVerifyCode(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            return false;
        }

        // 生成6位数字验证码
        String code = generateRandomCode();

        // 删除该邮箱之前的验证码
        emailVerifyCodeMapper.deleteByEmail(email);

        // 保存新验证码到数据库
        EmailVerifyCode verifyCode = new EmailVerifyCode();
        verifyCode.setEmail(email);
        verifyCode.setCode(code);
        verifyCode.setExpireTime(LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
        verifyCode.setCreateTime(LocalDateTime.now());
        emailVerifyCodeMapper.insert(verifyCode);

        // 发送邮件
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("2820829914@qq.com");
            message.setTo(email);
            message.setSubject("智慧农业推荐系统 - 邮箱验证码");
            message.setText("您的验证码为：" + code + "，有效期" + CODE_EXPIRE_MINUTES + "分钟。请勿泄露给他人。");
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean verifyCode(String email, String code) {
        if (email == null || code == null) {
            return false;
        }

        // 查询有效的验证码
        EmailVerifyCode validCode = emailVerifyCodeMapper.selectLatestValidCode(email);

        if (validCode == null) {
            return false;
        }

        // 验证码匹配
        if (validCode.getCode().equals(code)) {
            // 验证成功后删除该验证码，防止重复使用
            emailVerifyCodeMapper.deleteByEmail(email);
            return true;
        }

        return false;
    }

    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
