package com.firstclub.membership.service;

import com.firstclub.membership.dto.BenefitResponse;
import com.firstclub.membership.dto.MembershipResponse;
import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.MembershipStatus;
import com.firstclub.membership.exception.BusinessException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class MembershipService {

    private final UserMembershipRepository membershipRepository;
    private final AppUserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final TierBenefitRepository benefitRepository;

    private final ConcurrentHashMap<Long, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    @Transactional
    public MembershipResponse subscribe(SubscribeRequest request) {
        ReentrantLock lock = userLocks.computeIfAbsent(request.getUserId(), k -> new ReentrantLock());
        lock.lock();
        try {
            if (membershipRepository.existsByUserIdAndStatus(request.getUserId(), MembershipStatus.ACTIVE)) {
                throw new BusinessException("User already has an active membership. Cancel or let it expire first.");
            }

            AppUser user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
            MembershipPlan plan = planRepository.findById(request.getPlanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plan", request.getPlanId()));
            MembershipTier tier = tierRepository.findById(request.getTierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Tier", request.getTierId()));

            if (!plan.isActive()) {
                throw new BusinessException("Selected plan is no longer active");
            }
            if (!tier.isActive()) {
                throw new BusinessException("Selected tier is no longer active");
            }

            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusMonths(plan.getDurationMonths());

            UserMembership membership = UserMembership.builder()
                    .user(user)
                    .plan(plan)
                    .tier(tier)
                    .status(MembershipStatus.ACTIVE)
                    .startDate(startDate)
                    .endDate(endDate)
                    .build();

            membership = membershipRepository.save(membership);
            return toResponse(membership);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public MembershipResponse upgradeTier(Long membershipId, Long targetTierId) {
        UserMembership membership = getActiveMembership(membershipId);

        ReentrantLock lock = userLocks.computeIfAbsent(membership.getUser().getId(), k -> new ReentrantLock());
        lock.lock();
        try {
            membership = getActiveMembership(membershipId);

            MembershipTier targetTier = tierRepository.findById(targetTierId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tier", targetTierId));

            if (targetTier.getRank() <= membership.getTier().getRank()) {
                throw new BusinessException("Target tier must be higher than current tier for an upgrade. " +
                        "Current: " + membership.getTier().getName() + " (rank " + membership.getTier().getRank() + "), " +
                        "Target: " + targetTier.getName() + " (rank " + targetTier.getRank() + ")");
            }

            membership.setTier(targetTier);
            membership = membershipRepository.save(membership);
            return toResponse(membership);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public MembershipResponse downgradeTier(Long membershipId, Long targetTierId) {
        UserMembership membership = getActiveMembership(membershipId);

        ReentrantLock lock = userLocks.computeIfAbsent(membership.getUser().getId(), k -> new ReentrantLock());
        lock.lock();
        try {
            membership = getActiveMembership(membershipId);

            MembershipTier targetTier = tierRepository.findById(targetTierId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tier", targetTierId));

            if (targetTier.getRank() >= membership.getTier().getRank()) {
                throw new BusinessException("Target tier must be lower than current tier for a downgrade. " +
                        "Current: " + membership.getTier().getName() + " (rank " + membership.getTier().getRank() + "), " +
                        "Target: " + targetTier.getName() + " (rank " + targetTier.getRank() + ")");
            }

            membership.setTier(targetTier);
            membership = membershipRepository.save(membership);
            return toResponse(membership);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public MembershipResponse cancel(Long membershipId) {
        UserMembership membership = getActiveMembership(membershipId);
        membership.setStatus(MembershipStatus.CANCELLED);
        membership.setEndDate(LocalDate.now());
        membership = membershipRepository.save(membership);
        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public MembershipResponse getActiveMembershipByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }

        UserMembership membership = membershipRepository.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active membership found for user: " + userId));

        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> getMembershipHistoryByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return membershipRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private UserMembership getActiveMembership(Long membershipId) {
        UserMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership", membershipId));

        if (membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new BusinessException("Membership is not active. Current status: " + membership.getStatus());
        }

        if (membership.getEndDate().isBefore(LocalDate.now())) {
            membership.setStatus(MembershipStatus.EXPIRED);
            membershipRepository.save(membership);
            throw new BusinessException("Membership has expired");
        }

        return membership;
    }

    private MembershipResponse toResponse(UserMembership membership) {
        List<BenefitResponse> benefits = benefitRepository.findByTierIdAndActiveTrue(membership.getTier().getId())
                .stream()
                .map(b -> BenefitResponse.builder()
                        .id(b.getId())
                        .benefitType(b.getBenefitType())
                        .value(b.getValue())
                        .build())
                .toList();

        long daysRemaining = membership.getStatus() == MembershipStatus.ACTIVE
                ? Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), membership.getEndDate()))
                : 0;

        return MembershipResponse.builder()
                .id(membership.getId())
                .userId(membership.getUser().getId())
                .userName(membership.getUser().getName())
                .planName(membership.getPlan().getName())
                .tierName(membership.getTier().getName())
                .tierRank(membership.getTier().getRank())
                .status(membership.getStatus())
                .startDate(membership.getStartDate())
                .endDate(membership.getEndDate())
                .daysRemaining(daysRemaining)
                .benefits(benefits)
                .build();
    }
}
