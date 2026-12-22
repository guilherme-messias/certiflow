package io.github.guilhermemessias.certiflow.exceptions;

public class AlreadyEnrolledException extends IllegalArgumentException{
    public AlreadyEnrolledException(String message) {
        super(message);
    }
}
