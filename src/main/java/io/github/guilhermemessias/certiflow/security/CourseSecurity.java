package io.github.guilhermemessias.certiflow.security;

import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CourseSecurity {

    @Autowired
    private CourseRepository courseRepository;

    public boolean isOwner(String courseId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || courseId == null) {
            return false;
        }

        CourseEntity course = courseRepository.findById(UUID.fromString(courseId))
                .orElseThrow(() -> new CourseNotFoundException("Course not found"));

        UUID userId = getUserIdFromAuthentication(authentication);


        return course.getInstructor().getId().equals(userId);
    }

    private UUID getUserIdFromAuthentication(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserEntity user) {
            return user.getId();
        }

        throw new AuthenticationException("Principal is not of type UserEntity") {};
    }
}
