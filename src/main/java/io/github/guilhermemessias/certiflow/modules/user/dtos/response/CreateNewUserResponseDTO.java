package io.github.guilhermemessias.certiflow.modules.user.dtos.response;

import io.github.guilhermemessias.certiflow.modules.user.enums.Provider;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateNewUserResponseDTO(UUID id, String name, String email, Role role, String totpSecret, boolean twoFactorEnabled, Provider provider, String providerId, LocalDateTime createdAt,
                                       LocalDateTime updatedAt) {
}
