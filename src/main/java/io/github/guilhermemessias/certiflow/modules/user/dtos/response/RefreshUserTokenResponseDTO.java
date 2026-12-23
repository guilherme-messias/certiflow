package io.github.guilhermemessias.certiflow.modules.user.dtos.response;

public record RefreshUserTokenResponseDTO(String accessToken, String tokenType, Long expiresIn, String refreshToken) {
}
