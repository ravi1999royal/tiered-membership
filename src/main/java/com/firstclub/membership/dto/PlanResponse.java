package com.firstclub.membership.dto;

import com.firstclub.membership.enums.DurationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanResponse {
    private Long id;
    private String name;
    private DurationType durationType;
    private int durationMonths;
    private BigDecimal price;
}
