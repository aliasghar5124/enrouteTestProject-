package com.enroute.test.repository;

import com.enroute.test.enums.EnrollmentStatus;
import com.enroute.test.model.Course;
import com.enroute.test.model.Enrollment;
import com.enroute.test.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByCourse(Course course);

    List<Enrollment> findByStudentAndStatus(Student student, EnrollmentStatus status);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.course WHERE e.student.id = :studentId")
    List<Enrollment> findByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId AND e.status = 'ENROLLED'")
    Integer countActiveByCourseId(@Param("courseId") Long courseId);
}
