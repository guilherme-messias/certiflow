package io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request;

import org.hibernate.validator.constraints.UUID;

public record PromoteUserToInstructorRequestDTO(@UUID(message = "User ID must be a valid UUID") String userId) {
}
