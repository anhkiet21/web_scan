package com.project.webscanvuln.auth.service;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import com.project.webscanvuln.common.config.exception.AppException;
import com.project.webscanvuln.common.config.exception.ErrorCode;
import com.project.webscanvuln.common.config.security.JwtUtil;
import com.project.webscanvuln.user.entity.user;
import com.project.webscanvuln.user.repository.userRepository;
import com.project.webscanvuln.auth.dto.request.*;
import com.project.webscanvuln.auth.dto.response.*;
import com.project.webscanvuln.common.config.security.CustomUserDetails;
import com.project.webscanvuln.common.config.security.CustomUserdetailsService;
import com.project.webscanvuln.auth.mapper.*;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Service
public class AuthService {
    @Autowired
    private AuthenticationManager authManager;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private LoginRateLimitService loginRateLimitService;
    @Autowired
    private userRepository userRepository;
    @Autowired
    private AuthMapper authMapper;
    @Autowired
    private CustomUserdetailsService userDetailsService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    
    public LoginResponse handleLogin(LoginRequest request) {
        validateLoginRequest(request);

        if (loginRateLimitService.isBlocked(request.getUsername())) {
            throw new AppException(
                    ErrorCode.ACCOUNT_LOCKED,
                    "Account is locked due to too many failed login attempts trying again 5 minutes later");
        }

        try {
            migrateLegacyPlainPasswordIfNeeded(request.getUsername(), request.getPassword());
            // Authenticate user credentials
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            // Reset failed attempts when login succeeds.
            loginRateLimitService.clearAttempts(request.getUsername());

            // Generate JWT tokens
            CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
            String accessToken = jwtUtil.generateAccessToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);
            // Persist refresh token in database
            persistRefreshToken(userDetails, refreshToken);
            // Update last login time
            user userEntity = userRepository.findById(userDetails.getId())
                    .orElseThrow(() -> new AppException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + userDetails.getId()));
            userEntity.setLastLoginAt(LocalDateTime.now());
            userRepository.save(userEntity);

            // Return tokens in response
            LoginResponse response = new LoginResponse();
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setMessage("Login successful");
            return response;
        }
        catch (BadCredentialsException e) {
            boolean blockedNow = loginRateLimitService.consumeOnFailedAttempt(request.getUsername());
            if (blockedNow) {
                throw new AppException(
                        ErrorCode.ACCOUNT_LOCKED,
                        "Account is locked due to too many failed login attempts trying again 5 minutes later");
            }
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
        catch (LockedException e) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED, "Account is locked");
        }
    }

    public LoginResponse handleRegister(RegisterRequest request) {
        validateRegisterRequest(request);

        if (exitsByUserName(request.getUserName())) {
            throw new AppException(ErrorCode.CONFLICT, "Username is already taken");
        }
        if (exitsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.CONFLICT, "Email is already in use");
        }
        if (exitsByPhone(request.getPhoneNumber())) {
            throw new AppException(ErrorCode.CONFLICT, "Phone number is already in use");
        }
        if (!request.getPassword().equals(request.getRepeatPassword())) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Password and confirm password do not match");
        }

        // Create new user entity and save to database
        user newUser = authMapper.toUser(request);
        newUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        newUser.setCreatedAt(LocalDate.now());
        newUser.setUpdatedAt(LocalDate.now());
        newUser.setLastLoginAt(LocalDateTime.now());
        userRepository.save(newUser);

        // Generate JWT tokens for the new user
        String accessToken = jwtUtil.generateAccessToken(new CustomUserDetails(newUser));
        String refreshToken = jwtUtil.generateRefreshToken(new CustomUserDetails(newUser));

        // Persist refresh token in database
        persistRefreshToken(new CustomUserDetails(newUser), refreshToken);
        loginRateLimitService.clearAttempts(request.getUserName());

        LoginResponse response = new LoginResponse();
        response.setMessage("Registration successful");
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        return response;
    }

    public LoginResponse handleRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank() || !jwtUtil.validateRefreshToken(refreshToken)) {
            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        // Extract user details from refresh token and generate new tokens
        String userId = jwtUtil.getUserIdFromRefreshToken(refreshToken);
        CustomUserDetails userDetails = userDetailsService.loadUserById(userId);

        // Generate new tokens
        String newAccessToken = jwtUtil.generateAccessToken(userDetails);
        String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);
        persistRefreshToken(userDetails, newRefreshToken);

        LoginResponse response = new LoginResponse();
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);
        response.setMessage("Token refreshed successfully");
        return response;
    }

    public String handleLogout(String userId) {
        user userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + userId));
        userEntity.setRefreshToken(null);
        userRepository.save(userEntity);
        return "Logout successful";
    }



    private void persistRefreshToken(CustomUserDetails userDetails, String refreshToken) {
        user userEntity = userRepository.findById(userDetails.getId())
            .orElseThrow(() -> new AppException(
                ErrorCode.USER_NOT_FOUND,
                "User not found with id: " + userDetails.getId()));
        userEntity.setRefreshToken(refreshToken);
        userRepository.save(userEntity);
    }

    private boolean exitsByUserName(String username) {
        return userRepository.existsByUserName(username);
    }
    private boolean exitsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    private boolean exitsByPhone(String phone) {
        return userRepository.existsByPhoneNumber(phone);
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Request body is required");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Username is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Password is required");
        }
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Request body is required");
        }
        if (request.getUserName() == null || request.getUserName().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Username is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Password is required");
        }
        if (request.getRepeatPassword() == null || request.getRepeatPassword().isBlank()) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Repeat password is required");
        }
    }

    private void migrateLegacyPlainPasswordIfNeeded(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            return;
        }

        userRepository.findByUserName(username).ifPresent(userEntity -> {
            String storedPassword = userEntity.getPasswordHash();
            if (isPlainTextPassword(storedPassword) && rawPassword.equals(storedPassword)) {
                userEntity.setPasswordHash(passwordEncoder.encode(rawPassword));
                userRepository.save(userEntity);
            }
        });
    }

    private boolean isPlainTextPassword(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        return !(passwordHash.startsWith("$2a$") || passwordHash.startsWith("$2b$") || passwordHash.startsWith("$2y$"));
    }
}
