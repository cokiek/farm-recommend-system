package org.example.farmrecommendsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.farmrecommendsystem.entity.EmailVerifyCode;

@Mapper
public interface EmailVerifyCodeMapper extends BaseMapper<EmailVerifyCode> {
    /**
     * 查询邮箱最新的有效验证码
     */
    EmailVerifyCode selectLatestValidCode(@Param("email") String email);

    /**
     * 删除邮箱的所有验证码
     */
    int deleteByEmail(@Param("email") String email);
}
