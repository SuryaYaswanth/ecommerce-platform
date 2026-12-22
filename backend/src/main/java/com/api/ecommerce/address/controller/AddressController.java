package com.api.ecommerce.address.controller;

import com.api.ecommerce.address.dto.AddressRequest;
import com.api.ecommerce.address.dto.AddressResponse;
import com.api.ecommerce.address.service.AddressService;
import com.api.ecommerce.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(@Valid
                                  @RequestBody AddressRequest request){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Address Created Successfully",
                        addressService.createAddress(request)
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getMyAddresses() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Address fetched successfully",
                        addressService.getMyAddresses()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddressById(@PathVariable(name="id") Long id){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Address fetched successfully",
                        addressService.getAddressById(id)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable(name="id") Long id,
            @Valid @RequestBody AddressRequest request
    ){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Address updated successfully",
                        addressService.updateAddress(id, request)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable(name="id") Long id){
        addressService.deleteAddress(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Address deleted Successfully",
                        null
                )
        );
    }
}
