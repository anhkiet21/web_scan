package com.project.webscanvuln.auth.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;

import com.project.webscanvuln.auth.service.AuthService;
import com.project.webscanvuln.common.config.exception.AppException;
import com.project.webscanvuln.common.config.exception.ErrorCode;
import com.project.webscanvuln.common.config.security.AuthenticatedUserResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;



import lombok.RequiredArgsConstructor;

import com.project.webscanvuln.auth.dto.request.*;
import com.project.webscanvuln.auth.dto.response.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse response = authService.handleLogin(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody @Valid RegisterRequest request) {
        LoginResponse response = authService.handleRegister(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/logout")
    public ResponseEntity<?> logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userid = authenticatedUserResolver.resolveUserId(authentication);
        if(userid == null || userid.isEmpty()) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "User is not authenticated");
        }
        String logoutMessage = authService.handleLogout(userid);
        return ResponseEntity.ok().body(logoutMessage);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request) {
        LoginResponse response = authService.handleRefreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }



}
