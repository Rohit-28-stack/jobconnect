package com.jobconnect.exeption;

public class ConflictException extends  RuntimeException{
    public ConflictException(String message) {
        super(message);
    }
}
