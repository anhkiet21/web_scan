package com.project.webscanvuln.user.dto.response;

import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class userUpdateResponse {
    private String id;
    private String message;
}
