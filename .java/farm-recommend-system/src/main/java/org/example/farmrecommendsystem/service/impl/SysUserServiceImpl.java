package org.example.farmrecommendsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.farmrecommendsystem.entity.SysUser;
import org.example.farmrecommendsystem.mapper.SysUserMapper;
import org.example.farmrecommendsystem.service.SysUserService;
import org.example.farmrecommendsystem.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    // 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 注册用户（密码加密+用户名唯一性校验）
     */
    @Override
    public boolean register(SysUser user) {
        // 1. 校验用户名是否已存在
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, user.getUsername());
        SysUser existUser = this.getOne(queryWrapper);
        if (existUser != null) {
            return false; // 用户名已存在
        }

        // 1.1 校验邮箱是否已存在（如果提供了邮箱）
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            LambdaQueryWrapper<SysUser> emailQueryWrapper = new LambdaQueryWrapper<>();
            emailQueryWrapper.eq(SysUser::getEmail, user.getEmail());
            SysUser existEmailUser = this.getOne(emailQueryWrapper);
            if (existEmailUser != null) {
                return false; // 邮箱已被注册
            }
        }

        // 2. 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 3. 默认角色为FARMER
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("FARMER");
        }
        // 4. 默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        // 5. 保存用户
        return this.save(user);
    }

    /**
     * 登录验证并返回Token
     */
    @Override
    public Map<String, Object> loginWithToken(String username, String password) {
        SysUser user = login(username, password);
        if (user == null) {
            return null;
        }
        // 判断VIP状态（管理员默认有VIP权限）
        Boolean vipStatus = "ADMIN".equals(user.getRole()) ||
                (user.getVipStatus() != null && user.getVipStatus() == 1);
        // 生成JWT Token（包含VIP状态）
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), vipStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        result.put("vipStatus", vipStatus);
        result.put("role", user.getRole());
        return result;
    }

    /**
     * 登录验证（用户名+密码匹配）
     */
    @Override
    public SysUser login(String username, String password) {
        // 1. 根据用户名查询用户
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        SysUser user = this.getOne(queryWrapper);
        // 2. 校验密码（数据库中是加密后的密码）
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            // 密码匹配，清空密码后返回（避免密码泄露）
            user.setPassword(null);
            return user;
        }
        return null; // 用户名或密码错误
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = this.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public Map<String, Object> listUsers(int pageNum, int pageSize) {
        IPage<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> result = this.page(page, wrapper);
        // 清空密码
        result.getRecords().forEach(u -> u.setPassword(null));
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("pageNum", pageNum);
        map.put("pageSize", pageSize);
        return map;
    }

    @Override
    public boolean updateUser(SysUser user) {
        // 不允许通过此方法修改密码
        user.setPassword(null);
        return this.updateById(user);
    }

    @Override
    public boolean updateStatus(Long userId, Integer status) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setStatus(status);
        return this.updateById(user);
    }

    @Override
    public boolean updateVipStatus(Long userId, Integer vipStatus) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setVipStatus(vipStatus);
        return this.updateById(user);
    }
}
