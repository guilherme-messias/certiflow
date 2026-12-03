package io.github.guilhermemessias.certiflow.modules.course.controllers;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.services.CreateNewCourse;
import io.github.guilhermemessias.certiflow.modules.course.services.FindCourseByID;
import io.github.guilhermemessias.certiflow.modules.exceptions.InstructorNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
class CourseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateNewCourse createNewCourse;

    @MockitoBean
    private FindCourseByID findCourseByID;

    @MockitoBean
    private InstructorRepository instructorRepository;

    @Test
    void shouldCreateCourseWhenTheDataIsCorrect() throws Exception {
        InstructorEntity instructor = new InstructorEntity();
        instructor.setId(UUID.randomUUID());

        CourseEntity course = new CourseEntity();
        course.setId(UUID.randomUUID());
        course.setInstructor(instructor);

        String request = "{\"name\":\"Java\",\"category\":\"Programming\",\"instructorId\":\"" + instructor.getId() + "\"}";

        when(instructorRepository.findById(any())).thenReturn(Optional.of(instructor));
        when(createNewCourse.execute(any())).thenReturn(course);

        mockMvc.perform(post("/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(result -> result.getResponse().getHeader("Location").equals("/cursos/" + course.getId()));
    }

    @Test
    void shouldReturn400WhenTheNameFieldIsNotFilledIn() throws Exception {
        String request = "{\"name\":\"\",\"category\":\"Programming\",\"instructorId\":\"00000000-0000-0000-0000-000000000000\"}";

        mockMvc.perform(post("/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(result -> result.getResolvedException().getMessage().equals("(\"Name is required\")"));
    }


    @Test
    void shouldReturn404WhenInstructorDoesNotExist() throws Exception {
        String request = "{\"name\":\"Java\",\"category\":\"Programming\",\"instructorId\":\"00000000-0000-0000-0000-000000000000\"}";
        when(createNewCourse.execute(any())).thenThrow(new InstructorNotFoundException("(\"Instructor not found\")"));

        mockMvc.perform(post("/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResolvedException().getMessage().equals("(\"Instructor not found\")"));
    }
}