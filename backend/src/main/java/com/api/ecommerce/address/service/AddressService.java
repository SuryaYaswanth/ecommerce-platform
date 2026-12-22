package com.api.ecommerce.address.service;

import com.api.ecommerce.address.dto.AddressRequest;
import com.api.ecommerce.address.dto.AddressResponse;
import com.api.ecommerce.address.entity.Address;
import com.api.ecommerce.address.repository.AddressRepository;
import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.user.entity.User;
import com.api.ecommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    private User getCurrentUser(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email)
                );
    }

    public AddressResponse createAddress(AddressRequest request){
        User user = getCurrentUser();
        Address address = Address.builder()
                .fullName(request.fullName())
                .phoneNumber(request.phoneNumber())
                .addressLine1(request.addressLine1())
                .addressLine2(request.addressLine2())
                .city(request.city())
                .state(request.state())
                .postalCode(request.postalCode())
                .country(request.country())
                .user(user)
                .build();
        Address savedAddress = addressRepository.save(address);
        return mapToResponse(savedAddress);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses(){
        User user = getCurrentUser();

        return addressRepository.findByUserId(user.getId())
                .stream().map(this::mapToResponse)
                .toList();
    }

    // Get Address By ID
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long id) {

        User user = getCurrentUser();

        Address address = addressRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found"
                        ));

        return mapToResponse(address);
    }

    public AddressResponse updateAddress(
            Long id,
            AddressRequest request) {

        User user = getCurrentUser();

        Address address = addressRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found"
                        ));

        address.setFullName(request.fullName());
        address.setPhoneNumber(request.phoneNumber());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        return mapToResponse(addressRepository.save(address));
    }

    public void deleteAddress(Long id) {

        User user = getCurrentUser();

        Address address = addressRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found"
                        ));

        addressRepository.delete(address);
    }



    private AddressResponse mapToResponse(Address address) {

        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhoneNumber(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry()
        );
    }
}
