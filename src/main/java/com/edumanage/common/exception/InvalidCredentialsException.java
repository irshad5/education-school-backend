package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends EduManageException {
    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password");
    }
}

