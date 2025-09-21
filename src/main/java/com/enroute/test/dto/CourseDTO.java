package com.enroute.test.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.Set;

@Data
public class CourseDTO {
    private Long id;

    @NotBlank(message = "Course code is required")
    @Size(min = 3, max = 10)
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 100)
    private String courseName;

    private String description;

    @NotNull @Min(1) @Max(6)
    private Integer credits;

    @NotNull @Min(1) @Max(200)
    private Integer capacity;

    private Integer currentEnrollment;

    @NotBlank @Size(min = 2, max = 100)
    private String instructorName;

    @NotBlank @Size(min = 2, max = 50)
    private String department;

    @NotBlank
    private String semester;

    @NotNull @Min(2020) @Max(2030)
    private Integer year;

    private String status;
    private Set<Long> prerequisiteIds;
    private boolean hasCapacity;
}
