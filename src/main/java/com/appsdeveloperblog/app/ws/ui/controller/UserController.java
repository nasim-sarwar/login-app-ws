package com.appsdeveloperblog.app.ws.ui.controller;

import java.lang.reflect.Type;
import java.util.*;

import com.appsdeveloperblog.app.ws.service.EmailService;
import com.appsdeveloperblog.app.ws.ui.model.request.MailRequest;
import com.appsdeveloperblog.app.ws.ui.model.request.PasswordResetRequestModel;
import com.appsdeveloperblog.app.ws.ui.model.response.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.appsdeveloperblog.app.ws.exception.UserServiceException;
import com.appsdeveloperblog.app.ws.service.AddressService;
import com.appsdeveloperblog.app.ws.service.UserService;
import com.appsdeveloperblog.app.ws.shared.dto.AddressDTO;
import com.appsdeveloperblog.app.ws.shared.dto.UserDto;
import com.appsdeveloperblog.app.ws.ui.model.request.UserDetailsRequestModel;
import com.google.common.reflect.TypeToken;

// Author: Nasim_Sarwar
// REST Controller for managing user-related operations
@RestController
@RequestMapping("/users") // Base URL for this controller
public class UserController {

	@Autowired
	UserService userService; // Handles user business logic

	@Autowired
	AddressService addressService; // Handles address business logic

	@Autowired
	private EmailService service; // Handles email sending

	/**
	 * GET /users/{id} - Get a user by userId
	 */
	@GetMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE })
	public UserRest getUser(@PathVariable String id) {
		ModelMapper mapper = new ModelMapper();
		UserDto userDto = userService.getUserByUserId(id);
		return mapper.map(userDto, UserRest.class);
	}

	/**
	 * POST /users - Create a new user
	 */
	@PostMapping(
			consumes = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE }
	)
	public UserRest createUser(@RequestBody UserDetailsRequestModel userDetails) throws Exception {
		// Validate required fields
		if(userDetails.getFirstName().isEmpty() || userDetails.getLastName().isEmpty() ||
				userDetails.getEmail().isEmpty() || userDetails.getPassword().isEmpty()) {
			throw new UserServiceException(ErrorMessages.MISSING_REQUIRED_FIELD.getErrorMessage());
		}

		ModelMapper modelMapper = new ModelMapper();
		UserDto userDto = modelMapper.map(userDetails, UserDto.class);
		UserDto createdUser = userService.createUser(userDto);

		return modelMapper.map(createdUser, UserRest.class);
	}

	/**
	 * PUT /users/{id} - Update existing user details
	 */
	@PutMapping(
			path = "/{id}",
			consumes = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE },
			produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE }
	)
	public UserRest updateUser(@PathVariable String id, @RequestBody UserDetailsRequestModel userDetails) {
		ModelMapper modelMapper = new ModelMapper();
		UserDto userDto = modelMapper.map(userDetails, UserDto.class);
		UserDto updatedUser = userService.updateUser(id, userDto);
		return modelMapper.map(updatedUser, UserRest.class);
	}

	/**
	 * DELETE /users/{id} - Delete a user by userId
	 */
	@DeleteMapping(path = "/{id}", produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE })
	public OperationStatusModel deleteUser(@PathVariable String id) {
		OperationStatusModel returnValue = new OperationStatusModel();
		returnValue.setOperationName(RequestOperationName.DELETE.name());

		userService.deleteUser(id);

		returnValue.setOperationResult(RequestOperationStatus.SUCCESS.name());
		return returnValue;
	}

	/**
	 * GET /users - Get paginated list of users
	 */
	@GetMapping(produces = { MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_JSON_VALUE })
	public List<UserRest> getUsers(@RequestParam(value = "page", defaultValue = "0") int page,
								   @RequestParam(value = "limit", defaultValue = "2") int limit) {
		List<UserDto> users = userService.getUsers(page, limit);
		Type listType = new TypeToken<List<UserRest>>() {}.getType();
		return new ModelMapper().map(users, listType);
	}

	/**
	 * GET /users/{id}/addresses - Get all addresses for a user
	 */
	@GetMapping(path = "/{id}/addresses", produces = { MediaType.APPLICATION_XML_VALUE,
			MediaType.APPLICATION_JSON_VALUE, "application/hal+json" })
	public List<AddressesRest> getUserAddresses(@PathVariable String id) {
		List<AddressDTO> addressesDTO = addressService.getAddresses(id);
		if (addressesDTO != null && !addressesDTO.isEmpty()) {
			Type listType = new TypeToken<List<AddressesRest>>() {}.getType();
			return new ModelMapper().map(addressesDTO, listType);
		}
		return new ArrayList<>();
	}

	/**
	 * GET /users/email-verification?token=xxx - Verify user email
	 */
	@GetMapping(path = "/email-verification", produces = { MediaType.APPLICATION_JSON_VALUE,
			MediaType.APPLICATION_XML_VALUE })
	public OperationStatusModel verifyEmailToken(@RequestParam(value = "token") String token) {
		OperationStatusModel returnValue = new OperationStatusModel();
		returnValue.setOperationName(RequestOperationName.VERIFY_EMAIL.name());

		boolean isVerified = userService.verifyEmailToken(token);

		returnValue.setOperationResult(isVerified ? RequestOperationStatus.SUCCESS.name() :
				RequestOperationStatus.ERROR.name());
		return returnValue;
	}

	/**
	 * POST /users/password-reset-request - Request password reset email
	 */
	@PostMapping(path = "/password-reset-request",
			produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
			consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
	public OperationStatusModel requestReset(@RequestBody PasswordResetRequestModel passwordResetRequestModel) {
		OperationStatusModel returnValue = new OperationStatusModel();
		boolean operationResult = userService.requestPasswordReset(passwordResetRequestModel.getEmail());

		returnValue.setOperationName(RequestOperationName.REQUEST_PASSWORD_RESET.name());
		returnValue.setOperationResult(operationResult ? RequestOperationStatus.SUCCESS.name() :
				RequestOperationStatus.ERROR.name());
		return returnValue;
	}

	/*
	 * Optional: send email endpoint (currently commented)
	 */
    /*
    @PostMapping(path ="/sendingEmail")
    public MailResponse sendEmail(@RequestBody MailRequest request) {
        Map<String, Object> model = new HashMap<>();
        model.put("Name", request.getName());
        model.put("location", "Bangalore,India");
        return service.sendEmail(request, model);
    }
    */
}
