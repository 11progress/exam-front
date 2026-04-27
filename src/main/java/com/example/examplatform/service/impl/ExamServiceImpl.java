package com.example.examplatform.service.impl;

import com.example.examplatform.dto.CreateExamRequest;
import com.example.examplatform.dto.ExamDetailDTO;
import com.example.examplatform.dto.StudentScoreSummary;
import com.example.examplatform.dto.SubmitAnswerRequest;
import com.example.examplatform.entity.*;
import com.example.examplatform.repository.*;
import com.example.examplatform.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public Exam create(CreateExamRequest request) {
        // 创建试卷
        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setCourse(courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("课程不存在")));
        exam.setTeacher(userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("教师不存在")));
        exam.setStartTime(request.getStartTime());
        exam.setEndTime(request.getEndTime());
        Exam savedExam = examRepository.save(exam);

        // 保存组卷题目
        List<ExamQuestion> examQuestions = request.getQuestions().stream().map(item -> {
            ExamQuestion eq = new ExamQuestion();
            eq.setExam(savedExam);
            eq.setQuestion(questionRepository.findById(item.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("题目不存在：" + item.getQuestionId())));
            eq.setScore(item.getScore());
            eq.setSortOrder(item.getSortOrder());
            return eq;
        }).collect(Collectors.toList());
        examQuestionRepository.saveAll(examQuestions);

        return savedExam;
    }

    @Override
    public Exam publish(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        if (exam.getStatus() != Exam.ExamStatus.DRAFT) {
            throw new RuntimeException("只有草稿状态的试卷才能发布");
        }
        exam.setStatus(Exam.ExamStatus.PUBLISHED);
        return examRepository.save(exam);
    }

    @Override
    public Exam getById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        // 自动更新考试状态
        LocalDateTime now = LocalDateTime.now();
        if (exam.getStatus() == Exam.ExamStatus.PUBLISHED
                && now.isAfter(exam.getStartTime())) {
            exam.setStatus(Exam.ExamStatus.ONGOING);
            examRepository.save(exam);
        }
        if (exam.getStatus() == Exam.ExamStatus.ONGOING
                && now.isAfter(exam.getEndTime())) {
            exam.setStatus(Exam.ExamStatus.FINISHED);
            examRepository.save(exam);
        }
        return exam;
    }

    @Override
    public List<Exam> listByCourse(Long courseId) {
        return examRepository.findByCourseId(courseId);
    }

    @Override
    @Transactional
    public void submitAnswers(Long examId, SubmitAnswerRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        // 检查考试是否在进行中
        if (exam.getStatus() != Exam.ExamStatus.ONGOING) {
            throw new RuntimeException("当前不在考试时间内");
        }
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("学生不存在"));

        List<StudentAnswer> answers = request.getAnswers().stream().map(item -> {
            Question question = questionRepository.findById(item.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("题目不存在"));

            StudentAnswer answer = new StudentAnswer();
            answer.setExam(exam);
            answer.setStudent(student);
            answer.setQuestion(question);
            answer.setAnswerContent(item.getAnswerContent());

            // 选择题自动评分
            if (question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                boolean correct = question.getAnswer() != null
                        && question.getAnswer().trim()
                        .equalsIgnoreCase(item.getAnswerContent().trim());
                // 从 exam_questions 取该题分值
                List<ExamQuestion> eqs = examQuestionRepository.findByExamId(examId);
                int score = eqs.stream()
                        .filter(eq -> eq.getQuestion().getId().equals(question.getId()))
                        .mapToInt(ExamQuestion::getScore)
                        .findFirst().orElse(0);
                answer.setActualScore(correct ? score : 0);
                answer.setTeacherConfirmed(true); // 选择题无需教师确认
            }
            return answer;
        }).collect(Collectors.toList());

        studentAnswerRepository.saveAll(answers);
    }

    @Override
    public List<StudentAnswer> getStudentAnswers(Long examId, Long studentId) {
        return studentAnswerRepository.findByExamIdAndStudentId(examId, studentId);
    }

    @Override
    public List<StudentAnswer> getAllAnswers(Long examId) {
        return studentAnswerRepository.findByExamId(examId);
    }

    @Override
    @Transactional
    public Exam autoCreate(String title, Long courseId, Long teacherId,
                           LocalDateTime startTime, LocalDateTime endTime) {
        // 创建试卷
        Exam exam = new Exam();
        exam.setTitle(title);
        exam.setCourse(courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("课程不存在")));
        exam.setTeacher(userRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("教师不存在")));
        exam.setStartTime(startTime);
        exam.setEndTime(endTime);
        Exam savedExam = examRepository.save(exam);

        // 每个目标随机抽5题
        List<ExamQuestion> examQuestions = new java.util.ArrayList<>();
        int sortOrder = 1;
        for (int target = 1; target <= 4; target++) {
            List<Question> pool = questionRepository
                    .findByCourseIdAndCourseTarget(courseId, target);
            if (pool.size() < 5) {
                throw new RuntimeException("课程目标" + target + "题目不足5题");
            }
            java.util.Collections.shuffle(pool);
            List<Question> selected = pool.subList(0, 5);
            for (Question q : selected) {
                ExamQuestion eq = new ExamQuestion();
                eq.setExam(savedExam);
                eq.setQuestion(q);
                eq.setScore(5);
                eq.setSortOrder(sortOrder++);
                examQuestions.add(eq);
            }
        }
        examQuestionRepository.saveAll(examQuestions);
        return savedExam;
    }

    @Override
    public ExamDetailDTO getDetailById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));

        LocalDateTime now = LocalDateTime.now();
        if (exam.getStatus() == Exam.ExamStatus.PUBLISHED
                && now.isAfter(exam.getStartTime())) {
            exam.setStatus(Exam.ExamStatus.ONGOING);
            examRepository.save(exam);
        }
        if (exam.getStatus() == Exam.ExamStatus.ONGOING
                && now.isAfter(exam.getEndTime())) {
            exam.setStatus(Exam.ExamStatus.FINISHED);
            examRepository.save(exam);
        }

        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamId(examId);

        ExamDetailDTO dto = new ExamDetailDTO();
        dto.setId(exam.getId());
        dto.setTitle(exam.getTitle());
        dto.setStatus(exam.getStatus().name());
        dto.setStartTime(exam.getStartTime());
        dto.setEndTime(exam.getEndTime());
        dto.setCourseId(exam.getCourse().getId());
        dto.setCourseName(exam.getCourse().getName());

        List<ExamDetailDTO.ExamQuestionItem> items = examQuestions.stream()
                .sorted((a, b) -> a.getSortOrder() - b.getSortOrder())
                .map(eq -> {
                    ExamDetailDTO.ExamQuestionItem item = new ExamDetailDTO.ExamQuestionItem();
                    item.setId(eq.getId());
                    item.setSortOrder(eq.getSortOrder());
                    item.setScore(eq.getScore());

                    ExamDetailDTO.QuestionItem qi = new ExamDetailDTO.QuestionItem();
                    qi.setId(eq.getQuestion().getId());
                    qi.setContent(eq.getQuestion().getContent());
                    qi.setType(eq.getQuestion().getType().name());
                    qi.setScore(eq.getQuestion().getScore());
                    qi.setCourseTarget(eq.getQuestion().getCourseTarget());
                    qi.setOptions(eq.getQuestion().getOptions());
                    qi.setAnswer(eq.getQuestion().getAnswer());
                    item.setQuestion(qi);
                    return item;
                }).collect(Collectors.toList());

        dto.setExamQuestions(items);
        return dto;
    }

    @Override
    public List<StudentScoreSummary> getScoreSummary(Long examId) {
        List<Object[]> rows = studentAnswerRepository.sumScoreByExam(examId);
        return rows.stream().map(r -> new StudentScoreSummary(
                        ((Number) r[0]).longValue(),
                        (String) r[1],
                        (String) r[2],
                        r[3] == null ? 0 : ((Number) r[3]).intValue()
                )).sorted((a, b) -> b.getTotalScore() - a.getTotalScore())
                .collect(Collectors.toList());
    }
}