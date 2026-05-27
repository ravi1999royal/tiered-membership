package com.firstclub.membership.service.criteria;

import com.firstclub.membership.entity.TierCriteria;
import com.firstclub.membership.enums.CriteriaType;

public interface TierCriteriaEvaluator {

    boolean evaluate(Long userId, TierCriteria criteria);

    CriteriaType getSupportedType();
}
