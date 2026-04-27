<template>
  <div class="layout">
    <el-header class="header">
      <el-button text @click="$router.push('/teacher/dashboard')">← 工作台</el-button>
      <span>课程管理</span>
      <el-button type="primary" link @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">新建课程</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="课程名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="授课教师" width="120">
          <template #default="{ row }">
            {{ row.teacher?.realName || row.teacher?.username || '—' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-main>

    <!-- 新建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑课程' : '新建课程'" width="480px" @closed="resetForm">
      <el-form :model="form" label-width="88px">
        <el-form-item label="课程名称" required>
          <el-input v-model="form.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCourses, createCourse, updateCourse, deleteCourse } from '../../api/courses'
import { clearAuth, getUserId } from '../../utils/auth'
import type { Course } from '../../types/models'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const rows = ref<Course[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ name: '', description: '' })

async function load() {
  loading.value = true
  try {
    rows.value = await listCourses()
  } finally {
    loading.value = false
  }
}

function openCreate() {
  resetForm()
  editingId.value = null
  dialogVisible.value = true
}

function openEdit(row: Course) {
  editingId.value = row.id
  form.name = row.name
  form.description = row.description ?? ''
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.name = ''
  form.description = ''
}

async function save() {
  const uid = getUserId()
  if (!form.name.trim()) { ElMessage.warning('请填写课程名称'); return }
  if (!uid) { ElMessage.error('未找到教师用户 id，请重新登录'); return }
  saving.value = true
  try {
    if (editingId.value) {
      await updateCourse(editingId.value, {
        name: form.name.trim(),
        description: form.description.trim() || undefined,
        teacher: { id: Number(uid) },
      })
      ElMessage.success('更新成功')
    } else {
      await createCourse({
        name: form.name.trim(),
        description: form.description.trim() || undefined,
        teacher: { id: Number(uid) },
      })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row: Course) {
  try {
    await ElMessageBox.confirm(`确定删除课程「${row.name}」？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteCourse(row.id)
  ElMessage.success('已删除')
  await load()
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
  gap: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.toolbar {
  margin-bottom: 12px;
}
</style>