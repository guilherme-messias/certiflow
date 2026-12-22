package io.github.guilhermemessias.certiflow.modules.course.controllers;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.ToggleCourseActiveRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.dtos.response.*;
import io.github.guilhermemessias.certiflow.modules.course.services.*;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @Autowired
    private PatchCourseMetadata patchCourseMetadata;

    @Autowired
    private ToggleCourseActive toggleCourseActive;

    @Autowired
    private DeleteCourse deleteCourse;

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_INSTRUCTOR')")
    @SecurityRequirement(name = "bearer-key")
    @PostMapping
    public ResponseEntity<CreateNewCourseResponseDTO> createNewCourse(@Valid @RequestBody CreateNewCourseRequestDTO
                                                                                  createNewCourseRequestDTO) {
        CourseEntity course = createNewCourse.execute(createNewCourseRequestDTO);

        return ResponseEntity.created(URI.create("/cursos/" + course.getId())).body(new CreateNewCourseResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt()));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_INSTRUCTOR')")
    @SecurityRequirement(name = "bearer-key")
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
                                                                         @PageableDefault(sort = "name") Pageable pageable,
                                                                        @AuthenticationPrincipal UserEntity authenticatedUser) {
        Page<CourseEntity> courses = getAllCourses.execute(name, category, pageable, authenticatedUser);
        return ResponseEntity.ok().body(courses.map(course -> new GetAllCoursesResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt())));
    }

    @PreAuthorize("hasRole('ADMIN') or @courseSecurity.isOwner(#id.toString(), authentication)")
    @SecurityRequirement(name = "bearer-key")
    @PatchMapping("/{id}")
    public ResponseEntity<PatchCourseMetadataResponseDTO> patchCourseMetadata(@PathVariable UUID id,
                                                                              @Valid @RequestBody PatchCourseMetadataRequestDTO patchCourseMetadataRequestDTO) {
        CourseEntity course = patchCourseMetadata.execute(patchCourseMetadataRequestDTO, id);
        return ResponseEntity.ok(new PatchCourseMetadataResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt()));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @SecurityRequirement(name = "bearer-key")
    @PatchMapping("/{id}/active")
    public ResponseEntity<ToggleCourseActiveResponseDTO> toggleCourseActive(@PathVariable UUID id,
                                                                            @Valid @RequestBody ToggleCourseActiveRequestDTO toggleCourseActiveRequestDTO) {
        CourseEntity course = toggleCourseActive.execute(toggleCourseActiveRequestDTO, id);
        return ResponseEntity.ok(new ToggleCourseActiveResponseDTO(
                course.getId(), course.getName(), course.getCategory(), course.getInstructor().getId(),
                course.getInstructor().getName(), course.getInstructor().getEmail(), course.getCreatedAt(),
                course.getUpdatedAt()));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @SecurityRequirement(name = "bearer-key")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable UUID id) {
        deleteCourse.execute(id);
        return ResponseEntity.noContent().build();
    }
}
