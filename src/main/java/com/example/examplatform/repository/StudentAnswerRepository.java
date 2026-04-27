package com.example.examplatform.repository;

import com.example.examplatform.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    List<StudentAnswer> findByExamIdAndStudentId(Long examId, Long studentId);
    List<StudentAnswer> findByExamId(Long examId);

    @Query("SELECT sa.student.id, sa.student.realName, sa.student.username, SUM(sa.actualScore) " +
            "FROM StudentAnswer sa WHERE sa.exam.id = :examId GROUP BY sa.student.id, sa.student.realName, sa.student.username")
    List<Object[]> sumScoreByExam(@Param("examId") Long examId);
}