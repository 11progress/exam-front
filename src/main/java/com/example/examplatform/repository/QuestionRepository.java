package com.example.examplatform.repository;

import com.example.examplatform.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByCourseId(Long courseId);
    List<Question> findByCourseIdAndType(Long courseId, Question.QuestionType type);
    List<Question> findByCourseIdAndCourseTarget(Long courseId, Integer courseTarget);
}