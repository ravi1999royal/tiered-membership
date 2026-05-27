package com.firstclub.membership.dto;

import com.firstclub.membership.enums.MembershipStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembershipResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String planName;
    private String tierName;
    private int tierRank;
    private MembershipStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private long daysRemaining;
    private List<BenefitResponse> benefits;
}
