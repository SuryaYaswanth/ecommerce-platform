package com.api.ecommerce.order.controller;

import com.api.ecommerce.dto.ApiResponse;
import com.api.ecommerce.dto.PageResponseDto;
import com.api.ecommerce.order.dto.CheckoutRequest;
import com.api.ecommerce.order.dto.OrderDetailsResponse;
import com.api.ecommerce.order.dto.OrderResponse;
import com.api.ecommerce.order.dto.UpdateOrderStatusRequest;
import com.api.ecommerce.order.service.CheckoutService;
import com.api.ecommerce.order.service.OrderCancellationService;
import com.api.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Validated
@RequiredArgsConstructor
public class OrderController {
    private final CheckoutService checkoutService;
    private final OrderService orderService;
    private final OrderCancellationService cancellationService;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderResponse>> checkout(
            @Valid @RequestBody CheckoutRequest request
    ){
        OrderResponse orderResponse = checkoutService.checkout(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order placed successfully",
                        orderResponse
                )
        );
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<PageResponseDto<OrderDetailsResponse>>>getMyOrders(
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value=0, message="Page number cannot be negative")
            int page,
            @RequestParam(name="size", defaultValue = "10")
            @Min(value=1, message="Page size must be at least 1")
            @Max(value=100, message = "Page size cannot exceed 100")
            int size){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order fetched successfully",
                        orderService.getMyOrders(page, size)
                )
        );
    }

    @GetMapping("/orderId/{orderId}")
    public ResponseEntity<ApiResponse<OrderDetailsResponse>> getOrderById(
            @PathVariable(name="orderId") Long orderId){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order retrieved successfully",
                        orderService.getOrderById(orderId)
                )
        );
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponseDto<OrderDetailsResponse>>>
    getAllOrders(
            @RequestParam(name="page",defaultValue = "0") int page,
            @RequestParam(name="size",defaultValue = "10") int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Orders fetched successfully",
                        orderService.getAllOrders(page, size)
                )
        );
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderDetailsResponse>>
    updateOrderStatus(
            @PathVariable(name = "orderId") Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order status updated successfully",
                        orderService.updateOrderStatus(
                                orderId,
                                request
                        )
                )
        );
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelOrder(
            @PathVariable(name = "orderId") Long orderId) {

        cancellationService.cancelOrder(orderId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order cancelled successfully",
                        null
                )
        );
    }
}
