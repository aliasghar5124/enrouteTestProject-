package com.enroute.test.repository;

import com.enroute.test.model.Enrollment;
import com.enroute.test.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    Optional<Grade> findByEnrollment(Enrollment enrollment);

    @Query("SELECT g FROM Grade g JOIN g.enrollment e WHERE e.student.id = :studentId")
    List<Grade> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT g FROM Grade g JOIN g.enrollment e WHERE e.course.id = :courseId")
    List<Grade> findByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT AVG(g.gradePoints) FROM Grade g JOIN g.enrollment e " +
            "WHERE e.student.id = :studentId AND e.status = 'COMPLETED'")
    Double calculateGPAByStudentId(@Param("studentId") Long studentId);
}