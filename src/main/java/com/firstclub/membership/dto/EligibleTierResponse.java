package com.firstclub.membership.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibleTierResponse {
    private Long userId;
    private String currentTier;
    private String eligibleTier;
    private boolean upgradeAvailable;
    private List<CriteriaEvalResult> evaluations;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CriteriaEvalResult {
        private String tierName;
        private String criteriaType;
        private String threshold;
        private boolean met;
    }
}
