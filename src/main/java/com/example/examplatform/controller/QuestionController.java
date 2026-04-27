package com.example.examplatform.controller;

import com.example.examplatform.dto.Result;
import com.example.examplatform.entity.Question;
import com.example.examplatform.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    public Result<Question> add(@RequestBody Question question) {
        return Result.success(questionService.add(question));
    }

    @PutMapping
    public Result<Question> update(@RequestBody Question question) {
        return Result.success(questionService.update(question));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return Result.success(null);
    }

    @GetMapping("/course/{courseId}")
    public Result<List<Question>> listByCourse(@PathVariable Long courseId) {
        return Result.success(questionService.listByCourse(courseId));
    }

    @PostMapping("/import/{courseId}")
    public Result<Void> importExcel(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file) {
        try {
            questionService.importFromExcel(courseId, file.getInputStream());
            return Result.success(null);
        } catch (Exception e) {
            return Result.fail("导入失败：" + e.getMessage());
        }
    }
}