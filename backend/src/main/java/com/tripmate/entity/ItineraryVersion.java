package com.tripmate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("itinerary_version")
public class ItineraryVersion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long travelPlanId;
    private Long sourceSessionId;
    private Integer versionNumber;
    private LocalDateTime createdAt;
}