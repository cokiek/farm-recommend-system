package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class UserFavorite {
    private Integer id;
    private Long userId; // 用户ID
    private String farmLandCode; // 耕地编号
    private Integer cropId; // 作物ID
    private String note; // 备注

    // 关联显示字段（非数据库字段，查询时JOIN填充）
    private String cropName;
    private String landCode;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
