<template>
  <div class="layout">
    <el-header class="header">
      <el-button text @click="$router.push('/teacher/dashboard')">← 工作台</el-button>
      <span>题库管理</span>
      <el-button type="primary" link @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <div class="toolbar">
        <span>选择课程</span>
        <el-select
          v-model="courseId"
          placeholder="请选择课程"
          filterable
          style="width: 280px; margin-left: 8px"
          @change="loadQuestions"
        >
          <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-upload
          v-if="courseId"
          class="upload"
          :show-file-list="false"
          :http-request="onImport"
          accept=".xlsx,.xls"
        >
          <el-button type="success" :loading="importing">Excel 导入题目</el-button>
        </el-upload>
        <el-button
          v-if="selected.length > 0"
          type="danger"
          @click="batchRemove"
        >
          删除选中（{{ selected.length }}）
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="questions"
        stripe
        border
        style="width: 100%"
        @selection-change="onSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="72" />
        <el-table-column prop="content" label="题目内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="140" />
        <el-table-column prop="score" label="满分" width="72" />
        <el-table-column prop="courseTarget" label="课程目标" width="100" />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadRequestOptions } from 'element-plus'
import { listCourses } from '../../api/courses'
import { listQuestionsByCourse, importQuestionsExcel, deleteQuestion } from '../../api/questions'
import { clearAuth } from '../../utils/auth'
import type { Course, Question } from '../../types/models'

const router = useRouter()
const courses = ref<Course[]>([])
const courseId = ref<number | undefined>()
const questions = ref<Question[]>([])
const loading = ref(false)
const importing = ref(false)
const selected = ref<Question[]>([])

async function loadCourses() {
  courses.value = await listCourses()
}

async function loadQuestions() {
  if (!courseId.value) { questions.value = []; return }
  loading.value = true
  try {
    questions.value = await listQuestionsByCourse(courseId.value)
  } finally {
    loading.value = false
  }
}

function onSelectionChange(rows: Question[]) {
  selected.value = rows
}

async function remove(row: Question) {
  try {
    await ElMessageBox.confirm(`确定删除该题目？`, '提示', { type: 'warning' })
  } catch { return }
  await deleteQuestion(row.id)
  ElMessage.success('已删除')
  await loadQuestions()
}

async function batchRemove() {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selected.value.length} 道题目？`, '提示', { type: 'warning' })
  } catch { return }
  await Promise.all(selected.value.map(q => deleteQuestion(q.id)))
  ElMessage.success(`已删除 ${selected.value.length} 道题目`)
  selected.value = []
  await loadQuestions()
}

async function onImport(opt: UploadRequestOptions) {
  if (!courseId.value) return
  importing.value = true
  try {
    await importQuestionsExcel(courseId.value, opt.file as File)
    ElMessage.success('导入成功')
    opt.onSuccess?.({})
    await loadQuestions()
  } catch {
    /* 错误已由 axios 拦截器提示 */
  } finally {
    importing.value = false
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
.upload {
  display: inline-block;
}
</style>