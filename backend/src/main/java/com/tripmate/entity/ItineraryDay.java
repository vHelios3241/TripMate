package com.tripmate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("itinerary_day")
public class ItineraryDay {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long versionId;
    private Integer dayNumber;
    private LocalDate travelDate;
}