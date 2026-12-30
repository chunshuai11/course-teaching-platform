<template>
  <div v-if="exam.id">
    <div class="page-card exam-header">
      <div>
        <h2>{{ exam.title }}</h2>
        <p class="sub">满分 {{ exam.totalScore }} ｜ 时长 {{ exam.duration }} 分钟 ｜ 题目 {{ exam.questions.length }} 道</p>
      </div>
      <div class="timer">
        <el-tag type="danger" size="large">剩余时间：{{ remainText }}</el-tag>
      </div>
    </div>

    <div v-for="(q, i) in exam.questions" :key="q.id" class="page-card">
      <h3 style="margin-bottom: 10px">
        {{ i + 1 }}. <span v-html="q.stem"></span>
        <el-tag size="small" style="margin-left: 8px">{{ q.typeName }}</el-tag>
        <el-tag size="small" type="warning" style="margin-left: 4px">{{ q.score }}分</el-tag>
      </h3>

      <!-- 单选题/选择题 -->
      <el-radio-group v-if="isChoice(q.typeName)" v-model="answers[q.questionId]" style="display: flex; flex-direction: column">
        <el-radio v-for="(opt, oi) in parseOptions(q.options)" :key="oi" :value="optLetter(oi)" style="margin: 6px 0; height: auto; white-space: normal">
          {{ opt }}
        </el-radio>
      </el-radio-group>

      <!-- 判断题 -->
      <el-radio-group v-else-if="q.typeName === '判断题'" v-model="answers[q.questionId]">
        <el-radio value="正确">正确</el-radio>
        <el-radio value="错误">错误</el-radio>
      </el-radio-group>

      <!-- 其他 -->
      <el-input v-else v-model="answers[q.questionId]" type="textarea" :rows="3"
                :placeholder="q.typeName === '填空题' ? '多个空请用 | 分隔' : '请输入你的答案'" />
    </div>

    <div class="page-card" style="text-align: center">
      <el-button type="primary" size="large" :loading="submitting" @click="submit">交 卷</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'

const route = useRoute()
const router = useRouter()
const exam = ref({})
const answers = reactive({})
const submitting = ref(false)
const remainSeconds = ref(0)
let timer = null

function isChoice(typeName) {
  return typeName === '单选题' || typeName === '选择题'
}

function optLetter(i) {
  return String.fromCharCode(65 + i)
}

function parseOptions(options) {
  try {
    return JSON.parse(options || '[]')
  } catch {
    return []
  }
}

const remainText = computed(() => {
  const m = Math.floor(remainSeconds.value / 60)
  const s = remainSeconds.value % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})

function tick() {
  if (remainSeconds.value > 0) {
    remainSeconds.value--
  } else {
    clearInterval(timer)
    ElMessageBox.alert('考试时间已到，系统将自动交卷', '提示', {
      callback: () => autoSubmit()
    })
  }
}

async function load() {
  // 重新加载（例如开始考试后再次 load）时先清掉旧定时器，避免双倍倒计时
  if (timer) {
    clearInterval(timer)
    timer = null
  }
  exam.value = await request.get(`/exam/${route.params.id}`)
  // 初始化答案
  for (const q of exam.value.questions) {
    if (answers[q.questionId] == null) {
      answers[q.questionId] = ''
    }
  }
  if (exam.value.myRecord && exam.value.myRecord.startTime) {
    const start = new Date(exam.value.myRecord.startTime.replace(/-/g, '/'))
    let limit = start.getTime() + exam.value.duration * 60000
    const end = new Date((exam.value.endTime || '').replace(/-/g, '/')).getTime()
    if (!Number.isNaN(end)) limit = Math.min(limit, end)
    remainSeconds.value = Math.max(0, Math.floor((limit - Date.now()) / 1000))
  } else {
    const end = new Date(exam.value.endTime.replace(/-/g, '/'))
    remainSeconds.value = Math.max(0, Math.floor((end.getTime() - Date.now()) / 1000))
  }
  timer = setInterval(tick, 1000)
}

async function doSubmit(recordId) {
  const ansList = exam.value.questions.map(q => ({ questionId: q.questionId, answer: answers[q.questionId] || '' }))
  await request.post('/exam/submit', { recordId, answers: ansList })
  ElMessage.success('交卷成功')
  router.push('/exam/result/' + recordId)
}

async function submit() {
  try {
    await ElMessageBox.confirm('确认交卷？交卷后不可修改答案。', '提示', { type: 'warning' })
  } catch {
    return
  }
  if (!exam.value.myRecord) {
    ElMessage.warning('请先开始考试')
    return
  }
  submitting.value = true
  try {
    await doSubmit(exam.value.myRecord.id)
  } finally {
    submitting.value = false
  }
}

async function autoSubmit() {
  if (exam.value.myRecord && exam.value.myRecord.status === 'IN_PROGRESS') {
    try {
      await doSubmit(exam.value.myRecord.id)
    } catch {
      ElMessage.error('自动交卷失败')
    }
  }
}

onMounted(async () => {
  await load()
  // 若无记录则自动开始；未开考等情况由后端拦截提示并返回列表
  if (!exam.value.myRecord) {
    try {
      await request.post(`/exam/${route.params.id}/start`)
      await load()
    } catch (e) {
      router.replace('/exam/list')
      return
    }
  }
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sub {
  color: #909399;
  margin-top: 6px;
}
.timer {
  font-size: 16px;
}
</style>
