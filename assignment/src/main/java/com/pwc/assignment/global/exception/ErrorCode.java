package com.pwc.assignment.global.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // ===== 400 =====
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "Invalid input value"),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "Invalid parameter"),

    USER_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "User already exists"),
    TAG_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Tag already exists"),

    // ===== 401 =====
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "Invalid JWT token"),

    // ===== 403 =====
    FORBIDDEN(HttpStatus.FORBIDDEN, "Access is denied"),

    // ===== 404 =====
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    TODO_NOT_FOUND(HttpStatus.NOT_FOUND, "Todo not found"),
    TAG_NOT_FOUND(HttpStatus.NOT_FOUND, "Tag not found"),

    // ===== 409 =====
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),

    // ===== 422 =====
    UNPROCESSABLE_ENTITY(HttpStatus.UNPROCESSABLE_ENTITY, "Unprocessable entity"),

    // ===== 500 =====
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
