package io.github.guilhermemessias.certiflow.modules.enrollment.repositories;

import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, UUID> {
    EnrollmentEntity findByStudentIdAndCourseId(UUID studentId, UUID courseId);

    @EntityGraph(attributePaths = {"student", "course"})
    Optional<EnrollmentEntity> findByIdAndStudentId(UUID id, UUID studentId);
}
