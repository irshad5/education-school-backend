package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends EduManageException {
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, "DUPLICATE_RESOURCE", message);
    }
}
