package com.enroute.test.service;

import com.enroute.test.dto.EnrollmentDTO;
import com.enroute.test.dto.EnrollmentRequest;
import com.enroute.test.dto.GradeDTO;
import com.enroute.test.enums.EnrollmentStatus;
import com.enroute.test.enums.StudentStatus;
import com.enroute.test.exception.BusinessException;
import com.enroute.test.exception.ResourceNotFoundException;
import com.enroute.test.model.Course;
import com.enroute.test.model.Enrollment;
import com.enroute.test.model.Student;
import com.enroute.test.repository.CourseRepository;
import com.enroute.test.repository.EnrollmentRepository;
import com.enroute.test.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;

    public List<EnrollmentDTO> enrollStudentInCourses(EnrollmentRequest request) throws BusinessException {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.getStudentId()));

        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new BusinessException("Student is not active");
        }

        List<EnrollmentDTO> enrollments = new ArrayList<>();

        for (String courseId : request.getCourseCode()) {
            Course course = courseRepository.findByCourseCode(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setStatus(EnrollmentStatus.ENROLLED);

            course.incrementEnrollment();
            courseRepository.save(course);

            Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
            enrollments.add(convertToDTO(savedEnrollment));
        }
        return enrollments;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDTO> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentIdWithCourse(studentId).stream()
                .map(this::convertToDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDTO> getCourseEnrollments(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        return enrollmentRepository.findByCourse(course).stream()
                .map(this::convertToDTO).toList();
    }

    public void dropEnrollment(Long enrollmentId) throws BusinessException {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));

        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new BusinessException("Cannot drop enrollment with status: " + enrollment.getStatus());
        }

        enrollment.setStatus(EnrollmentStatus.DROPPED);
        Course course = enrollment.getCourse();
        course.decrementEnrollment();
        courseRepository.save(course);
        enrollmentRepository.save(enrollment);
    }

    private EnrollmentDTO convertToDTO(Enrollment enrollment) {
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudent().getId());
        dto.setCourseId(enrollment.getCourse().getId());
        dto.setStudentName(enrollment.getStudent().getFirstName() + " " + enrollment.getStudent().getLastName());
        dto.setCourseName(enrollment.getCourse().getCourseName());
        dto.setCourseCode(enrollment.getCourse().getCourseCode());
        dto.setEnrollmentDate(enrollment.getEnrollmentDate());
        dto.setStatus(enrollment.getStatus().toString());

        if (enrollment.getGrade() != null) {
            dto.setGrade(modelMapper.map(enrollment.getGrade(), GradeDTO.class));
        }
        return dto;
    }
}

