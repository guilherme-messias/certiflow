package io.github.guilhermemessias.certiflow.modules.course.dtos.request;

import jakarta.validation.constraints.NotNull;

public record ToggleCourseActiveRequestDTO(@NotNull(message = "isActive field cannot be null") Boolean isActive) {
}
