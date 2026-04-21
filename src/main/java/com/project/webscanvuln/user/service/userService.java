package com.project.webscanvuln.user.service;

import org.springframework.stereotype.Service;
import com.project.webscanvuln.common.config.exception.AppException;
import com.project.webscanvuln.common.config.exception.ErrorCode;
import com.project.webscanvuln.user.dto.request.userUpdateRequest;
import com.project.webscanvuln.user.dto.response.userResponse;
import com.project.webscanvuln.user.dto.response.userUpdateResponse;
import com.project.webscanvuln.user.entity.user;
import com.project.webscanvuln.user.mapper.userMapper;
import com.project.webscanvuln.user.repository.userRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

@Service
public class userService {
    private final userRepository userRepository;
    private final userMapper userMapper;

    @Autowired
    public userService(userRepository userRepository, userMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }
    
    @Cacheable(value = "profile", key = "#userId", sync = true)
    public userResponse handleGetProfile(String userId) {
        user userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + userId));
        return userMapper.toResponse(userEntity);
    }

    @CacheEvict(value = "profile", key = "#userId")
    public userUpdateResponse handleUpdateProfile(String userId, userUpdateRequest request) {
        if (request == null || isEmptyUpdateRequest(request)) {
            throw new AppException(ErrorCode.BAD_REQUEST, "At least one field is required for update");
        }

        user userEntity = userRepository.findById(userId)
            .orElseThrow(() -> new AppException(
                ErrorCode.USER_NOT_FOUND,
                "User not found with id: " + userId));

        userMapper.updateEntityFromRequest(request, userEntity);

        // Save updated user
        userRepository.save(userEntity);

        return new userUpdateResponse(userId, "Profile updated successfully");
    }

    private boolean isEmptyUpdateRequest(userUpdateRequest request) {
        return request.getFullName() == null
                && request.getPhoneNumber() == null
                && request.getAddress() == null
                && request.getAvatarUrl() == null
                && request.getGender() == null
                && request.getDateOfBirth() == null
                && request.getEmail() == null;
    }
}
