<template>
  <div class="layout">
    <el-header class="header">
      <el-button text @click="$router.push('/teacher/dashboard')">← 工作台</el-button>
      <span>试卷管理</span>
      <el-button type="primary" link @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <div class="toolbar">
        <span>课程</span>
        <el-select
          v-model="courseId"
          placeholder="请选择课程"
          filterable
          style="width: 260px; margin-left: 8px"
          @change="loadExams"
        >
          <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" :disabled="!courseId" @click="openAuto">随机组卷</el-button>
      </div>

      <el-table v-loading="loading" :data="exams" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="72" />
        <el-table-column prop="title" label="试卷名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="170">
          <template #default="{ row }">{{ fmt(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="170">
          <template #default="{ row }">{{ fmt(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'DRAFT'" type="success" link @click="publish(row.id)">发布</el-button>
            <el-button type="primary" link @click="openAnswers(row.id)">查看成绩</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>

    <!-- 随机组卷对话框 -->
    <el-dialog v-model="autoVisible" title="随机组卷" width="520px" @closed="resetAuto">
      <el-form :model="autoForm" label-width="100px">
        <el-form-item label="考试名称" required>
          <el-input v-model="autoForm.title" placeholder="例如：C语言期末考试" />
        </el-form-item>
        <el-form-item label="考试时间" required>
          <el-date-picker
            v-model="autoRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="autoVisible = false">取消</el-button>
        <el-button type="primary" :loading="autoSaving" @click="submitAuto">生成</el-button>
      </template>
    </el-dialog>

    <!-- 学生成绩对话框 -->
    <el-dialog v-model="ansVisible" title="学生成绩汇总" width="500px" @closed="summary = []">
      <el-table v-loading="ansLoading" :data="summary" stripe border max-height="480">
        <el-table-column type="index" label="#" width="56" />
        <el-table-column label="学生姓名" min-width="160">
          <template #default="{ row }">
            {{ row.realName || row.username || '—' }}
          </template>
        </el-table-column>
        <el-table-column label="总成绩" width="120">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.totalScore }} 分</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!ansLoading && summary.length === 0" description="暂无学生提交" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCourses } from '../../api/courses'
import { autoCreateExam, getScoreSummary, listExamsByCourse, publishExam } from '../../api/exams'
import { clearAuth, getUserId } from '../../utils/auth'
import { formatDateTime, parseBackendDateTime } from '../../utils/datetime'
import type { Course, Exam } from '../../types/models'

type ScoreSummary = { studentId: number; realName: string; username: string; totalScore: number }

const router = useRouter()
const courses = ref<Course[]>([])
const courseId = ref<number | undefined>()
const exams = ref<Exam[]>([])
const loading = ref(false)

const autoVisible = ref(false)
const autoSaving = ref(false)
const autoForm = reactive({ title: '' })
const autoRange = ref<[string, string] | null>(null)

const ansVisible = ref(false)
const ansLoading = ref(false)
const summary = ref<ScoreSummary[]>([])

function fmt(v: unknown) {
  const d = parseBackendDateTime(v)
  return d ? formatDateTime(d) : '—'
}

function statusLabel(status: string) {
  const map: Record<string, string> = {
    DRAFT: '草稿', PUBLISHED: '已发布', ONGOING: '进行中', FINISHED: '已结束'
  }
  return map[status] ?? status
}

function statusType(status: string): 'info' | 'success' | 'warning' | 'danger' {
  const map: Record<string, 'info' | 'success' | 'warning' | 'danger'> = {
    DRAFT: 'info', PUBLISHED: 'warning', ONGOING: 'success', FINISHED: 'danger'
  }
  return map[status] ?? 'info'
}

async function loadCourses() {
  courses.value = await listCourses()
}

async function loadExams() {
  if (!courseId.value) { exams.value = []; return }
  loading.value = true
  try {
    exams.value = await listExamsByCourse(courseId.value)
  } finally {
    loading.value = false
  }
}

function openAuto() {
  autoForm.title = ''
  autoRange.value = null
  autoVisible.value = true
}

function resetAuto() {
  autoForm.title = ''
  autoRange.value = null
}

async function submitAuto() {
  const cid = courseId.value
  const tid = getUserId()
  if (!cid) { ElMessage.warning('请选择课程'); return }
  if (!tid) { ElMessage.error('未找到教师用户 id'); return }
  if (!autoForm.title.trim()) { ElMessage.warning('请填写考试名称'); return }
  if (!autoRange.value?.[0] || !autoRange.value?.[1]) { ElMessage.warning('请选择考试起止时间'); return }
  autoSaving.value = true
  try {
    await autoCreateExam({
      title: autoForm.title.trim(),
      courseId: cid,
      teacherId: Number(tid),
      startTime: autoRange.value[0],
      endTime: autoRange.value[1],
    })
    ElMessage.success('组卷成功')
    autoVisible.value = false
    await loadExams()
  } finally {
    autoSaving.value = false
  }
}

async function publish(id: number) {
  try {
    await ElMessageBox.confirm('确定发布该试卷？', '提示', { type: 'warning' })
  } catch { return }
  await publishExam(id)
  ElMessage.success('已发布')
  await loadExams()
}

async function openAnswers(examId: number) {
  ansVisible.value = true
  ansLoading.value = true
  summary.value = []
  try {
    summary.value = await getScoreSummary(examId)
  } finally {
    ansLoading.value = false
  }
}

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(loadCourses)
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.header {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
</style>