package io.github.guilhermemessias.certiflow.exceptions;

public class EnrollmentNotFoundException extends IllegalArgumentException {
    public EnrollmentNotFoundException(String message) {
        super(message);
    }
}
