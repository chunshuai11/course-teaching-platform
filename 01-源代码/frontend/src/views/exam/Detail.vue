<template>
  <div v-if="exam.id">
    <BackButton fallback="/exam/list" />
    <div class="page-card">
      <div class="head">
        <h2>{{ exam.title }}
          <el-tag :type="statusType(exam.status)" style="vertical-align: middle">{{ statusName(exam.status) }}</el-tag>
        </h2>
        <el-button v-if="canManage" type="danger" plain @click="remove">删除考试</el-button>
      </div>
      <p class="sub">{{ exam.courseName }} ｜ 时长 {{ exam.duration }} 分钟 ｜ 满分 {{ exam.totalScore }}
        ｜ {{ exam.startTime }} ~ {{ exam.endTime }}</p>
      <p class="sub" v-if="exam.classNames.length">关联班级：<el-tag v-for="n in exam.classNames" :key="n" size="small" style="margin-right: 4px">{{ n }}</el-tag></p>
    </div>

    <div v-if="canManage" class="page-card">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane v-if="canManage" label="考试设置" name="setting">
          <el-form :model="form" label-width="100px" style="max-width: 640px">
            <el-form-item label="考试名称" required><el-input v-model="form.title" /></el-form-item>
            <el-form-item label="课程" required>
              <el-select v-model="form.courseId" style="width: 100%">
                <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="时长(分钟)"><el-input-number v-model="form.duration" :min="1" :max="300" /></el-form-item>
            <el-form-item label="开始时间" required>
              <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
            <el-form-item label="结束时间" required>
              <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
            <el-form-item label="关联班级">
              <el-select v-model="form.classIds" multiple placeholder="不选则为课程全体学生" style="width: 100%">
                <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSetting">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane v-if="canManage" label="题目管理" name="questions">
          <div class="toolbar">
            <el-select v-model="bankTypeId" placeholder="按题型筛选题库" clearable style="width: 160px">
              <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
            </el-select>
            <el-input v-model="bankKeyword" placeholder="搜索题干" clearable style="width: 200px" @keyup.enter="loadBank" />
            <el-button type="primary" @click="loadBank">查询题库</el-button>
          </div>
          <el-table :data="bank" stripe v-loading="bankLoading" @selection-change="s => bankSelection = s">
            <el-table-column type="selection" width="45" />
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="题干" min-width="240">
              <template #default="{ row }"><span v-html="stripHtml(row.stem).slice(0, 60)"></span></template>
            </el-table-column>
            <el-table-column prop="typeName" label="题型" width="90" />
            <el-table-column label="难度" width="80">
              <template #default="{ row }"><el-tag size="small">{{ diffName(row.difficulty) }}</el-tag></template>
            </el-table-column>
          </el-table>
          <div style="margin: 12px 0">
            <el-button type="success" :disabled="!bankSelection.length" @click="addBankQuestions">
              添加到本场考试({{ bankSelection.length }})</el-button>
          </div>
          <el-divider content-position="left">本场考试题目</el-divider>
          <div class="toolbar">
            <span style="color: #909399; font-size: 13px">可在"分值"列直接修改每题分值，改完后点击右侧按钮保存</span>
            <div style="flex: 1" />
            <el-button type="primary" @click="saveAllScores">保存分值调整</el-button>
          </div>
          <el-table :data="exam.questions" stripe>
            <el-table-column type="index" label="#" width="50" />
            <el-table-column label="题干" min-width="300">
              <template #default="{ row }"><span v-html="stripHtml(row.stem).slice(0, 60)"></span></template>
            </el-table-column>
            <el-table-column prop="typeName" label="题型" width="90" />
            <el-table-column label="分值" width="150">
              <template #default="{ row }">
                <el-input-number v-model="row.score" :min="1" :max="100" :precision="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button size="small" type="danger" link @click="removeQuestion(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="canManage" label="考试记录" name="records">
          <el-table :data="records" stripe v-loading="recordsLoading">
            <el-table-column prop="studentNo" label="学号" width="120" />
            <el-table-column prop="studentName" label="姓名" width="100" />
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <el-tag :type="row.status === 'GRADED' ? 'success' : row.status === 'SUBMITTED' ? 'warning' : 'info'">
                  {{ { IN_PROGRESS: '作答中', SUBMITTED: '待批改', GRADED: '已批改' }[row.status] || row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="objectiveScore" label="客观题分" width="100" />
            <el-table-column prop="finalScore" label="总分" width="90" />
            <el-table-column prop="submitTime" label="提交时间" width="170" />
            <el-table-column label="操作" width="170" fixed="right" align="center">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="$router.push('/exam/result/' + row.id)">查看答卷</el-button>
                <el-button v-if="row.status === 'SUBMITTED'" size="small" type="warning" link @click="openGrade(row)">批改</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="canManage" label="成绩分析" name="analysis">
          <div v-if="analysis.examTitle">
            <el-row :gutter="12">
              <el-col :span="4" v-for="c in analysisCards" :key="c.label">
                <div class="a-card">
                  <div class="num">{{ c.value }}</div>
                  <div class="lbl">{{ c.label }}</div>
                </div>
              </el-col>
            </el-row>
            <div style="height: 320px; margin-top: 16px" ref="chartRef" />
            <h4 style="margin-top: 16px">各题得分情况</h4>
            <el-table :data="analysis.perQuestion || []" stripe size="small">
              <el-table-column prop="questionId" label="题号" width="70" />
              <el-table-column prop="stem" label="题干" min-width="260" />
              <el-table-column prop="score" label="分值" width="80" />
              <el-table-column prop="correctCount" label="答对人数" width="100" />
              <el-table-column label="正确率" width="220">
                <template #default="{ row }">
                  <el-progress :percentage="row.accuracy" :format="p => p + '%'" />
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-tab-pane>
      </el-tabs>
    </div>

    <div v-if="!canManage" class="page-card">
      <el-alert v-if="exam.status === 'NOT_STARTED'" type="info" :closable="false"
                :title="`考试将于 ${exam.startTime} 开始，请做好准备`" />
      <el-alert v-else-if="exam.status === 'ENDED' && !exam.myRecord" type="warning" :closable="false"
                title="考试已结束，你未参加本场考试" />
      <el-alert v-else-if="exam.myRecord" type="success" :closable="false" title="你已参加本场考试">
        <el-button v-if="exam.myRecord.finalScore != null" size="small" type="primary" style="margin-left: 12px"
                   @click="$router.push('/exam/result/' + exam.myRecord.id)">查看成绩</el-button>
        <el-button v-else-if="exam.status === 'ENDED'" size="small" type="primary" style="margin-left: 12px"
                   @click="$router.push('/exam/result/' + exam.myRecord.id)">查看答卷</el-button>
      </el-alert>
      <div style="margin-top: 16px">
        <p style="color: #909399">本场考试共 {{ exam.questions.length }} 道题，满分 {{ exam.totalScore }} 分，时长 {{ exam.duration }} 分钟。</p>
        <p style="color: #909399; margin-top: 6px">开考后请从「我的考试」列表点击"开始考试"进入答题，交卷后客观题即时出分。</p>
      </div>
    </div>

    <!-- 批改对话框 -->
    <el-dialog v-model="gradeVisible" title="批改主观题" width="680px" top="5vh">
      <el-alert v-if="gradingRec.objectiveScore != null" type="info" :closable="false"
                :title="`客观题得分：${gradingRec.objectiveScore}`" style="margin-bottom: 12px" />
      <div v-for="(q, i) in gradingQuestions" :key="q.questionId" class="g-item">
        <h4>{{ i + 1 }}. <span v-html="q.stem"></span></h4>
        <p class="g-answer">学生作答：<span v-html="q.myAnswer || '未作答'"></span></p>
        <p v-if="q.answer" class="g-ref">参考答案：{{ q.answer }}</p>
        <div style="margin-top: 6px">
          <span style="margin-right: 8px">得分(满分{{ q.score }})：</span>
          <el-input-number v-model="q.myScore" :min="0" :max="Number(q.score)" :precision="1" size="small" />
        </div>
      </div>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="primary" @click="saveGrade">保存批改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const tab = ref(canManage.value ? 'setting' : 'questions')
const exam = ref({})
const courses = ref([])
const classes = ref([])
const types = ref([])
const form = reactive({ title: '', courseId: null, duration: 60, startTime: null, endTime: null, classIds: [] })
const bank = ref([])
const bankTypeId = ref(null)
const bankKeyword = ref('')
const bankSelection = ref([])
const bankLoading = ref(false)
const records = ref([])
const recordsLoading = ref(false)
const analysis = ref({})
const chartRef = ref(null)
let chart = null
const gradeVisible = ref(false)
const gradingRec = ref({})
const gradingQuestions = ref([])

const statusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已结束' }[s] || s)
const statusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')
const diffName = d => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '-')

const analysisCards = computed(() => {
  const a = analysis.value
  return [
    { label: '应考人数', value: a.studentCount ?? 0 },
    { label: '已提交', value: a.submittedCount ?? 0 },
    { label: '已批改', value: a.gradedCount ?? 0 },
    { label: '平均分', value: a.avgScore ?? 0 },
    { label: '最高分', value: a.maxScore ?? 0 },
    { label: '最低分', value: a.minScore ?? 0 }
  ]
})

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

async function load() {
  exam.value = await request.get(`/exam/${route.params.id}`)
  Object.assign(form, {
    title: exam.value.title,
    courseId: exam.value.courseId,
    duration: exam.value.duration,
    startTime: exam.value.startTime,
    endTime: exam.value.endTime,
    classIds: exam.value.classIds || []
  })
  if (canManage.value && exam.value.courseId) {
    types.value = await request.get('/question/type/list', { params: { courseId: exam.value.courseId } })
  }
  if (!canManage.value && exam.value.status !== 'ENDED' && exam.value.myRecord && exam.value.myRecord.status === 'IN_PROGRESS') {
    router.push('/exam/take/' + exam.value.id)
  }
}

async function saveSetting() {
  await request.put(`/exam/${exam.value.id}`, { ...form, questions: null })
  ElMessage.success('保存成功')
  load()
}

function onTabChange(name) {
  if (name === 'questions') {
    loadBank()
  } else if (name === 'records') {
    loadRecords()
  } else if (name === 'analysis') {
    loadAnalysis()
  }
}

async function loadBank() {
  bankLoading.value = true
  try {
    const data = await request.get('/question/list', {
      params: { courseId: exam.value.courseId, typeId: bankTypeId.value, keyword: bankKeyword.value, page: 1, size: 50 }
    })
    bank.value = data.list
  } finally {
    bankLoading.value = false
  }
}

async function addBankQuestions() {
  const existing = new Set(exam.value.questions.map(q => q.questionId))
  const additions = bankSelection.value.filter(b => !existing.has(b.id)).map(b => ({ questionId: b.id, score: 5 }))
  const questions = [...exam.value.questions, ...additions]
  await request.put(`/exam/${exam.value.id}`, { ...form, questions })
  ElMessage.success(`已添加 ${additions.length} 道题`)
  bankSelection.value = []
  load()
}

async function removeQuestion(row) {
  const questions = exam.value.questions.filter(q => q.questionId !== row.questionId)
  await request.put(`/exam/${exam.value.id}`, { ...form, questions })
  ElMessage.success('已移除')
  load()
}

async function saveAllScores() {
  await request.put(`/exam/${exam.value.id}`, { ...form, questions: exam.value.questions })
  ElMessage.success('分值已更新')
}

async function loadRecords() {
  recordsLoading.value = true
  try {
    records.value = await request.get(`/exam/${exam.value.id}/records`)
  } finally {
    recordsLoading.value = false
  }
}

async function loadAnalysis() {
  analysis.value = await request.get(`/exam/${exam.value.id}/analysis`)
  await nextTick()
  if (chart) chart.dispose()
  chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '成绩分布', left: 'center' },
    tooltip: {},
    xAxis: { type: 'category', data: (analysis.value.distribution || []).map(d => d.range) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      data: (analysis.value.distribution || []).map(d => d.count),
      itemStyle: { color: '#409EFF' },
      barWidth: 40
    }]
  })
}

