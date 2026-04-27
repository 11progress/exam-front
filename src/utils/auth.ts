const TOKEN = 'exam_token'
const ROLE = 'exam_role'
const USER_ID = 'exam_userId'
const REAL_NAME = 'exam_realName'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN)
}

export function getRole(): string | null {
  return localStorage.getItem(ROLE)
}

export function getUserId(): string | null {
  return localStorage.getItem(USER_ID)
}

export function getRealName(): string | null {
  return localStorage.getItem(REAL_NAME)
}

export function setAuth(payload: {
  token: string
  role: string
  realName: string
  userId?: number | string | null
}): void {
  localStorage.setItem(TOKEN, payload.token)
  localStorage.setItem(ROLE, payload.role)
  localStorage.setItem(REAL_NAME, payload.realName)
  if (payload.userId != null && payload.userId !== '') {
    localStorage.setItem(USER_ID, String(payload.userId))
  } else {
    localStorage.removeItem(USER_ID)
  }
}

export function clearAuth(): void {
  localStorage.removeItem(TOKEN)
  localStorage.removeItem(ROLE)
  localStorage.removeItem(USER_ID)
  localStorage.removeItem(REAL_NAME)
}
