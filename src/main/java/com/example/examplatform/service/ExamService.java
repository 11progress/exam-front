package com.example.examplatform.service;

import com.example.examplatform.dto.CreateExamRequest;
import com.example.examplatform.dto.ExamDetailDTO;
import com.example.examplatform.dto.StudentScoreSummary;
import com.example.examplatform.dto.SubmitAnswerRequest;
import com.example.examplatform.entity.Exam;
import com.example.examplatform.entity.StudentAnswer;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamService {
    Exam create(CreateExamRequest request);
    Exam publish(Long examId);
    Exam getById(Long examId);
    List<Exam> listByCourse(Long courseId);
    void submitAnswers(Long examId, SubmitAnswerRequest request);
    List<StudentAnswer> getStudentAnswers(Long examId, Long studentId);
    List<StudentAnswer> getAllAnswers(Long examId);
    Exam autoCreate(String title, Long courseId, Long teacherId,
                    LocalDateTime startTime, LocalDateTime endTime);
    ExamDetailDTO getDetailById(Long examId);
    List<StudentScoreSummary> getScoreSummary(Long examId);
}