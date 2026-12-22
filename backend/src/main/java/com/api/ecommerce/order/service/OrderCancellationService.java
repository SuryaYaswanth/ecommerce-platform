package com.api.ecommerce.order.service;

import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.order.entity.Order;
import com.api.ecommerce.order.entity.OrderItem;
import com.api.ecommerce.order.entity.OrderStatus;
import com.api.ecommerce.order.exception.InValidOrderStateException;
import com.api.ecommerce.order.repository.OrderRepository;
import com.api.ecommerce.product.entity.Product;
import com.api.ecommerce.product.repository.ProductRepository;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderCancellationService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public void cancelOrder(Long orderId) {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = order.getUser().getId().equals(user.getId());
        if(!isAdmin && !isOwner){
            throw new AccessDeniedException(
                    "You cannot cancel another users order"
            );
        }

        if (order.getStatus() != OrderStatus.PLACED &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new InValidOrderStateException(
                    "Order cannot be cancelled in status: "
                            + order.getStatus()
            );
        }

        for (OrderItem item : order.getItems()) {

            Product product = productRepository
                    .findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found"));

            product.setStockQuantity(
                    product.getStockQuantity() + item.getQuantity()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

    }
}
