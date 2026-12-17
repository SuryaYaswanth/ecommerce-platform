package com.api.ecommerce.auth.service;

import com.api.ecommerce.auth.dto.LoginRequest;
import com.api.ecommerce.auth.dto.LoginResponse;
import com.api.ecommerce.auth.dto.RegisterRequest;
import com.api.ecommerce.common.exception.EmailAlreadyExistsException;
import com.api.ecommerce.role.entity.Role;
import com.api.ecommerce.role.repository.RoleRepository;
import com.api.ecommerce.security.jwt.JwtService;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        Role role = roleRepository
                .findByName("ROLE_USER")
                .orElseThrow();

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(
                        passwordEncoder.encode(
                                request.password()))
                .role(role)
                .build();

        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password()
                    ));

        } catch (AuthenticationException ex) {

            throw new BadCredentialsException(
                    "Invalid credentials");
        }

        String token = jwtService.generateToken(request.email());
        return new LoginResponse(token);

    }
}
