package io.github.guilhermemessias.certiflow.exceptions;

public class UserNotFoundException extends IllegalArgumentException{
    public UserNotFoundException(String message) {
        super(message);
    }
}
