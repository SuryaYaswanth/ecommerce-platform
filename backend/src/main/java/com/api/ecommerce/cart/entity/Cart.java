package com.api.ecommerce.cart.entity;

import com.api.ecommerce.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="carts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="user_Id")
    private User user;
}
