<template>
  <div class="layout">
    <el-header class="header">
      <span>我的考试</span>
      <div class="right">
        <span class="name">{{ realName }}</span>
        <el-button type="primary" link @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <el-table v-loading="loading" :data="rows" stripe border style="width: 100%">
        <el-table-column prop="courseName" label="课程" width="160" show-overflow-tooltip />
        <el-table-column prop="title" label="考试名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="tagType(row)">{{ statusLabel(row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始" width="170">
          <template #default="{ row }">{{ fmt(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束" width="170">
          <template #default="{ row }">{{ fmt(row.endTime) }}</template>
        </el-table-column>
<el-table-column label="操作" width="120" fixed="right">
  <template #default="{ row }">
    <el-button
      v-if="submittedExamIds.has(row.id)"
      type="success"
      link
      @click="$router.push(`/student/result/${row.id}`)"
    >
      查看分数
    </el-button>
    <el-button
      v-else
      type="primary"
      link
      :disabled="!canEnterExam(row)"
      @click="$router.push(`/student/exam/${row.id}`)"
    >
      进入答题
    </el-button>
  </template>
</el-table-column>
      </el-table>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listCourses } from '../../api/courses'
import { getStudentAnswers, listExamsByCourse } from '../../api/exams'
import { clearAuth, getRealName, getUserId } from '../../utils/auth'
import { formatDateTime, parseBackendDateTime } from '../../utils/datetime'
import type { Exam } from '../../types/models'

type Row = Exam & { courseName: string }

const router = useRouter()
const realName = computed(() => getRealName() || '学生')
const loading = ref(false)
const rows = ref<Row[]>([])
const submittedExamIds = ref<Set<number>>(new Set())

function fmt(v: unknown) {
  const d = parseBackendDateTime(v)
  return d ? formatDateTime(d) : '—'
}

function statusLabel(exam: Exam): string {
  const now = Date.now()
  const start = parseBackendDateTime(exam.startTime)?.getTime()
  const end = parseBackendDateTime(exam.endTime)?.getTime()
  if (exam.status === 'FINISHED' || (end != null && now > end)) return '已结束'
  if (exam.status === 'ONGOING') return '进行中'
  if (start != null && end != null && now >= start && now <= end) return '进行中'
  if (start != null && now < start) return '未开始'
  return '未开始'
}

function canEnterExam(row: Exam): boolean {
  if (row.status === 'DRAFT' || row.status === 'FINISHED') return false
  const now = Date.now()
  const start = parseBackendDateTime(row.startTime)?.getTime()
  const end = parseBackendDateTime(row.endTime)?.getTime()
  if (row.status === 'ONGOING') return true
  if (start != null && end != null && now >= start && now <= end) return true
  return false
}

function tagType(exam: Exam): 'info' | 'success' | 'warning' | 'danger' {
  const label = statusLabel(exam)
  if (label === '进行中') return 'success'
  if (label === '已结束') return 'info'
  return 'warning'
}

async function load() {
  loading.value = true
  try {
    const sid = getUserId()
    const courses = await listCourses()
    const chunks = await Promise.all(
      courses.map(async (c) => {
        const list = await listExamsByCourse(c.id)
        return list
          .filter((e) => e.status !== 'DRAFT')
          .map((e) => ({ ...e, courseName: c.name }) as Row)
      }),
    )
    rows.value = chunks.flat()

    // 查询已提交的考试
    if (sid) {
      const checks = await Promise.all(
        rows.value.map(async (exam) => {
          const answers = await getStudentAnswers(exam.id, Number(sid))
          return answers.length > 0 ? exam.id : null
        })
      )
      submittedExamIds.value = new Set(checks.filter((id): id is number => id !== null))
    }
  } finally {
    loading.value = false
  }
}

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(load)
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.name {
  color: #606266;
  font-size: 14px;
}
</style>
