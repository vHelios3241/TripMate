package com.tripmate.travelplan.service;

import com.tripmate.common.result.PageResult;
import com.tripmate.travelplan.dto.CreateTravelPlanRequest;
import com.tripmate.travelplan.dto.TravelPlanResponse;

/**
 * 旅行计划业务接口
 *
 * <p>所有方法都要求显式传入 userId，Service 层不感知 Web 安全上下文，
 * 这样同一套逻辑可以被定时任务、异步流程复用，单测也无需构造 SecurityContext。</p>
 */
public interface TravelPlanService {

    /**
     * 分页查询指定用户的旅行计划，按创建时间倒序
     *
     * @param userId 当前登录用户 ID
     * @param page   页码，从 1 开始
     * @param size   每页条数
     * @return 当前页数据及总条数，无数据时 list 为空、total 为 0
     */
    PageResult<TravelPlanResponse> listByUserId(Long userId, int page, int size);

    /**
     * 新建旅行计划，归属强制为 userId
     *
     * @param userId 当前登录用户 ID，作为计划归属，不接受客户端指定
     * @param request 计划内容
     * @return 新建后的计划
     */
    TravelPlanResponse create(Long userId, CreateTravelPlanRequest request);

    /**
     * 查询归属于指定用户的计划详情
     *
     * <p>计划不存在、或存在但不属于该用户时，均视为资源不存在，
     * 统一抛 404，避免泄露"该 ID 是否存在"。</p>
     *
     * @param userId 当前登录用户 ID
     * @param planId 计划 ID
     * @return 计划详情
     */
    TravelPlanResponse getOwned(Long userId, Long planId);
}
