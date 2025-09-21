package com.enroute.test.controller;

import com.enroute.test.dto.EnrollmentDTO;
import com.enroute.test.dto.EnrollmentRequest;
import com.enroute.test.exception.BusinessException;
import com.enroute.test.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/enrollStudent")
    public ResponseEntity<List<EnrollmentDTO>> enrollStudent(@Valid @RequestBody EnrollmentRequest request) throws BusinessException {
        List<EnrollmentDTO> created = enrollmentService.enrollStudentInCourses(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/getStudentEnrollments/{studentId}")
    public ResponseEntity<List<EnrollmentDTO>> getStudentEnrollments(@PathVariable Long studentId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getStudentEnrollments(studentId);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/getCourseEnrollments/{courseId}")
    public ResponseEntity<List<EnrollmentDTO>> getCourseEnrollments(@PathVariable Long courseId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getCourseEnrollments(courseId);
        return ResponseEntity.ok(enrollments);
    }

    @DeleteMapping("/dropEnrollment/{enrollmentId}")
    public ResponseEntity<Void> dropEnrollment(@PathVariable Long enrollmentId) throws BusinessException {
        enrollmentService.dropEnrollment(enrollmentId);
        return ResponseEntity.noContent().build();
    }
}
