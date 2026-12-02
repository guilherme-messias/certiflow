package io.github.guilhermemessias.certiflow.modules.Instructor.controllers;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request.CreateNewInstructorRequestDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.response.CreateNewInstructorResponseDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.response.FindInstructorByIDResponseDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.services.CreateNewInstructor;
import io.github.guilhermemessias.certiflow.modules.Instructor.services.FindInstructorByID;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/instrutores")
public class InstructorController {
    @Autowired
    private CreateNewInstructor createNewInstructor;

    @Autowired
    private FindInstructorByID findInstructorByID;

    @PostMapping
    public ResponseEntity<CreateNewInstructorResponseDTO> createNewInstructor(@Valid @RequestBody CreateNewInstructorRequestDTO
                                                                                      createNewInstructorRequestDTO) {
        InstructorEntity instructor = createNewInstructor.execute(createNewInstructorRequestDTO);

        return ResponseEntity.created(URI.create("/instrutores/" + instructor.getId())).body(new CreateNewInstructorResponseDTO(
                instructor.getId(), instructor.getName(), instructor.getEmail(), instructor.getCreatedAt(),
                instructor.getUpdatedAt()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindInstructorByIDResponseDTO> findInstructorById(@PathVariable UUID id) {
        InstructorEntity instructor = findInstructorByID.execute(id);

        return ResponseEntity.ok(new FindInstructorByIDResponseDTO(
                instructor.getId(), instructor.getName(), instructor.getEmail(), instructor.getCreatedAt(),
                instructor.getUpdatedAt()));
    }
}
