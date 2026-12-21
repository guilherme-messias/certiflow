package io.github.guilhermemessias.certiflow.modules.course.specifications;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class CourseSpecification implements Specification<CourseEntity> {
    private String name;
    private String category;
    private Boolean canAccessAllCourses;

    @Override
    public Predicate toPredicate(@NonNull Root<CourseEntity> root, @NonNull CriteriaQuery<?> query, @NonNull CriteriaBuilder criteriaBuilder) {
        Predicate predicate = criteriaBuilder.conjunction();

        if (!canAccessAllCourses) {
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.isTrue(root.get("active")));
        }

        if (name != null && !name.isBlank()) {
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("name"), "%" + name + "%"));
        }

        if (category != null && !category.isBlank()) {
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("category"), category));
        }

        return predicate;
    }
}
