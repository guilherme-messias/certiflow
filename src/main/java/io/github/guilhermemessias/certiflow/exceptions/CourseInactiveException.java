package io.github.guilhermemessias.certiflow.exceptions;

public class CourseInactiveException extends IllegalArgumentException{
    public CourseInactiveException(String message) {
        super(message);
    }
}
