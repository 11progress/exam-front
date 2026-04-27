package com.example.examplatform.repository;

import com.example.examplatform.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByCourseId(Long courseId);
    List<Exam> findByTeacherId(Long teacherId);
    List<Exam> findByStatus(Exam.ExamStatus status);
}