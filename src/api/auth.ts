import { http, unwrap } from './http'
import type { ApiResult, LoginPayload } from '../types/models'

export function login(username: string, password: string) {
  return http
    .post<ApiResult<LoginPayload>>('/api/auth/login', { username, password })
    .then(unwrap)
}


export function register(body: {
  username: string
  password: string
  realName: string
  studentNo?: string
  role: 'STUDENT' | 'TEACHER'
}) {
  return http.post<ApiResult<null>>('/api/auth/register', body).then(unwrap)
}