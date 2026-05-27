package com.firstclub.membership.service;

import com.firstclub.membership.dto.BenefitResponse;
import com.firstclub.membership.dto.EligibleTierResponse;
import com.firstclub.membership.dto.EligibleTierResponse.CriteriaEvalResult;
import com.firstclub.membership.dto.TierResponse;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.entity.UserMembership;
import com.firstclub.membership.enums.MembershipStatus;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.AppUserRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.UserMembershipRepository;
import com.firstclub.membership.service.criteria.TierCriteriaEvaluator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TierService {

    private final MembershipTierRepository tierRepository;
    private final UserMembershipRepository membershipRepository;
    private final AppUserRepository userRepository;
    private final List<TierCriteriaEvaluator> evaluators;

    public List<TierResponse> getAllActiveTiers() {
        return tierRepository.findByActiveTrueOrderByRankAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public EligibleTierResponse evaluateEligibleTier(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }

        Map<com.firstclub.membership.enums.CriteriaType, TierCriteriaEvaluator> evaluatorMap =
                evaluators.stream().collect(Collectors.toMap(
                        TierCriteriaEvaluator::getSupportedType, Function.identity()));

        List<MembershipTier> tiers = tierRepository.findByActiveTrueOrderByRankAsc();
        List<CriteriaEvalResult> allEvaluations = new ArrayList<>();
        MembershipTier highestEligibleTier = null;

        for (MembershipTier tier : tiers) {
            boolean tierEligible = false;
            for (TierCriteria criteria : tier.getCriteria()) {
                TierCriteriaEvaluator evaluator = evaluatorMap.get(criteria.getCriteriaType());
                boolean met = evaluator != null && evaluator.evaluate(userId, criteria);

                allEvaluations.add(CriteriaEvalResult.builder()
                        .tierName(tier.getName())
                        .criteriaType(criteria.getCriteriaType().name())
                        .threshold(criteria.getOperator() + " " + criteria.getThreshold())
                        .met(met)
                        .build());

                if (met) {
                    tierEligible = true;
                }
            }
            if (tierEligible) {
                highestEligibleTier = tier;
            }
        }

        String currentTierName = membershipRepository.findByUserIdAndStatus(userId, MembershipStatus.ACTIVE)
                .map(UserMembership::getTier)
                .map(MembershipTier::getName)
                .orElse("None");

        String eligibleTierName = highestEligibleTier != null ? highestEligibleTier.getName() : "None";
        boolean upgradeAvailable = highestEligibleTier != null
                && !eligibleTierName.equals(currentTierName)
                && (currentTierName.equals("None") || isHigherTier(highestEligibleTier, currentTierName, tiers));

        return EligibleTierResponse.builder()
                .userId(userId)
                .currentTier(currentTierName)
                .eligibleTier(eligibleTierName)
                .upgradeAvailable(upgradeAvailable)
                .evaluations(allEvaluations)
                .build();
    }

    private boolean isHigherTier(MembershipTier candidate, String currentTierName, List<MembershipTier> tiers) {
        int currentRank = tiers.stream()
                .filter(t -> t.getName().equals(currentTierName))
                .findFirst()
                .map(MembershipTier::getRank)
                .orElse(0);
        return candidate.getRank() > currentRank;
    }

    TierResponse toResponse(MembershipTier tier) {
        List<BenefitResponse> benefits = tier.getBenefits().stream()
                .filter(b -> b.isActive())
                .map(b -> BenefitResponse.builder()
                        .id(b.getId())
                        .benefitType(b.getBenefitType())
                        .value(b.getValue())
                        .build())
                .toList();

        return TierResponse.builder()
                .id(tier.getId())
                .name(tier.getName())
                .rank(tier.getRank())
                .benefits(benefits)
                .build();
    }
}
