package io.github.guilhermemessias.certiflow.modules.Instructor.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request.CreateNewInstructorRequestDTO;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateNewInstructor {
    @Autowired
    private InstructorRepository instructorRepository;

    public InstructorEntity execute(CreateNewInstructorRequestDTO newInstructor) {
        log.debug("Creating a new instructor");

        InstructorEntity instructor = new InstructorEntity();
        instructor.setName(newInstructor.name());
        instructor.setEmail(newInstructor.email());

        log.debug("Instructor created successfully");

        return instructorRepository.save(instructor);
    }

}
