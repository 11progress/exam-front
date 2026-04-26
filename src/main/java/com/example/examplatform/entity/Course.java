package com.example.examplatform.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;         // 课程名称

    private String description;  // 课程描述

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private User teacher;        // 授课教师
}