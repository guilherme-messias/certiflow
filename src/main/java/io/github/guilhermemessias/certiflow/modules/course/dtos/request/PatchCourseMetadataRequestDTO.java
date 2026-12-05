package io.github.guilhermemessias.certiflow.modules.course.dtos.request;

import org.hibernate.validator.constraints.UUID;

public record PatchCourseMetadataRequestDTO(String name, String category, @UUID(message = "Instructor ID must be a valid UUID") String instructorId) {
}
