package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.Date;

@Data
public class PlantingRecord {
    private Integer id;
    private Long userId; // 用户ID

    private String farmLandCode; // 耕地编号

    @NotNull(message = "作物ID不能为空")
    private Integer cropId; // 作物ID

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date plantingDate; // 播种日期

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date harvestDate; // 收获日期

    private Float actualYield; // 实际产量(kg/亩)
    private String status; // 状态:PLANNED/GROWING/HARVESTED
    private String note; // 备注

    // 关联显示字段
    private String cropName;
    private String nickname;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
