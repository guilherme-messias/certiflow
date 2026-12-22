package io.github.guilhermemessias.certiflow.modules.enrollment.controllers;

import io.github.guilhermemessias.certiflow.modules.enrollment.dtos.response.CreateNewEnrollmentResponseDTO;
import io.github.guilhermemessias.certiflow.modules.enrollment.dtos.response.FindEnrollmentByIDResponseDTO;
import io.github.guilhermemessias.certiflow.modules.enrollment.services.CreateNewEnrollment;
import io.github.guilhermemessias.certiflow.modules.enrollment.services.FindEnrollmentByID;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping
public class EnrollmentController {
    @Autowired
    private CreateNewEnrollment createNewEnrollment;

    @Autowired
    private FindEnrollmentByID findEnrollmentByID;

    @PreAuthorize("hasRole('ROLE_STUDENT')")
    @SecurityRequirement(name = "bearer-key")
    @PostMapping("/cursos/{id}/matricular")
    public ResponseEntity<CreateNewEnrollmentResponseDTO> createNewEnrollment(@PathVariable UUID id,
                                                                              @AuthenticationPrincipal UserEntity authenticatedUser) {
        var enrollment = createNewEnrollment.execute(id, authenticatedUser.getId());
        return ResponseEntity.created(URI.create("/matriculas/" + enrollment.getId())).body(new CreateNewEnrollmentResponseDTO(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getName(),
                enrollment.getEnrolledAt()
        ));
    }

    @PreAuthorize("hasRole('ROLE_STUDENT')")
    @SecurityRequirement(name = "bearer-key")
    @GetMapping("/matriculas/{id}")
    public ResponseEntity<FindEnrollmentByIDResponseDTO> findEnrollmentByID(@PathVariable UUID id,
                                                                            @AuthenticationPrincipal UserEntity authenticatedUser) {
        var enrollment = findEnrollmentByID.execute(id, authenticatedUser.getId());
        return ResponseEntity.ok(new FindEnrollmentByIDResponseDTO(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getName(),
                enrollment.getEnrolledAt()
        ));
    }

}
