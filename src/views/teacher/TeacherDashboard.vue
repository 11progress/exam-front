<template>
  <div class="layout">
    <el-header class="header">
      <span class="title">教师工作台</span>
      <div class="right">
        <span class="name">{{ realName }}</span>
        <el-button type="primary" link @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <el-row :gutter="16">
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover">
            <router-link to="/teacher/courses">课程管理</router-link>
            <p class="hint">创建与查看课程</p>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover">
            <router-link to="/teacher/questions">题库管理</router-link>
            <p class="hint">按课程维护题目、Excel 导入</p>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover">
            <router-link to="/teacher/exams">试卷管理</router-link>
            <p class="hint">随机组卷、发布、查看答题</p>
          </el-card>
        </el-col>
      </el-row>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { clearAuth, getRealName } from '../../utils/auth'

const router = useRouter()
const realName = computed(() => getRealName() || '教师')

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
.title {
  font-weight: 600;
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
.hint {
  margin: 8px 0 0;
  color: #909399;
  font-size: 13px;
}
</style>
