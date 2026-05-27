package com.firstclub.membership.service.criteria;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.enums.CriteriaType;
import com.firstclub.membership.repository.UserOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@Component
@RequiredArgsConstructor
public class MonthlyOrderValueEvaluator implements TierCriteriaEvaluator {

    private final UserOrderRepository orderRepository;

    @Override
    public boolean evaluate(Long userId, TierCriteria criteria) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.with(TemporalAdjusters.firstDayOfMonth())
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfMonth = now.with(TemporalAdjusters.lastDayOfMonth())
                .withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        BigDecimal totalValue = orderRepository.sumAmountByUserIdAndDateRange(
                userId, startOfMonth, endOfMonth);

        BigDecimal threshold = new BigDecimal(criteria.getThreshold());
        int comparison = totalValue.compareTo(threshold);

        return switch (criteria.getOperator()) {
            case ">=" -> comparison >= 0;
            case ">" -> comparison > 0;
            case "==" -> comparison == 0;
            case "<=" -> comparison <= 0;
            case "<" -> comparison < 0;
            default -> false;
        };
    }

    @Override
    public CriteriaType getSupportedType() {
        return CriteriaType.MONTHLY_ORDER_VALUE;
    }
}
