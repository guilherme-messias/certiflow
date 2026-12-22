package io.github.guilhermemessias.certiflow.modules.Instructor.controllers;

import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request.PromoteUserToInstructorRequestDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.response.PromoteUserToInstructorResponseDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.services.PromoteUserToInstructor;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/instrutores")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@SecurityRequirement(name = "bearer-key")
public class InstructorController {
    @Autowired
    private PromoteUserToInstructor promoteUserToInstructor;

    @PostMapping("/promover")
    public PromoteUserToInstructorResponseDTO promoteUserToInstructor(@Valid @RequestBody PromoteUserToInstructorRequestDTO promoteUserToInstructorRequestDTO) {
        UserEntity user = promoteUserToInstructor.execute(promoteUserToInstructorRequestDTO);
        return new PromoteUserToInstructorResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}
