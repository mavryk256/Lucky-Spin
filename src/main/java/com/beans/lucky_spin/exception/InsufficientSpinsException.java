package com.beans.lucky_spin.exception;

import org.springframework.http.HttpStatus;

public class InsufficientSpinsException extends BaseException{

    public InsufficientSpinsException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