async function openGrade(row) {
  if (row.status !== 'SUBMITTED') {
    ElMessage.info('学生尚未交卷，暂不能批改')
    return
  }
  const d = await request.get(`/exam/record/${row.id}`)
  gradingRec.value = d
  gradingQuestions.value = (d.questions || []).filter(q => q.myScore == null && q.auto !== true)
    .map(q => ({ ...q, myScore: null }))
  if (!gradingQuestions.value.length) {
    ElMessage.info('该试卷没有需要批改的主观题')
    return
  }
  gradeVisible.value = true
}

async function saveGrade() {
  const scores = gradingQuestions.value.map(q => ({ questionId: q.questionId, score: q.myScore }))
  if (scores.some(s => s.score == null)) {
    ElMessage.warning('请为每道主观题打分')
    return
  }
  await request.post(`/exam/record/${gradingRec.value.id}/grade`, { scores })
  ElMessage.success('批改完成')
  gradeVisible.value = false
  loadRecords()
}

async function remove() {
  await ElMessageBox.confirm('删除该考试及其全部记录？', '警告', { type: 'warning' })
  await request.delete(`/exam/${exam.value.id}`)
  ElMessage.success('删除成功')
  router.push('/exam/list')
}

onMounted(async () => {
  await load()
  const [cs, cl] = await Promise.all([request.get('/course/all'), request.get('/class/all')])
  courses.value = cs
  classes.value = cl
})
</script>

<style scoped>
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sub {
  color: #909399;
  margin-top: 8px;
  line-height: 2;
}
.a-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 14px;
  text-align: center;
}
.a-card .num {
  font-size: 22px;
  font-weight: 700;
  color: #409EFF;
}
.a-card .lbl {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
}
.g-item {
  border-bottom: 1px dashed #e4e7ed;
  padding: 10px 0;
}
.g-answer, .g-ref {
  margin: 6px 0;
  color: #606266;
}
.g-ref {
  color: #909399;
}
</style>
