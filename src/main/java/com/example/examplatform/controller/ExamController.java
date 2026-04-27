package com.example.examplatform.controller;

import com.example.examplatform.dto.*;
import com.example.examplatform.entity.Exam;
import com.example.examplatform.entity.StudentAnswer;
import com.example.examplatform.service.ExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "考试管理")
@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @Operation(summary = "教师创建试卷")
    @PostMapping
    public Result<Exam> create(@RequestBody CreateExamRequest request) {
        try {
            return Result.success(examService.create(request));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "教师发布试卷")
    @PutMapping("/{examId}/publish")
    public Result<Exam> publish(@PathVariable Long examId) {
        try {
            return Result.success(examService.publish(examId));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "获取试卷详情（含状态自动更新）")
    @GetMapping("/{examId}")
    public Result<Exam> getById(@PathVariable Long examId) {
        try {
            return Result.success(examService.getById(examId));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "查询课程下所有试卷")
    @GetMapping("/course/{courseId}")
    public Result<List<Exam>> listByCourse(@PathVariable Long courseId) {
        return Result.success(examService.listByCourse(courseId));
    }

    @Operation(summary = "学生提交答案")
    @PostMapping("/{examId}/submit")
    public Result<Void> submitAnswers(
            @PathVariable Long examId,
            @RequestBody SubmitAnswerRequest request) {
        try {
            examService.submitAnswers(examId, request);
            return Result.success(null);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "教师查看所有学生答案")
    @GetMapping("/{examId}/answers")
    public Result<List<StudentAnswer>> getAllAnswers(@PathVariable Long examId) {
        return Result.success(examService.getAllAnswers(examId));
    }

    @Operation(summary = "学生查看自己的答案")
    @GetMapping("/{examId}/answers/{studentId}")
    public Result<List<StudentAnswer>> getStudentAnswers(
            @PathVariable Long examId,
            @PathVariable Long studentId) {
        return Result.success(examService.getStudentAnswers(examId, studentId));
    }

    @Operation(summary = "随机组卷（每个课程目标随机抽5题）")
    @PostMapping("/auto")
    public Result<Exam> autoCreate(@RequestBody AutoCreateExamRequest request) {
        try {
            return Result.success(examService.autoCreate(
                    request.getTitle(),
                    request.getCourseId(),
                    request.getTeacherId(),
                    request.getStartTime(),
                    request.getEndTime()
            ));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "获取试卷详情含题目列表")
    @GetMapping("/{examId}/detail")
    public Result<ExamDetailDTO> getDetail(@PathVariable Long examId) {
        try {
            return Result.success(examService.getDetailById(examId));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @Operation(summary = "获取考试各学生总成绩汇总")
    @GetMapping("/{examId}/score-summary")
    public Result<List<StudentScoreSummary>> getScoreSummary(@PathVariable Long examId) {
        return Result.success(examService.getScoreSummary(examId));
    }
}