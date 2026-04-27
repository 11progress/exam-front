package com.example.examplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;           // 题目内容

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;        // 题型

    @Column(nullable = false)
    private Integer score;            // 满分

    @Column(nullable = false)
    private Integer courseTarget;     // 课程目标 1/2/3/4

    @Column(columnDefinition = "TEXT")
    private String options;           // 选项（选择题用，JSON格式存）

    private String answer;            // 参考答案

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;            // 所属课程

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public enum QuestionType {
        SINGLE_CHOICE,   // 单选题
        FILL_BLANK,      // 填空题
        SHORT_ANSWER,    // 简答题
        DESIGN,          // 设计题
        COMPREHENSIVE    // 综合分析题
    }
}