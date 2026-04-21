package com.project.webscanvuln.user.controller;

import org.springframework.web.bind.annotation.RestController;
import com.project.webscanvuln.user.dto.request.userUpdateRequest;
import com.project.webscanvuln.user.dto.response.userUpdateResponse;
import com.project.webscanvuln.user.dto.response.userResponse;
import com.project.webscanvuln.user.service.userService;
import com.project.webscanvuln.common.config.exception.AppException;
import com.project.webscanvuln.common.config.exception.ErrorCode;
import com.project.webscanvuln.common.config.security.AuthenticatedUserResolver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class userController {
    private final userService userService;
    private final AuthenticatedUserResolver authenticatedUserResolver;

    @Autowired
    public userController(userService userService, AuthenticatedUserResolver authenticatedUserResolver) {
        this.userService = userService;
        this.authenticatedUserResolver = authenticatedUserResolver;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authenticatedUserResolver.resolveUserId(authentication);
        if (authentication == null || userId == null || authentication.getAuthorities().isEmpty()) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn cần đăng nhập để thực hiện chức năng này");
        }

        userResponse response = userService.handleGetProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody @Valid userUpdateRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authenticatedUserResolver.resolveUserId(authentication);
        if (authentication == null || userId == null || authentication.getAuthorities().isEmpty()) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn cần đăng nhập để thực hiện chức năng này");
        }

        userUpdateResponse response = userService.handleUpdateProfile(userId, request);
        return ResponseEntity.ok(response);
    }
}
