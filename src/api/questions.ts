import { http, unwrap } from './http'
import type { ApiResult, Question } from '../types/models'

export function listQuestionsByCourse(courseId: number) {
  return http.get<ApiResult<Question[]>>(`/api/questions/course/${courseId}`).then(unwrap)
}

export function deleteQuestion(id: number) {
  return http.delete<ApiResult<null>>(`/api/questions/${id}`).then(unwrap)
}

export function importQuestionsExcel(courseId: number, file: File) {
  const form = new FormData()
  form.append('file', file)
  return http.post<ApiResult<null>>(`/api/questions/import/${courseId}`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then(unwrap)
}