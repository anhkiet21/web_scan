package com.project.webscanvuln.user.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.io.Serial;
import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.webscanvuln.user.entity.userGender;
import com.project.webscanvuln.user.entity.userStatus;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class userResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String userName;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String address;
    private String avatarUrl;
    private userGender gender;
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;
    private userStatus status;
    private boolean isActive;
    private boolean emailVerified;
    private boolean phoneVerified;


}
