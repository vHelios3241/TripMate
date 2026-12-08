package com.tripmate.travelplan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 旅行计划响应对象
 *
 * <p>对外只暴露展示所需字段，不返回 userId，避免把内部归属关系泄露给前端。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelPlanResponse {

    private Long id;
    private String title;
    private String city;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalBudget;
    private LocalDateTime createdAt;
}
