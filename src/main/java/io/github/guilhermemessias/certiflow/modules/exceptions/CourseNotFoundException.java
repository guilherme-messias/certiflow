package io.github.guilhermemessias.certiflow.modules.exceptions;

public class CourseNotFoundException extends IllegalArgumentException{
    public CourseNotFoundException(String message) {
        super(message);
    }
}
