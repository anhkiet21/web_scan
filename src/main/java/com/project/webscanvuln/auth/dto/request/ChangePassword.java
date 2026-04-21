package com.project.webscanvuln.auth.dto.request;

import lombok.*;

@Data
@NoArgsConstructor 
@AllArgsConstructor
@Getter
@Setter
public class ChangePassword {
    private String oldPassword;
    private String newPassword;
    private String repeatPassword;
}
