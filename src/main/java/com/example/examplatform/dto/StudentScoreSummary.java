package com.example.examplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StudentScoreSummary {
    private Long studentId;
    private String realName;
    private String username;
    private Integer totalScore;
}