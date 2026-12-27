<template>
  <div v-if="data.id">
    <BackButton fallback="/homework/list" />
    <div class="page-card">
      <div class="head">
        <div>
          <h2>{{ data.title }}
            <el-tag :type="statusType(data.status)" style="vertical-align: middle">{{ statusName(data.status) }}</el-tag>
          </h2>
          <p class="sub">
            {{ data.courseName }} ｜ {{ data.className }} ｜ 截止时间：{{ data.deadline || '-' }}
          </p>
        </div>
        <div v-if="isStudent">
          <el-button type="primary" size="small" @click="$router.push('/ai/chat?analyze=' + data.id)">AI解析本作业</el-button>
        </div>
      </div>
      <div v-if="data.knowledgePoints && data.knowledgePoints.length" style="margin-top: 10px">
        <span style="color: #909399; margin-right: 8px">涉及知识点：</span>
        <el-tag v-for="kp in data.knowledgePoints" :key="kp.id" type="info" style="margin-right: 6px">{{ kp.name }}</el-tag>
      </div>
    </div>

    <div class="page-card">
      <h3>作业要求</h3>
      <div class="rich-html" style="margin-top: 10px" v-html="data.content || '暂无内容'" />
    </div>

    <!-- 学生：我的提交 -->
    <div v-if="isStudent" class="page-card">
      <h3>我的提交</h3>
      <!-- 已提交内容(若有) -->
      <template v-if="data.mySubmission">
        <el-descriptions :column="2" style="margin: 12px 0">
          <el-descriptions-item label="提交时间">{{ data.mySubmission.submitTime }}</el-descriptions-item>
          <el-descriptions-item label="得分">
            <el-tag v-if="data.mySubmission.score != null" type="success" size="large">{{ data.mySubmission.score }}</el-tag>
            <el-tag v-else type="warning">待批改</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="教师评语" :span="2">{{ data.mySubmission.comment || '暂无评语' }}</el-descriptions-item>
        </el-descriptions>
        <h4>已提交内容</h4>
        <div class="rich-html" style="margin-top: 8px" v-html="data.mySubmission.content || '<p style=\'color:#c0c4cc\'>（仅提交了附件）</p>'" />
        <div v-if="(data.myAttachments || []).length" style="margin-top: 10px">
          <h4>已提交附件</h4>
          <div class="attach-list">
            <div v-for="(f, i) in data.myAttachments" :key="i" class="attach-item">
              <el-icon color="#409EFF"><Document /></el-icon>
              <a :href="f.url" target="_blank" class="attach-name">{{ f.name }}</a>
              <span class="attach-size">{{ fmtSize(f.size) }}</span>
            </div>
          </div>
        </div>
      </template>

      <!-- 未开始 -->
      <el-alert v-if="data.status === 'NOT_STARTED'" type="info" :closable="false" title="作业尚未开始，开始后可在下方填写提交" style="margin-top: 12px" />
      <!-- 已截止且未提交 -->
      <el-alert v-else-if="data.status === 'ENDED' && !data.mySubmission" type="warning" :closable="false" title="作业已截止，你未提交该作业" style="margin-top: 12px" />

      <!-- 进行中：始终可以提交/重新提交 -->
      <template v-if="data.status === 'IN_PROGRESS'">
        <el-divider content-position="left">{{ data.mySubmission ? '重新提交' : '填写作业' }}</el-divider>
        <RichEditor v-model="submitContent" />
        <div class="attach-row" style="margin-top: 12px">
          <el-upload multiple :show-file-list="false" :http-request="doUpload" :disabled="uploading">
            <el-button :icon="Paperclip" :loading="uploading">上传附件</el-button>
          </el-upload>
          <span class="attach-tip">支持多个附件，单个不超过20MB；附件与文字内容至少填写一项</span>
        </div>
        <div v-if="attachList.length" class="attach-list">
          <div v-for="(f, i) in attachList" :key="i" class="attach-item">
            <el-icon color="#409EFF"><Document /></el-icon>
            <span class="attach-name">{{ f.name }}</span>
            <span class="attach-size">{{ fmtSize(f.size) }}</span>
            <el-icon class="attach-del" title="移除" @click="attachList.splice(i, 1)"><Close /></el-icon>
          </div>
        </div>
        <div style="margin-top: 14px; display: flex; align-items: center; gap: 12px">
          <el-button type="primary" :loading="submitting" @click="submit">
            {{ data.mySubmission ? '重新提交' : '提交作业' }}</el-button>
          <span class="attach-tip">截止时间 {{ data.deadline }} 前可多次提交，重新提交后原成绩清零等待重新批改</span>
        </div>
      </template>
    </div>

    <!-- 教师：批改列表 -->
    <div v-else class="page-card">
      <h3>提交情况（{{ data.submittedCount }}/{{ data.studentCount }}）</h3>
      <div v-if="(data.unsubmitted || []).length" class="unsub-panel">
        <div class="unsub-head">
          <el-icon color="#E6A23C" :size="16"><WarningFilled /></el-icon>
          <span class="unsub-title">未提交学生</span>
          <span class="unsub-count">{{ data.unsubmitted.length }} 人</span>
        </div>
        <div class="unsub-chips">
          <div v-for="u in data.unsubmitted" :key="u.studentId" class="unsub-chip">
            <span class="chip-avatar" :style="{ background: chipColor(u.realName) }">{{ (u.realName || '?').slice(0, 1) }}</span>
            <span class="chip-name">{{ u.realName }}</span>
            <span class="chip-no">{{ u.studentNo }}</span>
          </div>
        </div>
      </div>
      <el-table :data="data.submissions || []" stripe style="margin-top: 12px">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column label="提交内容" min-width="200">
          <template #default="{ row }">
            <span v-html="stripHtml(row.content).slice(0, 80)"></span>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="165">
          <template #default="{ row }">{{ row.submitTime }}</template>
        </el-table-column>
        <el-table-column label="迟交" width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.late" type="danger" size="small">迟交</el-tag>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="得分" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.score != null" type="success">{{ row.score }}</el-tag>
            <el-tag v-else type="warning">待批改</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openGrade(row)">批改</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!(data.submissions || []).length" description="暂无学生提交" />
    </div>

    <!-- 批改对话框 -->
    <el-dialog v-model="gradeVisible" title="批改作业" width="640px">
      <el-descriptions :column="2" size="small">
        <el-descriptions-item label="学生">{{ grading.studentName }}（{{ grading.studentNo }}）</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ grading.submitTime }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 12px 0 8px">提交内容</h4>
      <div class="rich-html grade-content" v-html="grading.content || '<p style=\'color:#c0c4cc\'>（仅提交了附件）</p>'" />
      <div v-if="(grading.attachments || []).length" style="margin-top: 10px">
        <h4>提交附件</h4>
        <div class="attach-list">
          <div v-for="(f, i) in grading.attachments" :key="i" class="attach-item">
            <el-icon color="#409EFF"><Document /></el-icon>
            <a :href="f.url" target="_blank" class="attach-name">{{ f.name }}</a>
            <span class="attach-size">{{ fmtSize(f.size) }}</span>
          </div>
        </div>
      </div>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="得分">
          <el-input-number v-model="grading.score" :min="0" :max="100" :precision="1" />
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="grading.comment" type="textarea" :rows="3" placeholder="填写评语" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="primary" @click="saveGrade">提交批改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Paperclip, Document, Close, WarningFilled } from '@element-plus/icons-vue'
import request from '../../api/request'
import RichEditor from '../../components/RichEditor.vue'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
const isStudent = computed(() => store.role === 'STUDENT')
const data = ref({})
const submitContent = ref('')
const submitting = ref(false)
const uploading = ref(false)
const attachList = ref([])
const gradeVisible = ref(false)
const grading = reactive({ id: null, studentName: '', studentNo: '', submitTime: '', content: '', attachments: [], score: null, comment: '' })

