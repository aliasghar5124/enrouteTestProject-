package com.enroute.test.service;

import com.enroute.test.dto.StudentDTO;
import com.enroute.test.enums.EnrollmentStatus;
import com.enroute.test.enums.StudentStatus;
import com.enroute.test.exception.DuplicateResourceException;
import com.enroute.test.exception.ResourceNotFoundException;
import com.enroute.test.model.Enrollment;
import com.enroute.test.model.Student;
import com.enroute.test.repository.EnrollmentRepository;
import com.enroute.test.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ModelMapper modelMapper;

    public StudentDTO createStudent(StudentDTO studentDTO) throws DuplicateResourceException {
        if (studentRepository.existsByEmail(studentDTO.getEmail())) {
            throw new DuplicateResourceException("Student with email already exists: " + studentDTO.getEmail());
        }
        if (studentRepository.existsByStudentId(studentDTO.getStudentId())) {
            throw new DuplicateResourceException("Student ID already exists: " + studentDTO.getStudentId());
        }

        Student student = modelMapper.map(studentDTO, Student.class);
        student.setStatus(StudentStatus.ACTIVE);
        Student savedStudent = studentRepository.save(student);
        return modelMapper.map(savedStudent, StudentDTO.class);
    }

    @Transactional(readOnly = true)
    public StudentDTO getStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return modelMapper.map(student, StudentDTO.class);
    }

    public StudentDTO updateStudent(Long id, StudentDTO studentDTO) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        student.setFirstName(studentDTO.getFirstName());
        student.setLastName(studentDTO.getLastName());
        student.setEmail(studentDTO.getEmail());
        student.setDateOfBirth(studentDTO.getDateOfBirth());
        student.setPhoneNumber(studentDTO.getPhoneNumber());
        student.setAddress(studentDTO.getAddress());
        if (studentDTO.getStatus() != null) {
            student.setStatus(StudentStatus.valueOf(studentDTO.getStatus()));
        }
        Student updatedStudent = studentRepository.save(student);
        return modelMapper.map(updatedStudent, StudentDTO.class);
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        List<Enrollment> activeEnrollments = enrollmentRepository
                .findByStudentAndStatus(student, EnrollmentStatus.ENROLLED);

        if (!activeEnrollments.isEmpty()) {
            throw new IllegalStateException("Cannot delete student with active enrollments");
        }

        studentRepository.delete(student);
    }
}
