package io.github.guilhermemessias.certiflow.exceptions;

public class CourseNotFoundException extends IllegalArgumentException{
    public CourseNotFoundException(String message) {
        super(message);
    }
}
