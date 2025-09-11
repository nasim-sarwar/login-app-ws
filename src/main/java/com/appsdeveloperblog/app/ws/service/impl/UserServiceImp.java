package com.appsdeveloperblog.app.ws.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.appsdeveloperblog.app.ws.io.entity.PasswordResetTokenEntity;
import com.appsdeveloperblog.app.ws.io.repository.PasswordResetTokenRepository;
import com.appsdeveloperblog.app.ws.service.EmailService;
import com.appsdeveloperblog.app.ws.shared.Utils;
import com.appsdeveloperblog.app.ws.ui.model.request.MailRequest;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.appsdeveloperblog.app.ws.exception.UserServiceException;
import com.appsdeveloperblog.app.ws.io.entity.AddressEntity;
import com.appsdeveloperblog.app.ws.io.entity.UserEntity;
import com.appsdeveloperblog.app.ws.io.repository.UserRepository;
import com.appsdeveloperblog.app.ws.service.UserService;
import com.appsdeveloperblog.app.ws.shared.dto.AddressDTO;
import com.appsdeveloperblog.app.ws.shared.dto.UserDto;
import com.appsdeveloperblog.app.ws.ui.model.response.ErrorMessages;

// Author: Nasim_Sarwar
// Marks this class as a Spring Service to handle business logic related to users
@Service
public class UserServiceImp implements UserService {

    @Autowired
    UserRepository userRespository; // Repository for UserEntity CRUD operations

    @Autowired
    Utils utils; // Utility class for generating IDs and tokens

    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder; // Password encoder for secure storage

    @Autowired
    PasswordResetTokenRepository passwordResetTokenRepository; // Repository for PasswordResetTokenEntity

    @Autowired
    private Configuration config; // Freemarker configuration for email templates

    @Autowired
    private EmailService service; // Service to send emails

    /**
     * Create a new user
     * @param user UserDto object containing user details
     * @return UserDto object of saved user
     */
    @Override
    public UserDto createUser(UserDto user) {
        ModelMapper mapper = new ModelMapper();

        // Check if email already exists
        if (userRespository.findByEmail(user.getEmail()) != null)
            throw new RuntimeException("Record already exists");

        // Generate unique IDs for addresses
        user.getAddresses().forEach(e -> e.setAddressId(utils.generateAddressId(20)));

        // Map DTO to Entity
        UserEntity userEntity = mapper.map(user, UserEntity.class);
        userEntity.setUserId(utils.generateUserId(20));
        userEntity.setEncryptedPassword(bCryptPasswordEncoder.encode(user.getPassword()));

        // Save to database
        UserEntity userStoredDetails = userRespository.save(userEntity);

        // Map back to DTO
        return mapper.map(userStoredDetails, UserDto.class);
    }

    /**
     * Get user by email
     */
    @Override
    public UserDto getUser(String email) {
        UserEntity userEntity = userRespository.findByEmail(email);
        return new ModelMapper().map(userEntity, UserDto.class);
    }

    /**
     * Get user by userId
     */
    @Override
    public UserDto getUserByUserId(String userId) {
        UserEntity userEntity = userRespository.findByUserId(userId);
        return new ModelMapper().map(userEntity, UserDto.class);
    }

    /**
     * Update existing user's first name and last name
     */
    @Override
    public UserDto updateUser(String userId, UserDto userDto) {
        UserEntity userEntity = userRespository.findByUserId(userId);
        if (userEntity == null)
            throw new UserServiceException(ErrorMessages.NO_RECORD_FOUND.getErrorMessage());

        userEntity.setFirstName(userDto.getFirstName());
        userEntity.setLastName(userDto.getLastName());
        UserEntity storedUserEntity = userRespository.save(userEntity);

        return new ModelMapper().map(storedUserEntity, UserDto.class);
    }

    /**
     * Delete a user by userId
     */
    @Override
    public void deleteUser(String userId) {
        UserEntity userEntity = userRespository.findByUserId(userId);
        userRespository.delete(userEntity);
    }

