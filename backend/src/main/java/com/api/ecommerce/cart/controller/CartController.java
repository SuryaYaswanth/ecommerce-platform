package com.api.ecommerce.cart.controller;

import com.api.ecommerce.cart.dto.AddToCartRequest;
import com.api.ecommerce.cart.dto.CartResponse;
import com.api.ecommerce.cart.dto.UpdateCartItemRequest;
import com.api.ecommerce.cart.service.CartService;
import com.api.ecommerce.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("items")
    public ResponseEntity<ApiResponse<Void>>addToCart(
            @Valid @RequestBody AddToCartRequest request
            ){
        cartService.addToCart(request);

        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Product added to cart successfully",
                null
        ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {

        CartResponse cartResponse =
                cartService.getCart();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart fetched successfully",
                        cartResponse
                )
        );
    }

    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<Void>> updateCartItem(
            @PathVariable(name="cartItemId") Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request
            ) {
        cartService.updateCartItem(cartItemId, request);
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Cart item quantity updated successfully",
                null
        ));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<Void>> removeCartItem(
            @PathVariable(name="cartItemId") Long cartItemId) {

        cartService.removeCartItem(cartItemId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart item removed successfully",
                        null
                )
        );
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {

        cartService.clearCart();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart cleared successfully",
                        null
                )
        );
    }
}
