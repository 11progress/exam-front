<template>
  <div class="layout">
    <el-header class="header">
      <el-button text @click="$router.push('/student/exams')">← 考试列表</el-button>
      <span class="title">{{ exam?.title || '答题' }}</span>
      <div class="countdown">
        剩余时间：<strong>{{ countdownText }}</strong>
      </div>
    </el-header>
    <el-main v-loading="loading">
      <el-alert
        v-if="missingQuestions"
        type="warning"
        show-icon
        :closable="false"
        title="当前接口未返回试卷题目列表"
        description="请在后端实体 Exam 上移除 examQuestions 字段的 @JsonIgnore，以便 GET /api/exams/{id} 返回题目与选项。"
        style="margin-bottom: 16px"
      />
      <template v-else>
        <el-card v-for="eq in sortedQuestions" :key="eq.id" class="qcard" shadow="never">
          <div class="qhead">
            <span class="no">{{ eq.sortOrder }}.</span>
            <span class="content">{{ eq.question?.content }}</span>
            <span class="score">（{{ eq.score }} 分）</span>
          </div>
          <div v-if="eq.question?.type === 'SINGLE_CHOICE'" class="opts">
            <el-radio-group
              v-model="answers[eq.question!.id]"
              class="radio-col"
            >
              <el-radio v-for="opt in choiceOpts(eq.question)" :key="opt.key" :value="opt.key">
                {{ opt.key }}. {{ opt.text }}
              </el-radio>
            </el-radio-group>
          </div>
          <div v-else class="muted">暂不支持该题型在线作答：{{ eq.question?.type }}</div>
        </el-card>
        <div class="footer">
          <el-button type="primary" size="large" :loading="submitting" :disabled="!canSubmit" @click="submit">
            提交答卷
          </el-button>
        </div>
      </template>
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExam, getStudentAnswers, submitExam } from '../../api/exams'
import { getUserId } from '../../utils/auth'
import { formatCountdown, parseBackendDateTime } from '../../utils/datetime'
import { parseChoiceOptions } from '../../utils/options'
import type { Exam, ExamQuestion } from '../../types/models'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const submitting = ref(false)
const exam = ref<Exam | null>(null)
const answers = reactive<Record<number, string>>({})
let timer: ReturnType<typeof setInterval> | null = null
const nowTick = ref(Date.now())

const examId = computed(() => Number(route.params.id))

const sortedQuestions = computed(() => {
  const list = exam.value?.examQuestions ?? []
  return [...list].sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
})

const missingQuestions = computed(() => {
  if (!exam.value) return false
  const list = exam.value.examQuestions
  return !list || list.length === 0
})

const endMs = computed(() => parseBackendDateTime(exam.value?.endTime)?.getTime() ?? 0)

const countdownText = computed(() => {
  const end = endMs.value
  if (!end) return '--:--:--'
  const sec = Math.floor((end - nowTick.value) / 1000)
  return formatCountdown(sec)
})

const canSubmit = computed(() => {
  if (missingQuestions.value) return false
  if (exam.value?.status !== 'ONGOING') return false
  return true
})

function choiceOpts(q: ExamQuestion['question']) {
  if (!q) return []
  return parseChoiceOptions(q.options)
}

async function load() {
  loading.value = true
  try {
    const sid = getUserId()

    // 检查是否已提交过
    if (sid) {
      const submitted = await getStudentAnswers(examId.value, Number(sid))
      if (submitted && submitted.length > 0) {
        ElMessage.info('你已提交过该考试，跳转到成绩页')
        await router.replace(`/student/result/${examId.value}`)
        return
      }
    }

    const data = await getExam(examId.value)
    exam.value = data
    sortedQuestions.value.forEach((eq) => {
      const qid = eq.question?.id
      if (qid && answers[qid] === undefined) answers[qid] = ''
    })
  } finally {
    loading.value = false
  }
}

async function submit() {
  const sid = getUserId()
  if (!sid) {
    ElMessage.error('缺少 studentId，请重新登录并确保后端登录接口返回用户 id')
    return
  }
  try {
    await ElMessageBox.confirm('确定提交？提交后无法修改。', '提示', { type: 'warning' })
  } catch {
    return
  }
  const list = sortedQuestions.value
    .map((eq) => eq.question?.id)
    .filter((id): id is number => id != null)
    .map((questionId) => ({
      questionId,
      answerContent: (answers[questionId] || '').trim(),
    }))
  submitting.value = true
  try {
    await submitExam(examId.value, { studentId: Number(sid), answers: list })
    ElMessage.success('提交成功')
    await router.push(`/student/result/${examId.value}`)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await load()
  timer = setInterval(() => {
    nowTick.value = Date.now()
  }, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 24px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.title {
  font-weight: 600;
  flex: 1;
}
.countdown {
  font-size: 14px;
  color: #606266;
}
.qcard {
  margin-bottom: 12px;
}
.qhead {
  margin-bottom: 12px;
  line-height: 1.6;
}
.no {
  font-weight: 600;
  margin-right: 4px;
}
.score {
  color: #909399;
  font-size: 13px;
}
.radio-col {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}
.muted {
  color: #909399;
  font-size: 13px;
}
.footer {
  margin-top: 24px;
  text-align: center;
}
</style>
