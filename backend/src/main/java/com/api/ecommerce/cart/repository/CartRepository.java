package com.api.ecommerce.cart.repository;

import com.api.ecommerce.cart.entity.Cart;
import com.api.ecommerce.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart,Long> {
    Optional<Cart> findByUser(User user);
}
