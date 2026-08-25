package com.fabhr.compliancechecker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PayrollBusinessException extends RuntimeException {
    public PayrollBusinessException(String message) {
        super(message);
    }
}
