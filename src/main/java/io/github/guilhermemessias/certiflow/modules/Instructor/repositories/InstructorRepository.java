package io.github.guilhermemessias.certiflow.modules.Instructor.repositories;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InstructorRepository extends JpaRepository<InstructorEntity, UUID> {
}
