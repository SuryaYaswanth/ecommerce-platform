package com.api.ecommerce.order.service;

import com.api.ecommerce.address.entity.Address;
import com.api.ecommerce.address.repository.AddressRepository;
import com.api.ecommerce.cart.entity.Cart;
import com.api.ecommerce.cart.entity.CartItem;
import com.api.ecommerce.cart.repository.CartItemRepository;
import com.api.ecommerce.cart.repository.CartRepository;
import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.order.dto.CheckoutRequest;
import com.api.ecommerce.order.dto.OrderResponse;
import com.api.ecommerce.order.entity.Order;
import com.api.ecommerce.order.entity.OrderItem;
import com.api.ecommerce.order.entity.OrderStatus;
import com.api.ecommerce.order.repository.OrderRepository;
import com.api.ecommerce.product.entity.Product;
import com.api.ecommerce.product.repository.ProductRepository;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.UnknownServiceException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final UserRepository  userRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse checkout(CheckoutRequest request){

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if(cartItems.isEmpty()){
            throw new IllegalStateException("Cart is empty");
        }

        Order order = Order.builder()
                .user(user)
                .address(address)
                .status(OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem item : cartItems) {

            Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            int quantity = item.getQuantity();

            if (product.getStockQuantity() < quantity) {
                throw new IllegalStateException(
                        "Insufficient stock quantity for " + product.getName()
                );
            }

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            totalAmount = totalAmount.add(itemTotal);

            product.setStockQuantity(product.getStockQuantity() - quantity);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .priceAtPurchase(product.getPrice())
                    .build();

            order.getItems().add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        cartItemRepository.deleteAll(cartItems);

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getStatus(),
                savedOrder.getTotalAmount(),
                savedOrder.getCreatedAt()
        );

    }
}
