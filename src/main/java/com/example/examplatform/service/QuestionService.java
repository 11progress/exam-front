package com.example.examplatform.service;

import com.example.examplatform.entity.Question;
import java.util.List;

public interface QuestionService {
    Question add(Question question);
    Question update(Question question);
    void delete(Long id);
    List<Question> listByCourse(Long courseId);
    void importFromExcel(Long courseId, java.io.InputStream inputStream);
}