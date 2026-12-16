package io.github.guilhermemessias.certiflow.exceptions;

public class UserAlreadyExistsException extends IllegalArgumentException{
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
