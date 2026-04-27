package com.example.examplatform.service;

import com.example.examplatform.entity.Course;
import java.util.List;

public interface CourseService {
    Course add(Course course);
    Course getById(Long id);
    List<Course> listAll();
    void delete(Long id);
}