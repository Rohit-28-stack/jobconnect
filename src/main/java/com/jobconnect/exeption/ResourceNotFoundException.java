package com.jobconnect.exeption;

public class ResourceNotFoundException extends RuntimeException {
    public  ResourceNotFoundException(String message){
        super(message);
    }
}
