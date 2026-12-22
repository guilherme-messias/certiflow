package io.github.guilhermemessias.certiflow.modules.enrollment.controllers;

import io.github.guilhermemessias.certiflow.exceptions.EnrollmentNotFoundException;
import io.github.guilhermemessias.certiflow.exceptions.ExceptionHandlerController;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.services.CreateNewEnrollment;
import io.github.guilhermemessias.certiflow.modules.enrollment.services.FindEnrollmentByID;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EnrollmentControllerTest {
    private final CreateNewEnrollment createNewEnrollment = mock(CreateNewEnrollment.class);
    private final FindEnrollmentByID findEnrollmentByID = mock(FindEnrollmentByID.class);
    private final UserEntity student = new UserEntity();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        EnrollmentController controller = new EnrollmentController();
        ReflectionTestUtils.setField(controller, "createNewEnrollment", createNewEnrollment);
        ReflectionTestUtils.setField(controller, "findEnrollmentByID", findEnrollmentByID);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ExceptionHandlerController())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        student.setId(UUID.randomUUID());
        student.setName("Student");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(student, null));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldCreateEnrollmentWithLocationThatCanBeFetched() throws Exception {
        CourseEntity course = new CourseEntity();
        course.setId(UUID.randomUUID());
        course.setName("Course");
        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setId(UUID.randomUUID());
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        when(createNewEnrollment.execute(course.getId(), student.getId())).thenReturn(enrollment);
        when(findEnrollmentByID.execute(enrollment.getId(), student.getId())).thenReturn(enrollment);
        String location = "/matriculas/" + enrollment.getId();

        mockMvc.perform(post("/cursos/{id}/matricular", course.getId()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", location));
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(enrollment.getId().toString()))
                .andExpect(jsonPath("$.studentId").value(student.getId().toString()))
                .andExpect(jsonPath("$.courseId").value(course.getId().toString()));
    }

    @Test
    void shouldReturn404WhenEnrollmentIsNotFoundForStudent() throws Exception {
        UUID id = UUID.randomUUID();
        when(findEnrollmentByID.execute(id, student.getId()))
                .thenThrow(new EnrollmentNotFoundException("Enrollment not found"));

        mockMvc.perform(get("/matriculas/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Enrollment Not Found"));
    }
}
