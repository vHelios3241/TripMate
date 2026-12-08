package com.tripmate.travelplan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tripmate.common.exception.BusinessException;
import com.tripmate.common.exception.ErrorCode;
import com.tripmate.entity.TravelPlan;
import com.tripmate.mapper.TravelPlanMapper;
import com.tripmate.travelplan.dto.CreateTravelPlanRequest;
import com.tripmate.travelplan.dto.TravelPlanResponse;
import com.tripmate.travelplan.service.TravelPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 旅行计划业务实现
 *
 * <p> 业务逻辑：</p>
 * <ul>
 *   <li><b>listByUserId</b>：必须按 user_id 过滤，按 created_at 倒序。
 *       注意 {@code travelPlanMapper.selectList(null)} 会把全表查出来，
 *       那等于把所有人的计划都返回给当前用户，是最典型的越权漏洞。</li>
 *   <li><b>create</b>：先校验日期区间（结束日期早于开始日期抛
 *       {@code BusinessException(ErrorCode.BAD_REQUEST)}），
 *       再把 userId 写进实体——这个值只能来自方法入参，绝不能从 request 里取；
 *       写入前把 created_at / updated_at 设为当前时间，保证响应里时间不为空。</li>
 *   <li><b>getOwned</b>：按 id 查；查不到、或查到了但 user_id 与入参不一致，
 *       都抛 {@code BusinessException(ErrorCode.NOT_FOUND)}。
 *       两种情况返回同一个结果，这样攻击者无法通过状态码差异判断某个 ID 是否存在。</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class TravelPlanServiceImpl implements TravelPlanService {

    private final TravelPlanMapper travelPlanMapper;

    /**
     * 根据用户 ID 列出所有旅行计划
     *
     * @param userId 用户 ID
     * @return 旅行计划列表
     */
    @Override
    public List<TravelPlanResponse> listByUserId(Long userId) {
        QueryWrapper<TravelPlan> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("created_at").orderByDesc("id");
        List<TravelPlan> travelPlanList = travelPlanMapper.selectList(queryWrapper);
        return travelPlanList.stream().map(this::toResponse).toList();
    }

    /**
     * 创建旅行计划
     *
     * @param userId 用户 ID
     * @param request 创建旅行计划请求
     * @return 旅行计划
     */
    @Override
    public TravelPlanResponse create(Long userId, CreateTravelPlanRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())){
            throw new BusinessException(ErrorCode.BAD_REQUEST);
        }
        TravelPlan travelPlan = TravelPlan.builder()
                .userId(userId)
                .title(request.getTitle())
                .city(request.getCity())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalBudget(request.getTotalBudget())
                .build();
        LocalDateTime now = LocalDateTime.now();
        travelPlan.setCreatedAt(now);
        travelPlan.setUpdatedAt(now);
        travelPlanMapper.insert(travelPlan);
        return toResponse(travelPlan);
    }
    /**
     * 获取用户拥有的旅行计划
     *
     * @param userId 用户 ID
     * @param planId 旅行计划 ID
     * @return 旅行计划
     */
    @Override
    public TravelPlanResponse getOwned(Long userId, Long planId) {
        QueryWrapper<TravelPlan> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .eq("id", planId);
        TravelPlan travelPlan = travelPlanMapper.selectOne(queryWrapper);
        if (travelPlan == null){
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return toResponse(travelPlan);
    }

    private TravelPlanResponse toResponse(TravelPlan entity) {
        return new TravelPlanResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getCity(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getTotalBudget(),
                entity.getCreatedAt()
        );
    }
}