    /**
     * Get paginated list of users
     */
    @Override
    public List<UserDto> getUsers(int page, int limit) {
        List<UserDto> returnValue = new ArrayList<>();
        if (page > 0) page = page - 1;

        Pageable pageableRequest = PageRequest.of(page, limit);
        Page<UserEntity> usersPage = userRespository.findAll(pageableRequest);
        List<UserEntity> users = usersPage.getContent();

        for (UserEntity userEntity : users) {
            UserDto userDto = new UserDto();
            BeanUtils.copyProperties(userEntity, userDto);
            returnValue.add(userDto);
        }
        return returnValue;
    }

    /**
     * Verify email using token
     */
    @Override
    public boolean verifyEmailToken(String token) {
        boolean returnValue = false;

        // Find user by verification token
        UserEntity userEntity = userRespository.findUserByEmailVerificationToken(token);
        if (userEntity != null) {
            boolean tokenExpired = Utils.hasTokenExpired(token);
            if (!tokenExpired) {
                userEntity.setEmailVerificationToken(null);
                userEntity.setEmailVerificationStatus(Boolean.TRUE);
                userRespository.save(userEntity);
                returnValue = true;
            }
        }
        return returnValue;
    }

    /**
     * Request password reset by generating token and sending email
     */
    @Override
    public boolean requestPasswordReset(String email) {
        boolean returnValue = false;

        UserEntity userEntity = userRespository.findByEmail(email);
        if (userEntity == null) return returnValue;

        // Generate token and save in DB
        String token = utils.generatePasswordResetToken(userEntity.getUserId());
        PasswordResetTokenEntity passwordResetTokenEntity = new PasswordResetTokenEntity();
        passwordResetTokenEntity.setToken(token);
        passwordResetTokenEntity.setUserDetails(userEntity);
        passwordResetTokenRepository.save(passwordResetTokenEntity);

        // Prepare email
        MailRequest request = new MailRequest();
        request.setFirstName(userEntity.getFirstName());
        request.setLastName(userEntity.getLastName());
        request.setTo(userEntity.getEmail());
        request.setFrom("atoztraders39@gmail.com");
        request.setSubject("PASSWORD RESET");

        Map<String, Object> model = new HashMap<>();
        model.put("firstName", userEntity.getFirstName());
        model.put("lastName", userEntity.getLastName());
        model.put("location", "Bangalore,India");
        model.put("TOKEN", token);

        try {
            Template t = config.getTemplate("password-reset-template.ftl");
            service.sendEmail(request, model, t);
            Template tem = config.getTemplate("email-template.ftl");
            request.setSubject("Login_System");
            service.sendEmail(request, model, tem);
        } catch (IOException t) {
            throw new RuntimeException("Mail Sending failure: " + t.getMessage());
        }

        return returnValue;
    }

    /**
     * Reset user password using token
     */
    @Override
    public boolean resetPassword(String token, String password) {
        boolean returnValue = false;

        if (Utils.hasTokenExpired(token)) return returnValue;

        PasswordResetTokenEntity passwordResetTokenEntity = passwordResetTokenRepository.findByToken(token);
        if (passwordResetTokenEntity == null) return returnValue;

        String encodedPassword = bCryptPasswordEncoder.encode(password);
        UserEntity userEntity = passwordResetTokenEntity.getUserDetails();
        userEntity.setEncryptedPassword(encodedPassword);
        UserEntity savedUserEntity = userRespository.save(userEntity);

        if (savedUserEntity != null && savedUserEntity.getEncryptedPassword().equalsIgnoreCase(encodedPassword)) {
            returnValue = true;
        }

        passwordResetTokenRepository.delete(passwordResetTokenEntity);

        return returnValue;
    }

    /**
     * Load user by username for Spring Security authentication
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = userRespository.findByEmail(username);
        if (userEntity == null)
            throw new UsernameNotFoundException("User does not exist");
        return new User(username, userEntity.getEncryptedPassword(), new ArrayList<>());
    }
}
