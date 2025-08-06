package com.comunus.salesCore.model;

public class OtpIdNotFoundException extends RuntimeException {
    public OtpIdNotFoundException(String message) {
        super(message);
    }
}