package com.project.webscanvuln.common.config.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INTERNAL_ERROR("SYS-500", HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),
    BAD_REQUEST("REQ-400", HttpStatus.BAD_REQUEST, "Invalid request"),
    CONFLICT("REQ-409", HttpStatus.CONFLICT, "Resource conflict"),
    VALIDATION_ERROR("REQ-422", HttpStatus.UNPROCESSABLE_ENTITY, "Validation failed"),
    UNAUTHORIZED("AUTH-401", HttpStatus.UNAUTHORIZED, "Unauthorized"),
    INVALID_CREDENTIALS("AUTH-401-CRED", HttpStatus.UNAUTHORIZED, "Invalid username or password"),
    INVALID_REFRESH_TOKEN("AUTH-401-REFRESH", HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token"),
    FORBIDDEN("AUTH-403", HttpStatus.FORBIDDEN, "Access denied"),
    ACCOUNT_LOCKED("AUTH-423", HttpStatus.LOCKED, "Account is locked"),
    USER_NOT_FOUND("USR-404", HttpStatus.NOT_FOUND, "User not found");

    private final String code;
    private final HttpStatus httpStatus;
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus httpStatus, String defaultMessage) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
