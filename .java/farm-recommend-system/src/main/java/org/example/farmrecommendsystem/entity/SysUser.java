package org.example.farmrecommendsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 角色:ADMIN/FARMER/FACTORY */
    private String role;
    /** VIP状态:0普通用户,1VIP会员 */
    private Integer vipStatus;
    /** VIP过期时间 */
    private LocalDateTime vipExpireTime;
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    /** 状态 */
    private Integer status;
    /** 邮箱验证码（注册时使用，不存入数据库） */
    @TableField(exist = false)
    private String verifyCode;
}