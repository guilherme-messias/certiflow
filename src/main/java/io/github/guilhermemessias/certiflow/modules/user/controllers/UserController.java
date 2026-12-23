package io.github.guilhermemessias.certiflow.modules.user.controllers;

import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.AuthenticateUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.CreateNewUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.RefreshUserTokenRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.AuthenticateUserResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.CreateNewUserResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.RefreshUserTokenResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.services.AuthenticateUser;
import io.github.guilhermemessias.certiflow.modules.user.services.CreateNewUser;
import io.github.guilhermemessias.certiflow.modules.user.services.RefreshUserToken;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    private AuthenticateUser authenticateUser;

    @Autowired
    private RefreshUserToken refreshUserToken;

    @Autowired
    private CreateNewUser createNewUser;

    @PostMapping("/register")
    public CreateNewUserResponseDTO createNewUser(@Valid @RequestBody CreateNewUserRequestDTO createNewUserRequestDTO) {
        UserEntity user = createNewUser.execute(createNewUserRequestDTO);
        return new CreateNewUserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getTotpSecret(), user.isTwoFactorEnabled(), user.getProvider(), user.getProviderId(),
                user.getCreatedAt(), user.getUpdatedAt());
    }

    @PostMapping("/login")
    public AuthenticateUserResponseDTO login(@Valid @RequestBody AuthenticateUserRequestDTO authenticateUserRequestDTO) {
        return authenticateUser.execute(authenticateUserRequestDTO);
    }

    @PostMapping("/refresh")
    public RefreshUserTokenResponseDTO refreshToken(@Valid @RequestBody RefreshUserTokenRequestDTO refreshUserTokenRequestDTO) {
        return refreshUserToken.execute(refreshUserTokenRequestDTO);
    }
}
