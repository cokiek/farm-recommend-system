package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import java.util.Date;

@Data // Lombok注解，自动生成get/set
public class FarmLand {
    private Integer id; // 主键

    @NotBlank(message = "耕地编号不能为空") // 参数校验：非空
    private String landCode; // 耕地编号

    @NotNull(message = "土壤肥力不能为空")
    @Min(value = 0, message = "土壤肥力不能小于0")
    @Max(value = 50, message = "土壤肥力不能大于50")
    private Float soilFertility; // 土壤肥力（有机质g/kg）

    @NotNull(message = "土壤pH值不能为空")
    @Min(value = 4, message = "土壤pH值不能小于4")
    @Max(value = 9, message = "土壤pH值不能大于9")
    private Float soilPh; // 土壤pH

    @NotNull(message = "降水量不能为空")
    @Min(value = 0, message = "降水量不能小于0")
    @Max(value = 2000, message = "降水量不能大于2000")
    private Float rainfall; // 年均降水量(mm)

    @NotNull(message = "日照时长不能为空")
    @Min(value = 0, message = "日照时长不能小于0")
    @Max(value = 4000, message = "日照时长不能大于4000")
    private Float sunshine; // 年均日照(h)

    @Min(value = 0, message = "氮含量不能小于0")
    @Max(value = 500, message = "氮含量不能大于500")
    private Float nitrogen; // 氮含量(mg/kg)

    @Min(value = 0, message = "磷含量不能小于0")
    @Max(value = 200, message = "磷含量不能大于200")
    private Float phosphorus; // 磷含量(mg/kg)

    @Min(value = 0, message = "钾含量不能小于0")
    @Max(value = 500, message = "钾含量不能大于500")
    private Float potassium; // 钾含量(mg/kg)

    private String soilTexture; // 土壤质地（砂土/壤土/粘土/砂壤土）

    private Float avgTemperature; // 年均温(℃)

    @Min(value = 0, message = "无霜期不能小于0")
    @Max(value = 365, message = "无霜期不能大于365")
    private Integer frostFreePeriod; // 无霜期(天)

    private Integer clusterLabel; // 聚类标签

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8") // 时间格式化
    private Date createTime; // 创建时间
}
