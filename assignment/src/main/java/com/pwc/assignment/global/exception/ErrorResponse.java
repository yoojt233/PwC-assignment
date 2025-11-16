package com.pwc.assignment.global.exception;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class ErrorResponse {
    private int status;
    private String error;
    private String message;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    public static ErrorResponse of(ErrorCode code) {
        ErrorResponse res = new ErrorResponse();

        res.status = code.getStatus().value();
        res.error = code.getStatus().name();
        res.message = code.getMessage();
        res.timestamp = LocalDateTime.now();

        return res;
    }

    public static ErrorResponse of(ErrorCode code, String message) {
        ErrorResponse res = new ErrorResponse();

        res.status = code.getStatus().value();
        res.error = code.getStatus().name();
        res.message = message;
        res.timestamp = LocalDateTime.now();

        return res;
    }
}
