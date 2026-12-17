package com.api.ecommerce.cart.service;

import com.api.ecommerce.cart.dto.AddToCartRequest;
import com.api.ecommerce.cart.dto.CartItemResponse;
import com.api.ecommerce.cart.dto.CartResponse;
import com.api.ecommerce.cart.dto.UpdateCartItemRequest;
import com.api.ecommerce.cart.entity.Cart;
import com.api.ecommerce.cart.entity.CartItem;
import com.api.ecommerce.cart.repository.CartItemRepository;
import com.api.ecommerce.cart.repository.CartRepository;
import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.product.entity.Product;
import com.api.ecommerce.product.repository.ProductRepository;
import com.api.ecommerce.product.service.ProductService;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductService productService;
    private final ProductRepository productRepository;

    public void addToCart(AddToCartRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(request.productId()).orElseThrow(() ->
                new ResourceNotFoundException("Product not found"));
        Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });
        Optional<CartItem> existingCartItem = cartItemRepository.findByCartAndProduct(cart, product);
        if (existingCartItem.isPresent()) {
            CartItem cartItem =
                    existingCartItem.get();

            cartItem.setQuantity(
                    cartItem.getQuantity()
                            + request.quantity());

            cartItemRepository.save(cartItem);
        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(
                    request.quantity());

            cartItemRepository.save(cartItem);
        }
    }

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("User not found")
        );
        Optional<Cart> cartOptional = cartRepository.findByUser(user);
        if (cartOptional.isEmpty()) {
            return new CartResponse(
                    null,
                    List.of(),
                    BigDecimal.ZERO
            );
        }

        Cart cart = cartOptional.get();

        //fetch cart items
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        List<CartItemResponse> items = cartItems.stream().map(
                cartItem -> {
                    Product product = cartItem.getProduct();
                    BigDecimal totalPrice = product.getPrice()
                            .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                    return new CartItemResponse(
                            cartItem.getId(),
                            product.getId(),
                            product.getName(),
                            cartItem.getQuantity(),
                            product.getPrice(),
                            totalPrice
                    );
                }
        ).toList();

        BigDecimal grandTotal = items.stream()
                .map(CartItemResponse::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(
                cart.getId(),
                items,
                grandTotal
        );
    }

    @Transactional
    public void updateCartItem(Long cartItemId, UpdateCartItemRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        //Ensure the item belongs to the authenticated user
        if (!cartItem.getCart().getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot modify another user's cart"
            );
        }

        Product product = cartItem.getProduct();

        // Validate available stock
        if (request.quantity() > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds available stock"
            );
        }

        cartItem.setQuantity(request.quantity());

        cartItemRepository.save(cartItem);
    }

    @Transactional
    public void removeCartItem(Long cartItemId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        // Verify that the cart belongs to the authenticated user
        if (!cartItem.getCart().getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "You cannot remove another user's cart item"
            );
        }

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void clearCart() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        cartItemRepository.deleteByCartId(cart.getId());


    }
}
