package io.github.guilhermemessias.certiflow.modules.Instructor.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.InstructorNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class FindInstructorByID {
    @Autowired
    private InstructorRepository instructorRepository;

    public InstructorEntity execute(UUID id) {
        log.debug("Finding instructor by ID: {}", id);

        return instructorRepository.findById(id)
                .orElseThrow(() -> {
                    log.debug("Instructor with ID: {} not found", id);
                    return new InstructorNotFoundException("Instructor not found");
                });
    }
}
