import { http, unwrap } from './http'
import type { ApiResult, Exam, StudentAnswer } from '../types/models'

export function getExam(examId: number) {
  return http.get<ApiResult<Exam>>(`/api/exams/${examId}/detail`).then(unwrap)
}

export function listExamsByCourse(courseId: number) {
  return http.get<ApiResult<Exam[]>>(`/api/exams/course/${courseId}`).then(unwrap)
}

export function publishExam(examId: number) {
  return http.put<ApiResult<Exam>>(`/api/exams/${examId}/publish`).then(unwrap)
}

export function autoCreateExam(body: {
  title: string
  courseId: number
  teacherId: number
  startTime: string
  endTime: string
}) {
  return http.post<ApiResult<Exam>>('/api/exams/auto', body).then(unwrap)
}

export function submitExam(
  examId: number,
  body: { studentId: number; answers: { questionId: number; answerContent: string }[] },
) {
  return http.post<ApiResult<null>>(`/api/exams/${examId}/submit`, body).then(unwrap)
}

export function getAllAnswers(examId: number) {
  return http.get<ApiResult<StudentAnswer[]>>(`/api/exams/${examId}/answers`).then(unwrap)
}

export function getStudentAnswers(examId: number, studentId: number) {
  return http.get<ApiResult<StudentAnswer[]>>(`/api/exams/${examId}/answers/${studentId}`).then(unwrap)
}

export function getScoreSummary(examId: number) {
  return http.get<ApiResult<{ studentId: number; realName: string; username: string; totalScore: number }[]>>(
    `/api/exams/${examId}/score-summary`
  ).then(unwrap)
}