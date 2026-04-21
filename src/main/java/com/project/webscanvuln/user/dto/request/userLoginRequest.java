package com.project.webscanvuln.user.dto.request;

import lombok.*;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class userLoginRequest {
    private String userName;
    private String passwordHash;
}
