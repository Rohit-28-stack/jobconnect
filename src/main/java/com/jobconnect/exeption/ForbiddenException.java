package com.jobconnect.exeption;

public class ForbiddenException  extends RuntimeException{
    public  ForbiddenException (String message){
        super(message);
    }
}
