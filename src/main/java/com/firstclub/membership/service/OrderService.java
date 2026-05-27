package com.firstclub.membership.service;

import com.firstclub.membership.dto.OrderResponse;
import com.firstclub.membership.dto.PlaceOrderRequest;
import com.firstclub.membership.entity.AppUser;
import com.firstclub.membership.entity.UserOrder;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.AppUserRepository;
import com.firstclub.membership.repository.UserOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        AppUser user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        UserOrder order = UserOrder.builder()
                .user(user)
                .amount(request.getAmount())
                .build();

        order = orderRepository.save(order);

        return OrderResponse.builder()
                .id(order.getId())
                .userId(user.getId())
                .amount(order.getAmount())
                .orderDate(order.getOrderDate())
                .build();
    }
}
