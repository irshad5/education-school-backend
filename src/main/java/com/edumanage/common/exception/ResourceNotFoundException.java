package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends EduManageException {
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }
}