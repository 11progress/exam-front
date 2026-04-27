package com.example.examplatform.dto;

import lombok.Data;


import java.util.List;

@Data
public class SubmitAnswerRequest {
    private Long studentId;
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answerContent;
    }


}