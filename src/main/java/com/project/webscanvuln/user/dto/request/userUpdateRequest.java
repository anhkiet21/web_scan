package com.project.webscanvuln.user.dto.request;

import lombok.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.webscanvuln.user.entity.userGender;
import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class userUpdateRequest {
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
    private String fullName;

    @Pattern(regexp = "^(\\+84|0)\\d{9}$", message = "Phone number is invalid")
    private String phoneNumber;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Pattern(regexp = "^(https?://).+$", message = "Avatar URL must start with http:// or https://")
    @Size(max = 500, message = "Avatar URL must not exceed 500 characters")
    private String avatarUrl;

    private userGender gender;

    @Past(message = "Date of birth must be in the past")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;

    @Email(message = "Email format is invalid")
    @Size(min = 1, max = 100, message = "Email must be between 1 and 100 characters")
    private String email;
}
