package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.Date;

@Data
public class Crop {
    private Integer id; // 主键

    @NotBlank(message = "作物名称不能为空")
    private String cropName; // 作物名称

    @NotNull(message = "适配聚类标签不能为空")
    @Min(value = 0, message = "聚类标签不能小于0")
    private Integer adaptClusterLabel; // 适配聚类标签

    @NotNull(message = "经济效益不能为空")
    @Min(value = 0, message = "经济效益不能小于0")
    private Float economicBenefit; // 经济效益(元/亩)

    private String plantingSuggestion; // 种植建议

    // 新增字段
    private Float minTemperature; // 最低适宜温度
    private Float maxTemperature; // 最高适宜温度
    private String plantingSeason; // 适宜种植季节
    private Integer growthDays; // 生长周期(天)

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime; // 创建时间
}