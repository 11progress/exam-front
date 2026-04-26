package com.example.examplatform.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AutoCreateExamRequest {
    private String title;
    private Long courseId;
    private Long teacherId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}