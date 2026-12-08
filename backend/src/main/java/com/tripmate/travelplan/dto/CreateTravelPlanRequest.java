package com.tripmate.travelplan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新建旅行计划请求参数
 *
 * <p>刻意不包含 userId：计划归属由服务端从登录态推导，客户端传入的 userId 一律忽略。
 * 这是防止横向越权（IDOR）的前提。</p>
 */
@Data
public class CreateTravelPlanRequest {

    @NotBlank(message = "计划标题不能为空")
    @Size(max = 50, message = "计划标题长度不能超过50位")
    private String title;

    @NotBlank(message = "旅行城市不能为空")
    @Size(max = 50, message = "旅行城市长度不能超过50位")
    private String city;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @NotNull(message = "总预算不能为空")
    @DecimalMin(value = "0.00", message = "总预算不能为负数")
    private BigDecimal totalBudget;
}
