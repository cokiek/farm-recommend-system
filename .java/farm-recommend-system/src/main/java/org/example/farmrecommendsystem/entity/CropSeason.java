package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class CropSeason {
    private Integer id;
    private Integer cropId;
    private String season;  // SPRING, SUMMER, AUTUMN, WINTER
    private Integer plantingStartMonth;
    private Integer plantingEndMonth;
    private Integer harvestMonth;
    private Float minTemperature;
    private Float maxTemperature;
    private Integer frostTolerance;  // 0 or 1
    private String waterRequirement;  // LOW, MEDIUM, HIGH
    private Integer growthDays;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
