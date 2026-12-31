<template>
  <div v-if="data.id">
    <BackButton fallback="/course/list" />
    <!-- 头部横幅 -->
    <div class="banner">
      <div class="banner-left">
        <h2 class="banner-title">
          {{ data.name }}
          <el-tag :type="data.status === 'OPEN' ? 'success' : 'info'" effect="dark" size="small" style="vertical-align: 3px">
            {{ data.status === 'OPEN' ? '开课中' : '已结课' }}</el-tag>
        </h2>
        <div class="banner-meta">
          <span class="meta-item"><el-icon><Tickets /></el-icon>课程编号：{{ data.code || '-' }}</span>
          <span class="meta-item"><el-icon><User /></el-icon>授课教师：{{ data.teacherName || '-' }}</span>
          <span class="meta-item"><el-icon><Calendar /></el-icon>创建时间：{{ (data.createdAt || '').slice(0, 10) }}</span>
        </div>
      </div>
      <el-button v-if="canManage" type="primary" plain class="banner-btn" @click="$router.push('/course/edit/' + data.id)">
        编辑课程</el-button>
    </div>

    <el-row :gutter="16" class="body">
      <!-- 左侧：介绍/大纲/历史记录 -->
      <el-col :span="16">
        <div class="page-card">
          <el-tabs v-model="tab">
            <el-tab-pane label="课程介绍" name="intro">
              <div class="rich-html tab-body" v-html="data.intro || '<p style=\'color:#c0c4cc\'>暂无介绍</p>'" />
            </el-tab-pane>
            <el-tab-pane label="课程大纲" name="outline">
              <div class="rich-html tab-body" v-html="data.outline || '<p style=\'color:#c0c4cc\'>暂无大纲</p>'" />
            </el-tab-pane>
            <el-tab-pane label="历史作业" name="homework">
              <el-table :data="homeworks" size="small" empty-text="暂无作业">
                <el-table-column prop="title" label="作业名称" min-width="170" show-overflow-tooltip />
                <el-table-column prop="deadline" label="截止时间" width="160" />
                <el-table-column label="状态" width="85" align="center">
                  <template #default="{ row }">
                    <el-tag size="small" :type="hwStatusType(row.status)">{{ hwStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column v-if="isStudent" label="我的成绩" width="85" align="center">
                  <template #default="{ row }">
                    <template v-if="row.mySubmitted">
                      <span v-if="row.myScore != null" class="score-ok">{{ row.myScore }}</span>
                      <el-tag v-else size="small" type="warning">待批改</el-tag>
                    </template>
                    <span v-else style="color: #c0c4cc">未提交</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ row }">
                    <el-button size="small" type="primary" link @click="$router.push('/homework/detail/' + row.id)">查看</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="历史考试" name="exam">
              <el-table :data="exams" size="small" empty-text="暂无考试">
                <el-table-column prop="title" label="考试名称" min-width="150" show-overflow-tooltip />
                <el-table-column prop="startTime" label="开始时间" width="160" />
                <el-table-column label="状态" width="85" align="center">
                  <template #default="{ row }">
                    <el-tag size="small" :type="examStatusType(row.status)">{{ examStatusName(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column v-if="isStudent" label="我的成绩" width="85" align="center">
                  <template #default="{ row }">
                    <span v-if="row.myRecord && row.myRecord.finalScore != null" class="score-ok">{{ row.myRecord.finalScore }}</span>
                    <el-tag v-else-if="row.myRecord" size="small" type="warning">待批改</el-tag>
                    <span v-else style="color: #c0c4cc">未参加</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ row }">
                    <el-button v-if="canManage" size="small" type="primary" link @click="$router.push('/exam/detail/' + row.id)">管理</el-button>
                    <el-button v-else-if="row.myRecord" size="small" type="primary" link
                               @click="$router.push('/exam/result/' + row.myRecord.id)">查看</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>

      <!-- 右侧：关联班级 + 资源统计 -->
      <el-col :span="8">
        <div class="page-card side-card">
          <div class="side-head">
            <h3 class="side-title"><el-icon><School /></el-icon> 关联班级</h3>
            <el-button v-if="canManage && (data.classes || []).length" size="small" type="primary" link
                       @click="openImport">批量导入学生</el-button>
          </div>
          <el-table :data="data.classes || []" size="small" empty-text="暂未关联班级">
            <el-table-column prop="name" label="班级" show-overflow-tooltip />
            <el-table-column prop="studentCount" label="人数" width="60" align="center" />
          </el-table>
        </div>
        <div class="page-card side-card">
          <h3 class="side-title"><el-icon><DataAnalysis /></el-icon> 资源统计</h3>
          <div class="stat-grid">
            <div v-for="s in statItems" :key="s.label" class="stat-tile" :class="{ clickable: !!s.to }"
                 :style="{ background: s.bg }" @click="goStat(s)">
              <el-icon :size="22" :color="s.color"><component :is="s.icon" /></el-icon>
              <div>
                <div class="stat-num">{{ s.value }}</div>
                <div class="stat-label">{{ s.label }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="importVisible" title="批量导入学生名单" width="620px">
      <el-alert type="info" :closable="false" style="margin-bottom: 12px">
        <p>先选择本课程的关联班级，每行一条学生信息：<b>学号,姓名</b>（逗号/中文逗号/Tab 分隔）。</p>
        <p>未建立账号的学生自动创建，默认密码 <b>123456</b>。</p>
      </el-alert>
      <el-form label-width="90px">
        <el-form-item label="目标班级" required>
          <el-select v-model="importClassId" placeholder="选择本课程关联的班级" style="width: 100%">
            <el-option v-for="c in (data.classes || [])" :key="c.id"
                       :label="`${c.grade || ''}${c.name}`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生名单" required>
          <el-input v-model="importText" type="textarea" :rows="8" placeholder="2024010101,张伟" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :loading="importing" @click="doImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
// 课程管理服务教师角色，管理员只读查看；其他教师的课程也只读
const canManage = computed(() => store.role === 'TEACHER'
  && data.value.teacherId != null && data.value.teacherId === store.user?.id)
const isStudent = computed(() => store.role === 'STUDENT')
const data = ref({})
const homeworks = ref([])
const exams = ref([])
const tab = ref('intro')
const importVisible = ref(false)
const importClassId = ref(null)
const importText = ref('')
const importing = ref(false)

const hwStatusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已截止' }[s] || s)
const hwStatusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')
const examStatusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已结束' }[s] || s)
const examStatusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')

const statItems = computed(() => {
  const s = data.value.stats || {}
  const base = [
      { label: '章节', value: s.chapterCount ?? 0, icon: 'Collection', color: '#409EFF', bg: '#ecf5ff', to: '/knowledge/index' },
      { label: '知识点', value: s.pointCount ?? 0, icon: 'Share', color: '#67C23A', bg: '#f0f9eb', to: '/knowledge/index' },
      { label: '题目', value: s.questionCount ?? 0, icon: 'Files', color: '#E6A23C', bg: '#fdf6ec', to: '/question/index' },
      { label: '作业', value: s.homeworkCount ?? 0, icon: 'EditPen', color: '#F56C6C', bg: '#fef0f0', to: '/homework/list' },
      { label: '考试', value: s.examCount ?? 0, icon: 'DocumentChecked', color: '#9C27B0', bg: '#f4ebf9', to: '/exam/list' },
      { label: '实验', value: s.experimentCount ?? 0, icon: 'Monitor', color: '#00BCD4', bg: '#e8f8fb', to: '/experiment/list' }
  ]
  // 学生无题库管理页；管理员全部只读，均不可跳转
  if (isStudent.value) {
    return base.map(x => (x.label === '题目' ? { ...x, to: '' } : x))
  }
  if (!canManage.value) {
    return base.map(x => ({ ...x, to: '' }))
  }
  return base
})

function goStat(s) {
  if (s.to && data.value.id) {
    router.push(`${s.to}?courseId=${data.value.id}`)
  }
}

async function loadAll() {
  const courseId = route.params.id
  const [detail, hw, ex] = await Promise.all([
    request.get(`/course/${courseId}`),
    request.get('/homework/list', { params: { courseId, page: 1, size: 50 } }),
    request.get('/exam/list', { params: { courseId, page: 1, size: 50 } })
  ])
  data.value = detail
  homeworks.value = hw.list
  exams.value = ex.list
}

onMounted(loadAll)

function openImport() {
  importClassId.value = (data.value.classes || []).length ? data.value.classes[0].id : null
  importText.value = ''
  importVisible.value = true
}

async function doImport() {
  if (!importClassId.value) {
    ElMessage.warning('请选择本课程关联的班级')
    return
  }
  const rows = importText.value.split(/\r?\n/).map(l => l.trim()).filter(Boolean).map(line => {
    const parts = line.split(/[,，\t]/).map(s => s.trim())
    return { studentNo: parts[0] || '', name: parts[1] || '' }
  })
  if (!rows.length) {
    ElMessage.warning('请输入学生名单')
    return
  }
  importing.value = true
  try {
    const res = await request.post(`/class/${importClassId.value}/importStudents`, { rows })
    if (res.failed && res.failed.length) {
      const lines = res.failed.map(f => `· ${f.studentNo}（${f.name}）：${f.reason}`).join('\n')
      await ElMessageBox.alert(
        `成功导入：新建账号 ${res.created} 个，加入班级 ${res.added} 人。\n\n以下 ${res.failed.length} 条未导入：\n\n${lines}`,
        '导入结果', { confirmButtonText: '知道了' })
    } else {
      ElMessage.success(`导入完成：新建账号 ${res.created} 个，加入班级 ${res.added} 人`)
    }
    importVisible.value = false
    importText.value = ''
    await loadAll()
  } finally {
    importing.value = false
  }
}
</script>

<style scoped>
.banner {
  margin: 16px 16px 0;
  padding: 22px 28px;
  border-radius: 10px;
  background: linear-gradient(100deg, #3b7fe0 0%, #4a9eff 55%, #36cfc9 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
.banner-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 10px;
}
.banner-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 26px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.92);
}
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.banner-btn {
  flex-shrink: 0;
}
.body {
  margin: 16px 16px 0;
}
.tab-body {
  min-height: 220px;
  padding: 4px 2px;
  line-height: 1.8;
}
.side-card {
  margin-bottom: 16px;
}
.side-title {
  font-size: 15px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #303133;
}
.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 12px;
}
.side-head .side-title {
  margin-bottom: 0;
}
.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.stat-tile {
  border-radius: 8px;
  padding: 12px 10px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.stat-tile.clickable {
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.15s;
}
.stat-tile.clickable:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.stat-num {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}
.stat-label {
  font-size: 12px;
  color: #909399;
}
.score-ok {
  color: #67c23a;
  font-weight: 600;
}
</style>
