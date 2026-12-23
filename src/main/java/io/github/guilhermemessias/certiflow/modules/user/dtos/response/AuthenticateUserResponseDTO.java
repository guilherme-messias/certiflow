package io.github.guilhermemessias.certiflow.modules.user.dtos.response;

public record AuthenticateUserResponseDTO(String accessToken, String tokenType, Long expiresIn, String refreshToken) {
}
