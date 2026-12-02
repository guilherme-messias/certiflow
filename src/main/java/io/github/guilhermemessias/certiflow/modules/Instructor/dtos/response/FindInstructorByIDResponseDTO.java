package io.github.guilhermemessias.certiflow.modules.Instructor.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record FindInstructorByIDResponseDTO(UUID id, String name, String email, LocalDateTime createdAt,
                                            LocalDateTime updatedAt) {
}
