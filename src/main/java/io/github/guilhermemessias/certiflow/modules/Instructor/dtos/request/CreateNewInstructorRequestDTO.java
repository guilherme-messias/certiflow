package io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateNewInstructorRequestDTO(@NotBlank(message = "Name is required") String name,
                                            @NotBlank(message = "Email is required")
                                            @Email(message = "Email should be valid") String email) {
}
