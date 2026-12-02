package io.github.guilhermemessias.certiflow.modules.exceptions;

public class InstructorNotFoundException extends IllegalArgumentException{
    public InstructorNotFoundException(String message) {
        super(message);
    }
}
