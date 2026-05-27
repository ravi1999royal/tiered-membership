package com.firstclub.membership.controller;

import com.firstclub.membership.dto.PlanResponse;
import com.firstclub.membership.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Membership Plans", description = "APIs for browsing available membership plans")
public class PlanController {

    private final PlanService planService;

    @GetMapping
    @Operation(summary = "Get all active membership plans",
               description = "Returns all currently active membership plans with pricing and duration details")
    public ResponseEntity<List<PlanResponse>> getAllActivePlans() {
        return ResponseEntity.ok(planService.getAllActivePlans());
    }
}
