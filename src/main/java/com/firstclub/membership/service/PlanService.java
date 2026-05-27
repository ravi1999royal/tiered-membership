package com.firstclub.membership.service;

import com.firstclub.membership.dto.PlanResponse;
import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanService {

    private final MembershipPlanRepository planRepository;

    public List<PlanResponse> getAllActivePlans() {
        return planRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    private PlanResponse toResponse(MembershipPlan plan) {
        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .durationType(plan.getDurationType())
                .durationMonths(plan.getDurationMonths())
                .price(plan.getPrice())
                .build();
    }
}
