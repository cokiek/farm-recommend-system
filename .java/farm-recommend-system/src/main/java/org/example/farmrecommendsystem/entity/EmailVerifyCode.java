package org.example.farmrecommendsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("email_verify_code")
public class EmailVerifyCode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String email;
    private String code;
    private LocalDateTime expireTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
