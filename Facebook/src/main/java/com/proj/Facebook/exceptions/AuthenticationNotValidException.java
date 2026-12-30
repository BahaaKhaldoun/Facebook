package com.proj.Facebook.exceptions;

public class AuthenticationNotValidException extends RuntimeException {

    public AuthenticationNotValidException(String message) {
        super(message);
    }
}
