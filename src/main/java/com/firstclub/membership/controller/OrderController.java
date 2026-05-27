package com.firstclub.membership.controller;

import com.firstclub.membership.dto.OrderResponse;
import com.firstclub.membership.dto.PlaceOrderRequest;
import com.firstclub.membership.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "APIs for placing orders (used for tier eligibility evaluation)")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Place an order",
               description = "Records an order for a user. Orders contribute to tier eligibility criteria such as order count and monthly order value.")
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(request));
    }
}
