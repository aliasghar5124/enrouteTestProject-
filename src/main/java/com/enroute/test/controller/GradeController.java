package com.enroute.test.controller;

import com.enroute.test.dto.GradeDTO;
import com.enroute.test.exception.BusinessException;
import com.enroute.test.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping("/recordGrade/{enrollmentId}")
    public ResponseEntity<GradeDTO> recordGrade(@PathVariable Long enrollmentId, @Valid @RequestBody GradeDTO gradeDTO) throws BusinessException {
        GradeDTO created = gradeService.recordGrade(enrollmentId, gradeDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/updateGrade/{gradeId}")
    public ResponseEntity<GradeDTO> updateGrade(@PathVariable Long gradeId, @Valid @RequestBody GradeDTO gradeDTO) {
        GradeDTO updated = gradeService.updateGrade(gradeId, gradeDTO);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/getGrade/{gradeId}")
    public ResponseEntity<GradeDTO> getGrade(@PathVariable Long gradeId) {
        GradeDTO dto = gradeService.getGrade(gradeId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/getStudentGrades/{studentId}")
    public ResponseEntity<List<GradeDTO>> getStudentGrades(@PathVariable Long studentId) {
        List<GradeDTO> grades = gradeService.getStudentGrades(studentId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/getCourseGrades/{courseId}")
    public ResponseEntity<List<GradeDTO>> getCourseGrades(@PathVariable Long courseId) {
        List<GradeDTO> grades = gradeService.getCourseGrades(courseId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/getStudentGPA/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentGPA(@PathVariable Long studentId) {
        Double gpa = gradeService.calculateStudentGPA(studentId);
        Map<String, Object> body = new HashMap<>();
        body.put("studentId", studentId);
        body.put("gpa", gpa);
        return ResponseEntity.ok(body);
    }
}
