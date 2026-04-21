package com.project.webscanvuln.common.config.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder   
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ErrorResponse {
    private int status;
    private String code;
    private String message;
    private LocalDateTime timestamp;
    private String path;
}
