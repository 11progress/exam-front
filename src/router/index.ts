import { createRouter, createWebHistory } from 'vue-router'
import { getRole, getToken } from '../utils/auth'

function homeByRole(role: string | null): string {
  switch (role) {
    case 'STUDENT':
      return '/student/exams'
    case 'TEACHER':
      return '/teacher/dashboard'
    case 'ADMIN':
      return '/admin/dashboard'
    default:
      return '/login'
  }
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: () => (getToken() ? homeByRole(getRole()) : '/login') },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/teacher/dashboard',
      component: () => import('../views/teacher/TeacherDashboard.vue'),
      meta: { roles: ['TEACHER'] as const },
    },
    {
      path: '/teacher/courses',
      component: () => import('../views/teacher/TeacherCourses.vue'),
      meta: { roles: ['TEACHER'] as const },
    },
    {
      path: '/teacher/questions',
      component: () => import('../views/teacher/TeacherQuestions.vue'),
      meta: { roles: ['TEACHER'] as const },
    },
    {
      path: '/teacher/exams',
      component: () => import('../views/teacher/TeacherExams.vue'),
      meta: { roles: ['TEACHER'] as const },
    },
    {
      path: '/student/exams',
      component: () => import('../views/student/StudentExams.vue'),
      meta: { roles: ['STUDENT'] as const },
    },
    {
      path: '/student/exam/:id',
      component: () => import('../views/student/StudentExamPaper.vue'),
      meta: { roles: ['STUDENT'] as const },
    },
    {
      path: '/student/result/:examId',
      component: () => import('../views/student/StudentResult.vue'),
      meta: { roles: ['STUDENT'] as const },
    },
    {
      path: '/admin/dashboard',
      component: () => import('../views/admin/AdminDashboard.vue'),
      meta: { roles: ['ADMIN'] as const },
    },
  ],
})

router.beforeEach((to) => {
  const token = getToken()
  const role = getRole()

  if (to.meta.public) {
    if (token && to.path === '/login') {
      return homeByRole(role)
    }
    return true
  }

  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  const roles = to.meta.roles
  if (roles?.length && role && !roles.includes(role)) {
    return homeByRole(role)
  }

  return true
})

export default router
