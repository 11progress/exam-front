<template>
  <div class="layout">
    <el-header class="header">
      <el-button text @click="$router.push('/student/exams')">← 考试列表</el-button>
      <span>考试成绩</span>
    </el-header>
    <el-main v-loading="loading">
      <!-- 总分卡片 -->
      <el-card class="score-card" shadow="never">
        <div class="score-box">
          <div class="score-num">{{ totalScore }}</div>
          <div class="score-label">总分（满分 {{ fullScore }} 分）</div>
        </div>
      </el-card>

      <!-- 答题详情 -->
      <el-card shadow="never" style="margin-top: 16px">
        <template #header>
          <span>答题详情</span>
        </template>
        <el-table :data="rows" stripe border style="width: 100%">
          <el-table-column type="index" label="#" width="56" />
          <el-table-column label="题目" min-width="300" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.question?.content || '—' }}
            </template>
          </el-table-column>
          <el-table-column label="我的答案" min-width="120">
            <template #default="{ row }">
              <span :class="row.actualScore > 0 ? 'correct' : 'wrong'">
                {{ row.answerContent || '未作答' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="正确答案" min-width="120">
            <template #default="{ row }">{{ row.question?.answer ?? '—' }}</template>
          </el-table-column>
          <el-table-column label="得分" width="100">
            <template #default="{ row }">
              <el-tag :type="row.actualScore > 0 ? 'success' : 'danger'">
                {{ row.actualScore ?? '待批改' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getStudentAnswers } from '../../api/exams'
import { getUserId } from '../../utils/auth'
import type { StudentAnswer } from '../../types/models'

const route = useRoute()
const loading = ref(false)
const rows = ref<StudentAnswer[]>([])

const examId = computed(() => Number(route.params.examId))

const totalScore = computed(() =>
  rows.value.reduce((sum, r) => sum + (r.actualScore ?? 0), 0)
)

const fullScore = computed(() =>
  rows.value.reduce((sum, r) => {
    const score = (r.question as any)?.examScore ?? r.question?.score ?? 0
    return sum + score
  }, 0)
)

onMounted(async () => {
  const sid = getUserId()
  if (!sid) {
    ElMessage.error('缺少用户 id，无法查询成绩')
    return
  }
  loading.value = true
  try {
    rows.value = await getStudentAnswers(examId.value, Number(sid))
  } finally {
    loading.value = false
  }
})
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
.score-card {
  text-align: center;
  padding: 24px 0;
}
.score-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.score-num {
  font-size: 64px;
  font-weight: bold;
  color: #409eff;
  line-height: 1;
}
.score-label {
  font-size: 16px;
  color: #909399;
}
.correct {
  color: #67c23a;
  font-weight: 600;
}
.wrong {
  color: #f56c6c;
  font-weight: 600;
}
</style>