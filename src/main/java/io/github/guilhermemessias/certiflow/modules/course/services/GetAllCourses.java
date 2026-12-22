package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.course.specifications.CourseSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;

@Service
public class GetAllCourses {
    @Autowired
    private CourseRepository courseRepository;

    @EntityGraph(attributePaths = {"instructor"})
    public Page<CourseEntity> execute(String name, String category, Pageable pageable) {
        // metodo recupera user e confirma role dele
        // com base na role, ele filtra os cursos que o user pode ver

        Boolean canAccessAllCourses = true; // Simulação de verificação de permissão do usuário

        CourseSpecification specification = new CourseSpecification(name, category, canAccessAllCourses);
        return courseRepository.findAll(specification, pageable);
    }
}
