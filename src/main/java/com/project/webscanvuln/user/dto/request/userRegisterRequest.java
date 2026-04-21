package com.project.webscanvuln.user.dto.request;

import lombok.*;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.webscanvuln.user.entity.*;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class userRegisterRequest {
    private String userName;
    private String email;
    private String password;
    private String repeatPasswordHash;
    private String fullName;
    private String phoneNumber;
    private String address;
    private userGender gender;
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth; 
}
