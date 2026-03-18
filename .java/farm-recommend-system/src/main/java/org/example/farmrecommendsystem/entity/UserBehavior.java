package org.example.farmrecommendsystem.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class UserBehavior {
    private Integer id;
    private Long userId;
    private Integer cropId;
    private String behaviorType;  // VIEW, FAVORITE, PLANT, RATE
    private String farmLandCode;
    private Float weight;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
