package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public abstract class EduManageException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    protected EduManageException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}