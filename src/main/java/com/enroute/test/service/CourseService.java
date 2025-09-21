package com.enroute.test.service;

import com.enroute.test.dto.CourseDTO;
import com.enroute.test.enums.CourseStatus;
import com.enroute.test.exception.DuplicateResourceException;
import com.enroute.test.exception.ResourceNotFoundException;
import com.enroute.test.model.Course;
import com.enroute.test.repository.CourseRepository;
import com.enroute.test.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ModelMapper modelMapper;

    public CourseDTO createCourse(CourseDTO courseDTO) throws DuplicateResourceException {
        if (courseRepository.existsByCourseCode(courseDTO.getCourseCode())) {
            throw new DuplicateResourceException("Course code already exists: " + courseDTO.getCourseCode());
        }

        Course course = modelMapper.map(courseDTO, Course.class);
        course.setStatus(CourseStatus.OPEN);
        course.setCurrentEnrollment(0);

        if (courseDTO.getPrerequisiteIds() != null && !courseDTO.getPrerequisiteIds().isEmpty()) {
            Set<Course> prerequisites = new HashSet<>();
            for (Long prereqId : courseDTO.getPrerequisiteIds()) {
                Course prerequisite = courseRepository.findById(prereqId)
                        .orElseThrow(() -> new ResourceNotFoundException("Prerequisite course not found: " + prereqId));
                prerequisites.add(prerequisite);
            }
            course.setPrerequisites(prerequisites);
        }

        Course savedCourse = courseRepository.save(course);
        return convertToDTO(savedCourse);
    }

    @Transactional(readOnly = true)
    public CourseDTO getCourse(String code) {
        Course course = courseRepository.findByCourseCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + code));
        return convertToDTO(course);
    }

    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public CourseDTO updateCourse(Long id, CourseDTO courseDTO) throws DuplicateResourceException {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        course.setCourseCode(courseDTO.getCourseCode());
        course.setCourseName(courseDTO.getCourseName());
        course.setDescription(courseDTO.getDescription());
        course.setCredits(courseDTO.getCredits());
        course.setCapacity(courseDTO.getCapacity());
        course.setInstructorName(courseDTO.getInstructorName());
        course.setDepartment(courseDTO.getDepartment());
        course.setSemester(courseDTO.getSemester());
        course.setYear(courseDTO.getYear());

        if (courseDTO.getStatus() != null) {
            course.setStatus(CourseStatus.valueOf(courseDTO.getStatus()));
        }

        if (courseDTO.getPrerequisiteIds() != null) {
            Set<Course> prerequisites = new HashSet<>();
            for (Long prereqId : courseDTO.getPrerequisiteIds()) {
                if (!prereqId.equals(id)) {
                    Course prerequisite = courseRepository.findById(prereqId)
                            .orElseThrow(() -> new ResourceNotFoundException("Prerequisite course not found: " + prereqId));
                    prerequisites.add(prerequisite);
                }
            }
            course.setPrerequisites(prerequisites);
        }

        Course updatedCourse = courseRepository.save(course);
        return convertToDTO(updatedCourse);
    }

    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        Integer activeEnrollments = enrollmentRepository.countActiveByCourseId(id);
        if (activeEnrollments > 0) {
            throw new IllegalStateException("Cannot delete course with active enrollments");
        }
        courseRepository.delete(course);
    }

    private CourseDTO convertToDTO(Course course) {
        CourseDTO dto = modelMapper.map(course, CourseDTO.class);
        dto.setHasCapacity(course.hasCapacity());
        if (course.getPrerequisites() != null) {
            dto.setPrerequisiteIds(course.getPrerequisites().stream()
                    .map(Course::getId)
                    .collect(Collectors.toSet()));
        }
        return dto;
    }
}

