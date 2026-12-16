package io.github.guilhermemessias.certiflow.exceptions;

public class InstructorNotFoundException extends IllegalArgumentException{
    public InstructorNotFoundException(String message) {
        super(message);
    }
}
