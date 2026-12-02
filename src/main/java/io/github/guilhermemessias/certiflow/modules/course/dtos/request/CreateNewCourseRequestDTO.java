package io.github.guilhermemessias.certiflow.modules.course.dtos.request;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.UUID;

public record CreateNewCourseRequestDTO(@NotBlank(message = "Name is required") String name,
                                        @NotBlank(message = "Category is required") String category,
                                        @NotBlank(message = "Instructor ID is required")
                                        @UUID(message = "Instructor ID must be a valid UUID") String instructorId) {
}
