package com.example.examplatform.controller;

import com.example.examplatform.dto.Result;
import com.example.examplatform.entity.Course;
import com.example.examplatform.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public Result<Course> add(@RequestBody Course course) {
        return Result.success(courseService.add(course));
    }

    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    @GetMapping
    public Result<List<Course>> listAll() {
        return Result.success(courseService.listAll());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Course> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        return Result.success(courseService.add(course));
    }
}