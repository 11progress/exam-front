<template>
  <div class="layout">
    <el-header class="header">
      <span>管理员</span>
      <el-button type="primary" link @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <el-card shadow="never">
        <p>用户管理等功能需要后端提供相应 REST 接口（当前仓库中暂无用户管理 API）。</p>
        <p class="muted">登录与考试模块请使用教师/学生账号进行验证。</p>
      </el-card>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { clearAuth } from '../../utils/auth'

const router = useRouter()

function logout() {
  clearAuth()
  router.push('/login')
}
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
.muted {
  color: #909399;
  font-size: 14px;
}
</style>
