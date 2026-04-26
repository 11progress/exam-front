package com.example.examplatform.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "exams")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;              // 试卷名称

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;             // 所属课程

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private User teacher;              // 发布教师

    @Column(nullable = false)
    private LocalDateTime startTime;   // 考试开始时间

    @Column(nullable = false)
    private LocalDateTime endTime;     // 考试结束时间

    @Enumerated(EnumType.STRING)
    private ExamStatus status;         // 考试状态

    @JsonIgnore
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
    private List<ExamQuestion> examQuestions;  // 试卷题目

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.status = ExamStatus.DRAFT;
    }

    public enum ExamStatus {
        DRAFT,      // 草稿
        PUBLISHED,  // 已发布
        ONGOING,    // 进行中
        FINISHED    // 已结束
    }
}