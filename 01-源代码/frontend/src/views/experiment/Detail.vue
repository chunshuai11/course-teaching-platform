<template>
  <div v-if="data.id">
    <BackButton fallback="/experiment/list" />
    <div class="page-card">
      <h2>{{ data.title }}</h2>
      <p class="sub">{{ data.courseName }} ｜ 语言：{{ data.language }} ｜ 时限：{{ data.timeLimitMs }}ms</p>
      <div v-if="data.knowledgePoints && data.knowledgePoints.length" style="margin-top: 8px">
        <span style="color: #909399; margin-right: 8px">涉及知识点：</span>
        <el-tag v-for="kp in data.knowledgePoints" :key="kp.id" type="info" style="margin-right: 6px">{{ kp.name }}</el-tag>
      </div>
      <div class="rich-html" style="margin-top: 12px" v-html="data.description || ''" />
      <h4 style="margin-top: 14px">测试用例</h4>
      <el-table :data="testCases" size="small" style="margin-top: 8px; max-width: 640px" border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column label="输入" min-width="160">
          <template #default="{ row }"><code>{{ row.input }}</code></template>
        </el-table-column>
        <el-table-column label="期望输出" min-width="160">
          <template #default="{ row }"><code>{{ row.expected }}</code></template>
        </el-table-column>
      </el-table>
    </div>

    <div class="page-card">
      <h3>代码编辑器</h3>
      <div style="margin-top: 10px">
        <el-input v-model="code" type="textarea" :rows="14" class="code-editor" spellcheck="false"
                  placeholder="在此编写 Java 代码，要求包含 public class Main" />
      </div>
      <div style="margin-top: 12px">
        <el-button type="primary" :loading="running" @click="run(false)">编译运行</el-button>
        <el-button v-if="isStudent" type="success" :loading="running" @click="run(true)">提交评测</el-button>
        <el-button @click="code = data.starterCode || ''">重置模板</el-button>
      </div>
    </div>

    <div v-if="result" ref="resultRef" class="page-card">
      <h3>评测结果</h3>
      <el-alert :type="resultType(result.status)" :closable="false" style="margin: 10px 0">
        <template #title>
          <b>{{ resultStatusText(result) }}</b>
          <span v-if="result.total"> 通过 {{ result.passed }}/{{ result.total }} 组，得分 {{ result.score }}</span>
        </template>
      </el-alert>
      <pre v-if="result.compileOk === false" class="err-box">{{ result.compileMessage }}</pre>
      <el-table v-if="result.cases && result.cases.length" :data="result.cases" size="small" border>
        <el-table-column prop="index" label="#" width="50" />
        <el-table-column label="输入" min-width="130">
          <template #default="{ row }"><code>{{ row.input }}</code></template>
        </el-table-column>
        <el-table-column label="期望输出" min-width="130">
          <template #default="{ row }"><code>{{ row.expected }}</code></template>
        </el-table-column>
        <el-table-column label="实际输出" min-width="150">
          <template #default="{ row }"><code>{{ row.actual || '' }}</code></template>
        </el-table-column>
        <el-table-column label="结果" width="90">
          <template #default="{ row }">
            <el-tag :type="row.pass ? 'success' : 'danger'" size="small">{{ row.pass ? '通过' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="error" label="说明" min-width="180" />
        <el-table-column prop="timeMs" label="耗时(ms)" width="100" />
      </el-table>
    </div>

    <div class="page-card">
      <h3>提交记录</h3>
      <el-table :data="data.submissions || []" stripe size="small" style="margin-top: 10px">
        <el-table-column v-if="!isStudent" prop="studentName" label="学生" width="110" />
        <el-table-column v-if="!isStudent" prop="studentNo" label="学号" width="110" />
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PASS' ? 'success' : row.status === 'COMPILE_ERROR' ? 'danger' : 'warning'" size="small">
              {{ statusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="得分" width="80" />
        <el-table-column prop="submitTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="viewSubmissionResult(row)">查看结果</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!(data.submissions || []).length" description="暂无提交记录" :image-size="60" />
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
const isStudent = computed(() => store.role === 'STUDENT')
const data = ref({})
const code = ref('')
const running = ref(false)
const result = ref(null)
const resultRef = ref(null)

const testCases = computed(() => {
  try {
    return JSON.parse(data.value.testCases || '[]')
  } catch {
    return []
  }
})

const statusName = s => ({
  PASS: '全部通过', FAIL: '部分通过', COMPILE_ERROR: '编译错误',
  RUNTIME_ERROR: '运行错误', NO_CASES: '无测试用例', SYSTEM_ERROR: '系统错误'
}[s] || s)

function resultType(status) {
  return { PASS: 'success', COMPILE_ERROR: 'error', RUNTIME_ERROR: 'error', SYSTEM_ERROR: 'error' }[status] || 'warning'
}

function resultStatusText(r) {
  if (r.compileOk === false) return `编译失败：${r.compileMessage}`
  return statusName(r.status)
}

async function load() {
  data.value = await request.get(`/experiment/${route.params.id}`)
  if (!code.value) {
    code.value = data.value.starterCode || ''
  }
}

async function run(save) {
  if (!code.value.trim()) {
    ElMessage.warning('请先编写代码')
    return
  }
  running.value = true
  try {
    result.value = await request.post(`/experiment/${route.params.id}/run`, { code: code.value, save })
    if (save) {
      ElMessage.success('提交完成')
      load()
    }
  } finally {
    running.value = false
  }
}

async function viewSubmissionResult(row) {
  if (!row.result) {
    ElMessage.info('该提交没有详细评测结果')
    return
  }
  try {
    result.value = typeof row.result === 'string' ? JSON.parse(row.result) : row.result
  } catch (e) {
    ElMessage.error('评测结果数据格式异常')
    return
  }
  await nextTick()
  if (resultRef.value) {
    resultRef.value.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

onMounted(load)
</script>

<style scoped>
.sub {
  color: #909399;
  margin-top: 6px;
}
.code-editor :deep(textarea) {
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
}
.err-box {
  background: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
  padding: 10px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
