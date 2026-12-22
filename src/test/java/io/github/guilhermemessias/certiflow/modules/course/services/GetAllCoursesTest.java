package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.course.specifications.CourseSpecification;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllCoursesTest {
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private GetAllCourses getAllCourses;

    @Test
    void shouldListCoursesWithoutFilters() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseEntity> courses = new PageImpl<>(List.of(new CourseEntity()), pageable, 1);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute(null, null, pageable, null));
        assertFilters(pageable, null, null, false);
    }

    @Test
    void shouldPassPaginationToRepository() {
        Pageable pageable = PageRequest.of(1, 2);
        Page<CourseEntity> courses = new PageImpl<>(List.of(new CourseEntity()), pageable, 3);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        Page<CourseEntity> result = getAllCourses.execute(null, null, pageable, null);

        assertSame(courses, result);
        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        verify(courseRepository).findAll(any(CourseSpecification.class), eq(pageable));
    }

    @Test
    void shouldPassSortingToRepository() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").descending());
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute(null, null, pageable, null));
        verify(courseRepository).findAll(any(CourseSpecification.class), eq(pageable));
    }

    @Test
    void shouldFilterCoursesByName() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute("Java", null, pageable, null));
        assertFilters(pageable, "Java", null, false);
    }

    @Test
    void shouldFilterCoursesByCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute(null, "Programming", pageable, null));
        assertFilters(pageable, null, "Programming", false);
    }

    @Test
    void shouldFilterCoursesByNameAndCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute("Java", "Programming", pageable, null));
        assertFilters(pageable, "Java", "Programming", false);
    }

    @Test
    void shouldOnlyShowActiveCoursesToStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        UserEntity student = new UserEntity();
        student.setRole(Role.ROLE_STUDENT);
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute(null, null, pageable, student));
        assertFilters(pageable, null, null, false);
    }

    @Test
    void shouldShowInactiveCoursesToInstructors() {
        Pageable pageable = PageRequest.of(0, 10);
        UserEntity instructor = new UserEntity();
        instructor.setRole(Role.ROLE_INSTRUCTOR);
        Page<CourseEntity> courses = Page.empty(pageable);
        when(courseRepository.findAll(any(CourseSpecification.class), eq(pageable))).thenReturn(courses);

        assertSame(courses, getAllCourses.execute(null, null, pageable, instructor));
        assertFilters(pageable, null, null, true);
    }

    private void assertFilters(Pageable pageable, String name, String category, boolean canAccessAllCourses) {
        ArgumentCaptor<CourseSpecification> specification = ArgumentCaptor.forClass(CourseSpecification.class);
        verify(courseRepository).findAll(specification.capture(), eq(pageable));

        @SuppressWarnings("unchecked")
        Root<CourseEntity> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Predicate current = mock(Predicate.class);
        when(builder.conjunction()).thenReturn(current);

        if (!canAccessAllCourses) {
            @SuppressWarnings("unchecked")
            Path<Boolean> activePath = mock(Path.class);
            Predicate activePredicate = mock(Predicate.class);
            Predicate combined = mock(Predicate.class);
            when(root.<Boolean>get("active")).thenReturn(activePath);
            when(builder.isTrue(activePath)).thenReturn(activePredicate);
            when(builder.and(current, activePredicate)).thenReturn(combined);
            current = combined;
        }

        if (name != null) {
            @SuppressWarnings("unchecked")
            Path<String> namePath = mock(Path.class);
            Predicate namePredicate = mock(Predicate.class);
            Predicate combined = mock(Predicate.class);
            when(root.<String>get("name")).thenReturn(namePath);
            when(builder.like(namePath, "%" + name + "%")).thenReturn(namePredicate);
            when(builder.and(current, namePredicate)).thenReturn(combined);
            current = combined;
        }

        if (category != null) {
            @SuppressWarnings("unchecked")
            Path<String> categoryPath = mock(Path.class);
            Predicate categoryPredicate = mock(Predicate.class);
            Predicate combined = mock(Predicate.class);
            when(root.<String>get("category")).thenReturn(categoryPath);
            when(builder.equal(categoryPath, category)).thenReturn(categoryPredicate);
            when(builder.and(current, categoryPredicate)).thenReturn(combined);
            current = combined;
        }

        assertSame(current, specification.getValue().toPredicate(root, query, builder));
        verify(builder).conjunction();
        if (!canAccessAllCourses) {
            verify(root).get("active");
        }
        if (name != null) {
            verify(root).get("name");
        }
        if (category != null) {
            verify(root).get("category");
        }
        verifyNoMoreInteractions(root);
    }
}
