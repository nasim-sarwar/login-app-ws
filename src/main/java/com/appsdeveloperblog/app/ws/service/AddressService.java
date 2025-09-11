package com.appsdeveloperblog.app.ws.service;

import java.util.List;

import com.appsdeveloperblog.app.ws.shared.dto.AddressDTO;

// Service interface for managing user addresses
// Defines the contract for address-related operations
public interface AddressService {

    /**
     * Get all addresses associated with a specific user.
     *
     * @param userId Public user ID
     * @return List of AddressDTO objects
     */
    List<AddressDTO> getAddresses(String userId);

    /**
     * Get a single address by its address ID.
     *
     * @param addressId Public address ID
     * @return AddressDTO object corresponding to the addressId
     */
    AddressDTO getAddress(String addressId);
}

