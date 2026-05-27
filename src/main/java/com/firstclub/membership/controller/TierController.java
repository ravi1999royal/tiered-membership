package com.firstclub.membership.controller;

import com.firstclub.membership.dto.EligibleTierResponse;
import com.firstclub.membership.dto.TierResponse;
import com.firstclub.membership.service.TierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tiers")
@RequiredArgsConstructor
@Tag(name = "Membership Tiers", description = "APIs for browsing tiers and evaluating tier eligibility")
public class TierController {

    private final TierService tierService;

    @GetMapping
    @Operation(summary = "Get all active membership tiers",
               description = "Returns all active tiers ordered by rank, with their configurable benefits")
    public ResponseEntity<List<TierResponse>> getAllActiveTiers() {
        return ResponseEntity.ok(tierService.getAllActiveTiers());
    }

    @GetMapping("/eligible/{userId}")
    @Operation(summary = "Evaluate eligible tier for a user",
               description = "Evaluates all tier criteria against the user's order history and cohort to determine the highest eligible tier")
    public ResponseEntity<EligibleTierResponse> getEligibleTier(@PathVariable Long userId) {
        return ResponseEntity.ok(tierService.evaluateEligibleTier(userId));
    }
}
