package io.github.guilhermemessias.certiflow.modules.course.controllers;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.response.CreateNewCourseResponseDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.response.FindCourseByIDResponseDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.response.GetAllCoursesResponseDTO;
import io.github.guilhermemessias.certiflow.modules.course.services.CreateNewCourse;
import io.github.guilhermemessias.certiflow.modules.course.services.FindCourseByID;
import io.github.guilhermemessias.certiflow.modules.course.services.GetAllCourses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/cursos")
public class CourseController {
    @Autowired
    private CreateNewCourse createNewCourse;

    @Autowired
    private FindCourseByID findCourseByID;

    @Autowired
    private GetAllCourses getAllCourses;

    @PostMapping
    public ResponseEntity<CreateNewCourseResponseDTO> createNewCourse(@Valid @RequestBody CreateNewCourseRequestDTO
                                                                                  createNewCourseRequestDTO) {
        CourseEntity course = createNewCourse.execute(createNewCourseRequestDTO);

        return ResponseEntity.created(URI.create("/cursos/" + course.getId())).body(new CreateNewCourseResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindCourseByIDResponseDTO> findCourseByID(@PathVariable UUID id) {
        CourseEntity course = findCourseByID.execute(id);

        return ResponseEntity.ok(new FindCourseByIDResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt()));
    }

    @GetMapping()
    public ResponseEntity<Page<GetAllCoursesResponseDTO>> getAllCourses(@RequestParam(required = false) String name,
                                                                         @RequestParam(required = false) String category,
                                                                         @PageableDefault(page=0, sort = "name") Pageable pageable) {
        Page<CourseEntity> courses = getAllCourses.execute(name, category, pageable);
        return ResponseEntity.ok().body(courses.map(course -> new GetAllCoursesResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt())));
    }
}
