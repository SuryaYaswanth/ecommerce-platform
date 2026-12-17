package com.api.ecommerce.cart.repository;

import com.api.ecommerce.cart.entity.Cart;
import com.api.ecommerce.cart.entity.CartItem;
import com.api.ecommerce.product.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem,Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    @EntityGraph(attributePaths = "product")
    List<CartItem> findByCartId(Long cartId);

    void deleteByCartId(Long cartId);
}
