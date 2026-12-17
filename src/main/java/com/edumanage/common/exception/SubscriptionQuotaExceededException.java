package com.edumanage.common.exception;

import org.springframework.http.HttpStatus;

public class SubscriptionQuotaExceededException extends EduManageException {
    public SubscriptionQuotaExceededException(String message) {
        super(HttpStatus.CONFLICT, "USER_QUOTA_EXCEEDED", message);
    }
}
