package com.example.examplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "student_answers")
public class StudentAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(columnDefinition = "TEXT")
    private String answerContent;      // 学生答案

    private Integer actualScore;       // 实际得分
    private Integer aiSuggestedScore;  // AI建议分数

    @Column(columnDefinition = "TEXT")
    private String aiAnalysis;         // AI分析内容

    private Boolean teacherConfirmed;  // 教师是否确认

    private LocalDateTime submittedAt;

    @PrePersist
    public void prePersist() {
        this.submittedAt = LocalDateTime.now();
        if (this.teacherConfirmed == null) {
            this.teacherConfirmed = false;
        }
    }
}