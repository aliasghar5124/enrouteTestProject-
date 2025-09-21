package com.enroute.test.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonBackReference;
import java.time.LocalDateTime;

@Entity
@Table(name = "grades")
@Data
@EqualsAndHashCode(exclude = {"enrollment"})
@ToString(exclude = {"enrollment"})
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", unique = true, nullable = false)
    @JsonBackReference
    private Enrollment enrollment;

    @NotNull(message = "Letter grade is required")
    @Pattern(regexp = "^[A-F][+-]?$", message = "Invalid grade format. Must be A-F with optional +/-")
    @Column(name = "letter_grade", nullable = false)
    private String letterGrade;

    @NotNull(message = "Grade points are required")
    @DecimalMin(value = "0.0", message = "Grade points cannot be negative")
    @DecimalMax(value = "4.0", message = "Grade points cannot exceed 4.0")
    @Column(name = "grade_points", nullable = false)
    private Double gradePoints;

    @Size(max = 500, message = "Comments cannot exceed 500 characters")
    private String comments;

    @Column(name = "graded_date", nullable = false)
    private LocalDateTime gradedDate = LocalDateTime.now();

    @NotBlank(message = "Graded by is required")
    @Size(min = 2, max = 100, message = "Graded by must be between 2 and 100 characters")
    @Column(name = "graded_by", nullable = false)
    private String gradedBy;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated = LocalDateTime.now();

    public static Double calculateGradePoints(String letterGrade) {
        switch (letterGrade) {
            case "A+": case "A": return 4.0;
            case "A-": return 3.8;
            case "B+": return 3.6;
            case "B": return 3.4;
            case "B-": return 3.2;
            case "C+": return 3.0;
            case "C": return 2.8;
            case "C-": return 2.6;
            case "D+": return 2.4;
            case "D": return 2.2;
            case "D-": return 2.0;
            case "F": return 1.9;
            default: throw new IllegalArgumentException("Invalid letter grade: " + letterGrade);
        }
    }
}