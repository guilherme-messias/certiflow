package io.github.guilhermemessias.certiflow.modules.enrollment.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateNewEnrollmentResponseDTO(UUID id, UUID studentId, String studentName, UUID courseId,
                                             String courseName, LocalDateTime enrolledAt) {
}
