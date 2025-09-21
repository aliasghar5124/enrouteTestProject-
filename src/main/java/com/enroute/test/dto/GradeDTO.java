package com.enroute.test.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GradeDTO {
    private Long id;
    private Long enrollmentId;

    @NotNull(message = "Letter grade is required")
    @Pattern(regexp = "^[A-F][+-]?$", message = "Invalid grade format")
    private String letterGrade;

    private Double gradePoints;
    private String comments;

    @NotBlank(message = "Graded by is required")
    private String gradedBy;

    private LocalDateTime gradedDate;
    private LocalDateTime lastUpdated;
}