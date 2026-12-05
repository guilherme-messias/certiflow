package io.github.guilhermemessias.certiflow.modules.course.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record ToggleCourseActiveResponseDTO(UUID id, String name, String category, UUID instructorId,
                                            String instructorName, String instructorEmail, LocalDateTime createdAt,
                                            LocalDateTime updatedAt) {
}
