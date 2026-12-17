package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public class AccessDeniedDomainException extends EduManageException {
    public AccessDeniedDomainException(String message) {
        super(HttpStatus.FORBIDDEN, "ACCESS_DENIED", message);
    }
}
