package com.example.examplatform.dto;

import com.example.examplatform.entity.Exam;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamDetailDTO {
    private Long id;
    private String title;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long courseId;
    private String courseName;
    private List<ExamQuestionItem> examQuestions;

    @Data
    public static class ExamQuestionItem {
        private Long id;
        private Integer sortOrder;
        private Integer score;
        private QuestionItem question;
    }

    @Data
    public static class QuestionItem {
        private Long id;
        private String content;
        private String type;
        private Integer score;
        private Integer courseTarget;
        private String options;
        private String answer;
    }
}