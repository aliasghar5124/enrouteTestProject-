package com.enroute.test.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EnrollmentDTO {
    private Long id;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    private String studentName;
    private String courseName;
    private String courseCode;
    private LocalDateTime enrollmentDate;
    private String status;
    private GradeDTO grade;
}