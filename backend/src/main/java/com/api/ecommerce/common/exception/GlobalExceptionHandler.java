package com.api.ecommerce.common.exception;

import com.api.ecommerce.category.exception.CategoryAlreadyExistsException;
import com.api.ecommerce.dto.ApiResponse;
import com.api.ecommerce.order.exception.InValidOrderStateException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<String>> handleEmailAlreadyExistsException(EmailAlreadyExistsException e){
        return ResponseEntity.badRequest().body(new ApiResponse<String>(false, "Email already exists", null));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleUserNotFoundException(UserNotFoundException e){
    return ResponseEntity.badRequest().body(new ApiResponse<String>(false, "User not found", null));}

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleResourceNotFoundException(
            ResourceNotFoundException e) {

        ApiResponse<String> response = new ApiResponse<String>(
                false,
                e.getMessage(), null
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleBadCredentials(
            BadCredentialsException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(
                        new ApiResponse<String>(
                                false,
                                ex.getMessage(), null
                        )
                );
    }

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<String>> handleCategoryAlreadyExistsException(CategoryAlreadyExistsException e){
        return ResponseEntity.badRequest().body(new ApiResponse<String>(false, "Category already exists", null));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(
                new ApiResponse<>(
                        false,
                        "Invalid pagination parameters",
                        null
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(
                        false,
                        ex.getMessage(),
                        null
                ));
    }

    @ExceptionHandler(InValidOrderStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidOrderState(
            InValidOrderStateException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(
                        new ApiResponse<>(
                                false,
                                ex.getMessage(),
                                null
                        )
                );
    }

}