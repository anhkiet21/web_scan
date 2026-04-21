package com.project.webscanvuln.user.entity;

import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import jakarta.persistence.GenerationType;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.EnumType;



@Builder
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class user {
    //dinh danh
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "user_name", nullable = false, unique = true)
    private String userName;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    //thong tin ca nhan
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone_number", unique = true, nullable = false)
    private String phoneNumber;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false,columnDefinition = "VARCHAR(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'))")
    @Builder.Default
    private userGender gender= userGender.OTHER;

    @Column(name = "date_of_birth")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;

    //status va role
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false,columnDefinition = "VARCHAR(20) CHECK (status IN ('ACTIVE', 'INACTIVE', 'BANNED'))")
    @Builder.Default
    private userStatus status= userStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false,columnDefinition = "VARCHAR(20) CHECK (role IN ('USER', 'ADMIN'))")
    @Builder.Default
    private userRole role = userRole.USER;

    @Column(name = "is_email_verified", nullable = false)
    private boolean isEmailVerified;

    @Column(name = "is_phone_verified", nullable = false)
    private boolean isPhoneVerified;
    
    //thoi gian
    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    //
    @Column(name = "refresh_token")
    private String refreshToken;

}