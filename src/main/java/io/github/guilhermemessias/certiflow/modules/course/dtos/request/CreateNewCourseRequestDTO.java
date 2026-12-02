package io.github.guilhermemessias.certiflow.modules.course.dtos.request;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateNewCourseRequestDTO(@NotBlank(message = "Name is required") String name,
                                        @NotBlank(message = "Category is required") String category,
                                        @NotBlank(message = "Instructor ID is required") UUID instructorId) {
}
