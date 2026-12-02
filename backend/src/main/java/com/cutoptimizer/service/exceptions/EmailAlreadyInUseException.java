package com.cutoptimizer.service.exceptions;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String message){
        super(message);
    }

}
