package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.Date;

@Data
public class RecommendFeedback {
    private Integer id;
    private Long userId; // 用户ID
    private String farmLandCode; // 耕地编号

    @NotNull(message = "作物ID不能为空")
    private Integer cropId; // 作物ID

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer rating; // 评分(1-5)

    private String comment; // 评价内容
    private Float actualYield; // 实际产量(kg/亩)

    // 关联显示字段
    private String cropName;
    private String nickname;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
