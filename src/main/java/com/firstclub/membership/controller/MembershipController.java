package com.firstclub.membership.controller;

import com.firstclub.membership.dto.ChangeTierRequest;
import com.firstclub.membership.dto.MembershipResponse;
import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
@Tag(name = "Memberships", description = "APIs for subscribing, upgrading, downgrading, cancelling, and tracking memberships")
public class MembershipController {

    private final MembershipService membershipService;

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe to a membership",
               description = "Creates a new membership for the user with the selected plan and tier")
    public ResponseEntity<MembershipResponse> subscribe(@Valid @RequestBody SubscribeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membershipService.subscribe(request));
    }

    @PutMapping("/{id}/upgrade")
    @Operation(summary = "Upgrade membership tier",
               description = "Upgrades the membership to a higher tier. Target tier must have a higher rank than the current tier.")
    public ResponseEntity<MembershipResponse> upgradeTier(
            @PathVariable Long id,
            @Valid @RequestBody ChangeTierRequest request) {
        return ResponseEntity.ok(membershipService.upgradeTier(id, request.getTargetTierId()));
    }

    @PutMapping("/{id}/downgrade")
    @Operation(summary = "Downgrade membership tier",
               description = "Downgrades the membership to a lower tier. Target tier must have a lower rank than the current tier.")
    public ResponseEntity<MembershipResponse> downgradeTier(
            @PathVariable Long id,
            @Valid @RequestBody ChangeTierRequest request) {
        return ResponseEntity.ok(membershipService.downgradeTier(id, request.getTargetTierId()));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel membership",
               description = "Cancels an active membership immediately. End date is set to today.")
    public ResponseEntity<MembershipResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(membershipService.cancel(id));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get active membership for a user",
               description = "Returns the currently active membership with plan details, tier, benefits, and expiry information")
    public ResponseEntity<MembershipResponse> getActiveMembership(@PathVariable Long userId) {
        return ResponseEntity.ok(membershipService.getActiveMembershipByUserId(userId));
    }

    @GetMapping("/user/{userId}/history")
    @Operation(summary = "Get membership history for a user",
               description = "Returns all memberships (active, cancelled, expired) for the user")
    public ResponseEntity<List<MembershipResponse>> getMembershipHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(membershipService.getMembershipHistoryByUserId(userId));
    }
}
