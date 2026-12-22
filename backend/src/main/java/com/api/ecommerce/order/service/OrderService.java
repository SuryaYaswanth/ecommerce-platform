package com.api.ecommerce.order.service;

import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.dto.PageResponseDto;
import com.api.ecommerce.order.dto.OrderDetailsResponse;
import com.api.ecommerce.order.dto.OrderItemResponse;
import com.api.ecommerce.order.dto.UpdateOrderStatusRequest;
import com.api.ecommerce.order.entity.Order;
import com.api.ecommerce.order.entity.OrderItem;
import com.api.ecommerce.order.entity.OrderStatus;
import com.api.ecommerce.order.exception.InValidOrderStateException;
import com.api.ecommerce.order.repository.OrderRepository;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import com.api.ecommerce.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponseDto<OrderDetailsResponse> getMyOrders(int page, int size) {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = PaginationUtils.createPageable(page,size,Sort.by("createdAt").descending());
        Page<OrderDetailsResponse> orderPage = orderRepository
                .findByUserId(user.getId(), pageable).map(this::mapToResponse);

        return new PageResponseDto<>(
                orderPage.getContent(),
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.isFirst(),
                orderPage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public OrderDetailsResponse getOrderById(Long orderId) {
        String email = SecurityContextHolder
                .getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<OrderDetailsResponse> getAllOrders(
            int page, int size
    ){
        Pageable pageable = PaginationUtils
                .createPageable(page,size, Sort.by("createdAt")
                        .descending().and
                                (Sort.by("id")
                                .descending()));
        Page<OrderDetailsResponse> orderPage = orderRepository.findAll(pageable)
                                                .map(this::mapToResponse);
        return new PageResponseDto<>(
                orderPage.getContent(),
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.isFirst(),
                orderPage.isLast()
        );
    }

    @Transactional
    public OrderDetailsResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request
    ){
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));
        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.status();

        if(!isValidTransition(currentStatus, newStatus)){
            throw new InValidOrderStateException(
                    "Invalid order status transition:"
                    + currentStatus + "->" +  newStatus
            );
        }
        order.setStatus(newStatus);
        orderRepository.save(order);
        return mapToResponse(order);
    }

    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next
    ){
        return switch (current){
            case PLACED ->
                next == OrderStatus.CONFIRMED;

            case CONFIRMED ->
                next == OrderStatus.SHIPPED;

            case SHIPPED ->
                next == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }

    private OrderDetailsResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems()
                .stream().map(this::mapItemToResponse)
                .toList();

        return new OrderDetailsResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items
        );
    }

    private OrderItemResponse mapItemToResponse(OrderItem item) {
        BigDecimal totalPrice = item.getPriceAtPurchase().multiply(
                BigDecimal.valueOf(item.getQuantity())
        );
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPriceAtPurchase(),
                totalPrice
        );
    }
}
