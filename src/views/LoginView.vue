<template>
  <div class="page">
    <!-- 登录卡片 -->
    <div class="card">
      <div class="brand">
        <div class="brand-icon">📋</div>
        <div class="brand-name">工程教育评估平台</div>
        <div class="brand-sub">Engineering Education Assessment</div>
      </div>

      <el-form :model="form" @submit.prevent="onSubmit">
        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            autocomplete="username"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            show-password
            autocomplete="current-password"
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-button
          type="primary"
          native-type="submit"
          size="large"
          :loading="loading"
          style="width: 100%; margin-bottom: 12px"
        >
          登录
        </el-button>
        <el-button
          size="large"
          style="width: 100%"
          @click="openRegister"
        >
          注册账号
        </el-button>
      </el-form>
    </div>

    <!-- 注册对话框 -->
    <el-dialog v-model="registerVisible" title="注册账号" width="420px" @closed="resetRegister">
      <el-form :model="regForm" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="regForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="regForm.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名" required>
          <el-input v-model="regForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-radio-group v-model="regForm.role">
            <el-radio value="STUDENT">学生</el-radio>
            <el-radio value="TEACHER">教师</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="regForm.role === 'STUDENT'" label="学号">
          <el-input v-model="regForm.studentNo" placeholder="请输入学号（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="regLoading" @click="onRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login, register } from '../api/auth'
import { setAuth } from '../utils/auth'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const registerVisible = ref(false)
const regLoading = ref(false)
const regForm = reactive({
  username: '',
  password: '',
  realName: '',
  role: 'STUDENT' as 'STUDENT' | 'TEACHER',
  studentNo: '',
})

function homeByRole(role: string) {
  if (role === 'STUDENT') return '/student/exams'
  if (role === 'TEACHER') return '/teacher/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/login'
}

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await login(form.username, form.password)
    setAuth({ token: data.token, role: data.role, realName: data.realName, userId: data.id ?? null })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    await router.replace(redirect && redirect !== '/login' ? redirect : homeByRole(data.role))
  } finally {
    loading.value = false
  }
}

function openRegister() {
  resetRegister()
  registerVisible.value = true
}

function resetRegister() {
  regForm.username = ''
  regForm.password = ''
  regForm.realName = ''
  regForm.role = 'STUDENT'
  regForm.studentNo = ''
}

async function onRegister() {
  if (!regForm.username.trim()) { ElMessage.warning('请输入用户名'); return }
  if (!regForm.password.trim()) { ElMessage.warning('请输入密码'); return }
  if (!regForm.realName.trim()) { ElMessage.warning('请输入真实姓名'); return }
  regLoading.value = true
  try {
    await register({
      username: regForm.username.trim(),
      password: regForm.password.trim(),
      realName: regForm.realName.trim(),
      role: regForm.role,
      studentNo: regForm.role === 'STUDENT' ? regForm.studentNo.trim() : undefined,
    })
    ElMessage.success('注册成功，请登录')
    registerVisible.value = false
    form.username = regForm.username
    form.password = ''
  } finally {
    regLoading.value = false
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a56a0 0%, #2e75b6 50%, #5ba3d9 100%);
}

.card {
  background: #fff;
  border-radius: 16px;
  padding: 48px 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.brand {
  text-align: center;
  margin-bottom: 36px;
}

.brand-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
  color: #1a56a0;
  margin-bottom: 4px;
}

.brand-sub {
  font-size: 12px;
  color: #909399;
  letter-spacing: 0.5px;
}
</style>