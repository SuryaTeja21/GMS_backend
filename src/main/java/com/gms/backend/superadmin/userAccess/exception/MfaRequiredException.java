package com.gms.backend.superadmin.userAccess.exception;

public class MfaRequiredException extends RuntimeException {
    public MfaRequiredException(String message) {
        super(message);
    }
}