const CHIP_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0', '#00BCD4', '#FF9800', '#5C7CFA']

function chipColor(name) {
  const s = name || ''
  let h = 0
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 997
  return CHIP_COLORS[h % CHIP_COLORS.length]
}

function fmtSize(size) {
  if (size == null) return ''
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / 1024 / 1024).toFixed(1) + ' MB'
}

async function doUpload({ file }) {
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const res = await request.post('/file/upload', fd)
    if (res && res.length) {
      attachList.value.push(...res)
      ElMessage.success('附件上传成功')
    }
  } finally {
    uploading.value = false
  }
}

const statusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已截止' }[s] || s)
const statusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

async function load() {
  data.value = await request.get(`/homework/${route.params.id}`)
}

async function submit() {
  if (!stripHtml(submitContent.value).trim() && !attachList.value.length) {
    ElMessage.warning('请填写提交内容或上传附件')
    return
  }
  submitting.value = true
  try {
    await request.post('/homework/submit', {
      homeworkId: Number(route.params.id),
      content: submitContent.value,
      attachments: attachList.value.length ? JSON.stringify(attachList.value) : null
    })
    ElMessage.success('提交成功')
    load()
  } finally {
    submitting.value = false
  }
}

function openGrade(row) {
  Object.assign(grading, {
    id: row.id,
    studentName: row.studentName,
    studentNo: row.studentNo,
    submitTime: row.submitTime,
    content: row.content,
    attachments: row.attachments || [],
    score: row.score,
    comment: row.comment || ''
  })
  gradeVisible.value = true
}

async function saveGrade() {
  if (grading.score == null) {
    ElMessage.warning('请填写得分')
    return
  }
  await request.post('/homework/grade', { submissionId: grading.id, score: grading.score, comment: grading.comment })
  ElMessage.success('批改完成')
  gradeVisible.value = false
  load()
}

onMounted(load)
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
}
.grade-content {
  max-height: 200px;
  overflow: auto;
  background: #fafafa;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 10px;
}
.unsub-panel {
  margin-top: 12px;
  padding: 14px 16px;
  background: #fff;
  border: 1px solid #f0e2c8;
  border-radius: 10px;
}
.unsub-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.unsub-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
.unsub-count {
  font-size: 12px;
  color: #b88230;
  background: #fdf6ec;
  border-radius: 10px;
  padding: 2px 10px;
}
.unsub-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.unsub-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px 4px 4px;
  background: #f7f9fc;
  border: 1px solid #e4e7ed;
  border-radius: 20px;
}
.chip-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.chip-name {
  font-size: 13px;
  color: #303133;
}
.chip-no {
  font-size: 12px;
  color: #909399;
}
.attach-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.attach-tip {
  font-size: 12px;
  color: #909399;
}
.attach-list {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.attach-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 6px 10px;
  max-width: 560px;
}
.attach-name {
  color: #409EFF;
  text-decoration: none;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}
.attach-size {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}
.attach-del {
  cursor: pointer;
  color: #909399;
  flex-shrink: 0;
}
</style>
