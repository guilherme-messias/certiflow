package io.github.guilhermemessias.certiflow.modules.Instructor.dtos.response;

import io.github.guilhermemessias.certiflow.modules.user.enums.Provider;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record PromoteUserToInstructorResponseDTO(UUID id, String name, String email, Role role, LocalDateTime createdAt,
                                                 LocalDateTime updatedAt) {
}
