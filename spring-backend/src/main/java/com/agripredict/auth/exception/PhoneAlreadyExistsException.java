package com.agripredict.auth.exception;

public class PhoneAlreadyExistsException extends RuntimeException {
    public PhoneAlreadyExistsException() { super("Phone number is already registered"); }
}
