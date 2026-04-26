package com.example.examplatform.repository;

import com.example.examplatform.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    List<StudentAnswer> findByExamIdAndStudentId(Long examId, Long studentId);
    List<StudentAnswer> findByExamId(Long examId);
}