package com.firstclub.membership.config;

import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.BenefitType;
import com.firstclub.membership.enums.CriteriaType;
import com.firstclub.membership.enums.DurationType;
import com.firstclub.membership.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final AppUserRepository userRepository;
    private final UserOrderRepository orderRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (planRepository.count() > 0) {
            log.info("Data already initialized, skipping seed.");
            return;
        }

        log.info("Initializing seed data...");
        seedPlans();
        seedTiers();
        seedUsers();
        log.info("Seed data initialization complete.");
    }

    private void seedPlans() {
        planRepository.save(MembershipPlan.builder()
                .name("Monthly Plan")
                .durationType(DurationType.MONTHLY)
                .durationMonths(1)
                .price(new BigDecimal("9.99"))
                .build());

        planRepository.save(MembershipPlan.builder()
                .name("Quarterly Plan")
                .durationType(DurationType.QUARTERLY)
                .durationMonths(3)
                .price(new BigDecimal("24.99"))
                .build());

        planRepository.save(MembershipPlan.builder()
                .name("Yearly Plan")
                .durationType(DurationType.YEARLY)
                .durationMonths(12)
                .price(new BigDecimal("89.99"))
                .build());

        log.info("Seeded 3 membership plans");
    }

    private void seedTiers() {
        MembershipTier silver = MembershipTier.builder()
                .name("Silver")
                .rank(1)
                .build();
        silver.getBenefits().add(TierBenefit.builder()
                .tier(silver).benefitType(BenefitType.DISCOUNT_PERCENT).value("5").build());
        silver.getBenefits().add(TierBenefit.builder()
                .tier(silver).benefitType(BenefitType.FREE_DELIVERY).value("true").build());
        silver.getCriteria().add(TierCriteria.builder()
                .tier(silver).criteriaType(CriteriaType.ORDER_COUNT).operator(">=").threshold("5").build());
        tierRepository.save(silver);

        MembershipTier gold = MembershipTier.builder()
                .name("Gold")
                .rank(2)
                .build();
        gold.getBenefits().add(TierBenefit.builder()
                .tier(gold).benefitType(BenefitType.DISCOUNT_PERCENT).value("10").build());
        gold.getBenefits().add(TierBenefit.builder()
                .tier(gold).benefitType(BenefitType.FREE_DELIVERY).value("true").build());
        gold.getBenefits().add(TierBenefit.builder()
                .tier(gold).benefitType(BenefitType.EXCLUSIVE_DEALS).value("true").build());
        gold.getCriteria().add(TierCriteria.builder()
                .tier(gold).criteriaType(CriteriaType.ORDER_COUNT).operator(">=").threshold("15").build());
        gold.getCriteria().add(TierCriteria.builder()
                .tier(gold).criteriaType(CriteriaType.MONTHLY_ORDER_VALUE).operator(">=").threshold("5000").build());
        tierRepository.save(gold);

        MembershipTier platinum = MembershipTier.builder()
                .name("Platinum")
                .rank(3)
                .build();
        platinum.getBenefits().add(TierBenefit.builder()
                .tier(platinum).benefitType(BenefitType.DISCOUNT_PERCENT).value("15").build());
        platinum.getBenefits().add(TierBenefit.builder()
                .tier(platinum).benefitType(BenefitType.FREE_DELIVERY).value("true").build());
        platinum.getBenefits().add(TierBenefit.builder()
                .tier(platinum).benefitType(BenefitType.EXCLUSIVE_DEALS).value("true").build());
        platinum.getBenefits().add(TierBenefit.builder()
                .tier(platinum).benefitType(BenefitType.PRIORITY_SUPPORT).value("true").build());
        platinum.getBenefits().add(TierBenefit.builder()
                .tier(platinum).benefitType(BenefitType.EARLY_ACCESS).value("true").build());
        platinum.getCriteria().add(TierCriteria.builder()
                .tier(platinum).criteriaType(CriteriaType.ORDER_COUNT).operator(">=").threshold("30").build());
        platinum.getCriteria().add(TierCriteria.builder()
                .tier(platinum).criteriaType(CriteriaType.MONTHLY_ORDER_VALUE).operator(">=").threshold("15000").build());
        platinum.getCriteria().add(TierCriteria.builder()
                .tier(platinum).criteriaType(CriteriaType.USER_COHORT).operator("==").threshold("VIP").build());
        tierRepository.save(platinum);

        log.info("Seeded 3 membership tiers with benefits and criteria");
    }

    private void seedUsers() {
        AppUser alice = userRepository.save(AppUser.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .cohort("REGULAR")
                .build());

        AppUser bob = userRepository.save(AppUser.builder()
                .name("Bob Smith")
                .email("bob@example.com")
                .cohort("VIP")
                .build());

        AppUser charlie = userRepository.save(AppUser.builder()
                .name("Charlie Brown")
                .email("charlie@example.com")
                .cohort("REGULAR")
                .build());

        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < 8; i++) {
            orderRepository.save(UserOrder.builder()
                    .user(alice)
                    .amount(new BigDecimal("150.00"))
                    .orderDate(now.minusDays(i * 3L))
                    .build());
        }

        for (int i = 0; i < 20; i++) {
            orderRepository.save(UserOrder.builder()
                    .user(bob)
                    .amount(new BigDecimal("500.00"))
                    .orderDate(now.minusDays(i * 2L))
                    .build());
        }

        for (int i = 0; i < 3; i++) {
            orderRepository.save(UserOrder.builder()
                    .user(charlie)
                    .amount(new BigDecimal("75.00"))
                    .orderDate(now.minusDays(i * 5L))
                    .build());
        }

        log.info("Seeded 3 users with sample orders (Alice: 8, Bob: 20, Charlie: 3)");
    }
}
