export type Role = 'STUDENT' | 'TEACHER' | 'ADMIN'

export type ExamStatus = 'DRAFT' | 'PUBLISHED' | 'ONGOING' | 'FINISHED'

export type QuestionType =
  | 'SINGLE_CHOICE'
  | 'FILL_BLANK'
  | 'SHORT_ANSWER'
  | 'DESIGN'
  | 'COMPREHENSIVE'

export interface UserRef {
  id: number
  username?: string
  realName?: string
  studentNo?: string
  role?: string
}

export interface Course {
  id: number
  name: string
  description?: string
  teacher?: UserRef
}

export interface Question {
  id: number
  content: string
  type: QuestionType
  score: number
  courseTarget: number
  options?: string | null
  answer?: string | null
  course?: Course
}

export interface ExamQuestion {
  id: number
  sortOrder: number
  score: number
  question: Question
}

export interface Exam {
  id: number
  title: string
  course?: Course
  teacher?: UserRef
  startTime: unknown
  endTime: unknown
  status: ExamStatus
  createdAt?: unknown
  examQuestions?: ExamQuestion[]
}

export interface StudentAnswer {
  id: number
  answerContent?: string | null
  actualScore?: number | null
  question?: Question
  student?: UserRef
}

export interface LoginPayload {
  token: string
  role: string
  realName: string
  id?: number
}

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}
