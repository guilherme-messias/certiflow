package io.github.guilhermemessias.certiflow.modules.course.controllers;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.services.CreateNewCourse;
import io.github.guilhermemessias.certiflow.modules.course.services.DeleteCourse;
import io.github.guilhermemessias.certiflow.modules.course.services.FindCourseByID;
import io.github.guilhermemessias.certiflow.modules.course.services.GetAllCourses;
import io.github.guilhermemessias.certiflow.modules.course.services.PatchCourseMetadata;
import io.github.guilhermemessias.certiflow.modules.course.services.ToggleCourseActive;
import io.github.guilhermemessias.certiflow.exceptions.InstructorNotFoundException;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@AutoConfigureMockMvc(addFilters = false)
class CourseControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateNewCourse createNewCourse;

    @MockitoBean
    private FindCourseByID findCourseByID;

    @MockitoBean
    private GetAllCourses getAllCourses;

    @MockitoBean
    private PatchCourseMetadata patchCourseMetadata;

    @MockitoBean
    private ToggleCourseActive toggleCourseActive;

    @MockitoBean
    private DeleteCourse deleteCourse;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void shouldCreateCourseWhenTheDataIsCorrect() throws Exception {
        UserEntity instructor = new UserEntity();
        instructor.setId(UUID.randomUUID());
        instructor.setName("Instructor");
        instructor.setEmail("instructor@example.com");
        instructor.setRole(Role.ROLE_INSTRUCTOR);

        CourseEntity course = new CourseEntity();
        course.setId(UUID.randomUUID());
        course.setInstructor(instructor);

        String request = "{\"name\":\"Java\",\"category\":\"Programming\",\"instructorId\":\"" + instructor.getId() + "\"}";

        when(createNewCourse.execute(any())).thenReturn(course);

        mockMvc.perform(post("/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/cursos/" + course.getId()))
                .andExpect(jsonPath("$.instructorId").value(instructor.getId().toString()));
    }

    @Test
    void shouldReturn400WhenTheNameFieldIsNotFilledIn() throws Exception {
        String request = "{\"name\":\"\",\"category\":\"Programming\",\"instructorId\":\"00000000-0000-0000-0000-000000000000\"}";

        mockMvc.perform(post("/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name is required"));
    }


    @Test
    void shouldReturn404WhenInstructorDoesNotExist() throws Exception {
        String request = "{\"name\":\"Java\",\"category\":\"Programming\",\"instructorId\":\"00000000-0000-0000-0000-000000000000\"}";
        when(createNewCourse.execute(any())).thenThrow(new InstructorNotFoundException("Instructor not found"));

        mockMvc.perform(post("/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Instructor Not Found"))
                .andExpect(jsonPath("$.detail").value("Instructor not found"));
    }
}