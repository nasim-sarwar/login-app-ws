package com.appsdeveloperblog.app.ws.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.appsdeveloperblog.app.ws.io.entity.AddressEntity;
import com.appsdeveloperblog.app.ws.io.entity.UserEntity;
import com.appsdeveloperblog.app.ws.io.repository.AddressRepository;
import com.appsdeveloperblog.app.ws.io.repository.UserRepository;
import com.appsdeveloperblog.app.ws.service.AddressService;
import com.appsdeveloperblog.app.ws.shared.dto.AddressDTO;

// Marks this class as a Spring Service, making it eligible for component scanning and dependency injection
@Service
public class AddressServiceImp implements AddressService {

	// Repository to access AddressEntity data from the database
	@Autowired
	AddressRepository addressRepository;

	// Repository to access UserEntity data from the database
	@Autowired
	UserRepository userRepository;

	/**
	 * Returns a list of addresses associated with a given userId.
	 *
	 * @param userId the public user ID
	 * @return List of AddressDTO objects
	 */
	@Override
	public List<AddressDTO> getAddresses(String userId) {

		List<AddressDTO> returnValue = new ArrayList<>();
		ModelMapper mapper = new ModelMapper(); // Used to map entities to DTOs

		// Fetch user entity by userId
		UserEntity userEntity = userRepository.findByUserId(userId);
		if (userEntity == null)
			return returnValue; // Return empty list if user not found

		// Fetch all addresses associated with the user
		Iterable<AddressEntity> listAddressEntities = addressRepository.findAllByUserDetails(userEntity);

		// Map each AddressEntity to AddressDTO and add to return list
		for(AddressEntity addressEntity : listAddressEntities) {
			returnValue.add(mapper.map(addressEntity, AddressDTO.class));
		}

		return returnValue;
	}

	/**
	 * Returns a single address based on its addressId.
	 *
	 * @param addressId the public address ID
	 * @return AddressDTO object
	 */
	@Override
	public AddressDTO getAddress(String addressId) {
		// Fetch address entity by addressId
		AddressEntity addressEntity = addressRepository.findByAddressId(addressId);
		ModelMapper mapper = new ModelMapper(); // Map entity to DTO
		AddressDTO returnValue = mapper.map(addressEntity, AddressDTO.class);
		return returnValue;
	}
}
