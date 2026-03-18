package org.example.farmrecommendsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.farmrecommendsystem.entity.SysUser;
import java.util.List;
import java.util.Map;

public interface SysUserService extends IService<SysUser> {
    /** 注册用户 */
    boolean register(SysUser user);
    /** 登录验证，返回Token和用户信息 */
    Map<String, Object> loginWithToken(String username, String password);
    /** 登录验证（保留兼容） */
    SysUser login(String username, String password);
    /** 根据ID查询用户 */
    SysUser getUserById(Long id);
    /** 分页查询用户列表（管理员） */
    Map<String, Object> listUsers(int pageNum, int pageSize);
    /** 更新用户信息 */
    boolean updateUser(SysUser user);
    /** 更新用户状态 */
    boolean updateStatus(Long userId, Integer status);
    /** 更新用户VIP状态 */
    boolean updateVipStatus(Long userId, Integer vipStatus);
}
