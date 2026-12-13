package com.api.ecommerce.config;

import com.api.ecommerce.role.entity.Role;
import com.api.ecommerce.role.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;

    @Bean
    CommandLineRunner initRoles() {

        return args -> {

            if (roleRepository.count() == 0) {

                roleRepository.save(
                        Role.builder()
                                .name("ROLE_USER")
                                .build());

                roleRepository.save(
                        Role.builder()
                                .name("ROLE_ADMIN")
                                .build());
            }
        };
    }
}
