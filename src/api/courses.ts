import { http, unwrap } from './http'
import type { ApiResult, Course } from '../types/models'

export function listCourses() {
  return http.get<ApiResult<Course[]>>('/api/courses').then(unwrap)
}

export function createCourse(body: { name: string; description?: string; teacher: { id: number } }) {
  return http.post<ApiResult<Course>>('/api/courses', body).then(unwrap)
}

export function updateCourse(id: number, body: { name: string; description?: string; teacher: { id: number } }) {
  return http.put<ApiResult<Course>>(`/api/courses/${id}`, body).then(unwrap)
}

export function deleteCourse(id: number) {
  return http.delete<ApiResult<null>>(`/api/courses/${id}`).then(unwrap)
}