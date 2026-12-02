package com.tripmate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalTime;

@Data
@TableName("itinerary_attraction")
public class ItineraryAttraction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long dayId;
    private Long attractionId;
    private Integer sortOrder;
    private LocalTime arrivalTime;
    private Integer visitDuration;
    private String notes;
}