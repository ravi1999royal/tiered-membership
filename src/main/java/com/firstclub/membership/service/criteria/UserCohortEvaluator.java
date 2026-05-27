package com.firstclub.membership.service.criteria;

import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.enums.CriteriaType;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserCohortEvaluator implements TierCriteriaEvaluator {

    private final AppUserRepository userRepository;

    @Override
    public boolean evaluate(Long userId, TierCriteria criteria) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (user.getCohort() == null) {
            return false;
        }

        return switch (criteria.getOperator()) {
            case "==" -> user.getCohort().equalsIgnoreCase(criteria.getThreshold());
            case "!=" -> !user.getCohort().equalsIgnoreCase(criteria.getThreshold());
            default -> false;
        };
    }

    @Override
    public CriteriaType getSupportedType() {
        return CriteriaType.USER_COHORT;
    }
}
