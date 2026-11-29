package com.tirth.TaskManagementBackendApp.exceptions;

public class PasswordMissMatchException extends RuntimeException {
    public PasswordMissMatchException(String message) {
        super(message);
    }
}
