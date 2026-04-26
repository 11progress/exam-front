package com.example.examplatform.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateExamRequest {
    private String title;           // 试卷名称
    private Long courseId;          // 所属课程
    private Long teacherId;         // 发布教师
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<ExamQuestionItem> questions; // 组卷题目列表

    @Data
    public static class ExamQuestionItem {
        private Long questionId;    // 题目ID
        private Integer score;      // 该题分值
        private Integer sortOrder;  // 题目顺序
    }
}