package com.firstclub.membership.service.criteria;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.enums.CriteriaType;
import com.firstclub.membership.repository.UserOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCountEvaluator implements TierCriteriaEvaluator {

    private final UserOrderRepository orderRepository;

    @Override
    public boolean evaluate(Long userId, TierCriteria criteria) {
        long orderCount = orderRepository.countByUserId(userId);
        long threshold = Long.parseLong(criteria.getThreshold());
        return compareValues(orderCount, threshold, criteria.getOperator());
    }

    @Override
    public CriteriaType getSupportedType() {
        return CriteriaType.ORDER_COUNT;
    }

    private boolean compareValues(long actual, long threshold, String operator) {
        return switch (operator) {
            case ">=" -> actual >= threshold;
            case ">" -> actual > threshold;
            case "==" -> actual == threshold;
            case "<=" -> actual <= threshold;
            case "<" -> actual < threshold;
            default -> false;
        };
    }
}
