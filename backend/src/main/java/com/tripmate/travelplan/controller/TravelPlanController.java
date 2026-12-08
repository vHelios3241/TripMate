package com.tripmate.travelplan.controller;

import com.tripmate.common.result.Result;
import com.tripmate.common.security.CurrentUser;
import com.tripmate.travelplan.dto.CreateTravelPlanRequest;
import com.tripmate.travelplan.dto.TravelPlanResponse;
import com.tripmate.travelplan.service.TravelPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 旅行计划接口
 *
 * <p>用户身份只从 CurrentUser（登录态）获取，任何接口都不接受客户端传入的 userId。</p>
 */
@RestController
@RequestMapping("/api/travel-plans")
@RequiredArgsConstructor
public class TravelPlanController {

    private final TravelPlanService travelPlanService;
    private final CurrentUser currentUser;

    @GetMapping
    public Result<List<TravelPlanResponse>> list() {
        return Result.success(travelPlanService.listByUserId(currentUser.id()));
    }

    @PostMapping
    public Result<TravelPlanResponse> create(@Valid @RequestBody CreateTravelPlanRequest request) {
        return Result.success(travelPlanService.create(currentUser.id(), request));
    }

    @GetMapping("/{id}")
    public Result<TravelPlanResponse> detail(@PathVariable Long id) {
        return Result.success(travelPlanService.getOwned(currentUser.id(), id));
    }
}