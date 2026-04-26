package com.example.examplatform.service.impl;

import com.alibaba.excel.EasyExcel;
import com.example.examplatform.dto.QuestionExcelDTO;
import com.example.examplatform.entity.Course;
import com.example.examplatform.entity.Question;
import com.example.examplatform.repository.QuestionRepository;
import com.example.examplatform.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;

    @Override
    public Question add(Question question) {
        return questionRepository.save(question);
    }

    @Override
    public Question update(Question question) {
        return questionRepository.save(question);
    }

    @Override
    public void delete(Long id) {
        questionRepository.deleteById(id);
    }

    @Override
    public List<Question> listByCourse(Long courseId) {
        return questionRepository.findByCourseId(courseId);
    }

    @Override
    public void importFromExcel(Long courseId, java.io.InputStream inputStream) {
        Course course = new Course();
        course.setId(courseId);

        List<QuestionExcelDTO> list = EasyExcel
                .read(inputStream)
                .head(QuestionExcelDTO.class)
                .sheet()
                .doReadSync();

        List<Question> questions = list.stream().map(dto -> {
            Question q = new Question();
            q.setContent(dto.getContent());
            q.setType(Question.QuestionType.valueOf(dto.getType()));
            q.setScore(dto.getScore());
            q.setCourseTarget(dto.getCourseTarget());
            q.setOptions(dto.getOptions());
            q.setAnswer(dto.getAnswer());
            q.setCourse(course);
            return q;
        }).collect(java.util.stream.Collectors.toList());

        questionRepository.saveAll(questions);
    }
}