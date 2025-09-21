package com.enroute.test.service;

import com.enroute.test.dto.GradeDTO;
import com.enroute.test.enums.EnrollmentStatus;
import com.enroute.test.exception.BusinessException;
import com.enroute.test.exception.ResourceNotFoundException;
import com.enroute.test.model.Enrollment;
import com.enroute.test.model.Grade;
import com.enroute.test.repository.EnrollmentRepository;
import com.enroute.test.repository.GradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GradeService {

    private final GradeRepository gradeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ModelMapper modelMapper;

    public GradeDTO recordGrade(Long enrollmentId, GradeDTO gradeDTO) throws BusinessException {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + enrollmentId));

        Grade grade = gradeRepository.findByEnrollment(enrollment).orElse(new Grade());

        grade.setEnrollment(enrollment);
        grade.setLetterGrade(gradeDTO.getLetterGrade());
        grade.setGradePoints(Grade.calculateGradePoints(gradeDTO.getLetterGrade()));
        grade.setComments(gradeDTO.getComments());
        grade.setGradedBy(gradeDTO.getGradedBy());
        Grade savedGrade = gradeRepository.save(grade);

        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollmentRepository.save(enrollment);

        return modelMapper.map(savedGrade, GradeDTO.class);
    }

    public GradeDTO updateGrade(Long gradeId, GradeDTO gradeDTO) {
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found with id: " + gradeId));

        grade.setLetterGrade(gradeDTO.getLetterGrade());
        grade.setGradePoints(Grade.calculateGradePoints(gradeDTO.getLetterGrade()));
        grade.setComments(gradeDTO.getComments());
        grade.setGradedBy(gradeDTO.getGradedBy());

        Grade updatedGrade = gradeRepository.save(grade);

        return modelMapper.map(updatedGrade, GradeDTO.class);
    }

    @Transactional(readOnly = true)
    public GradeDTO getGrade(Long gradeId) {
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found with id: " + gradeId));
        return modelMapper.map(grade, GradeDTO.class);
    }

    @Transactional(readOnly = true)
    public List<GradeDTO> getStudentGrades(Long studentId) {
        return gradeRepository.findByStudentId(studentId).stream()
                .map(grade -> modelMapper.map(grade, GradeDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<GradeDTO> getCourseGrades(Long courseId) {
        return gradeRepository.findByCourseId(courseId).stream()
                .map(grade -> modelMapper.map(grade, GradeDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Double calculateStudentGPA(Long studentId) {
        Double gpa = gradeRepository.calculateGPAByStudentId(studentId);
        return gpa != null ? Math.round(gpa * 100) / 100 : 0.0;
    }
}
