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
          <h3 class="side-title"><el-icon><School /></el-icon> 关联班级</h3>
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
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
// 课程管理服务教师角色，管理员只读查看
const canManage = computed(() => ['TEACHER'].includes(store.role))
const isStudent = computed(() => store.role === 'STUDENT')
const data = ref({})
const homeworks = ref([])
const exams = ref([])
const tab = ref('intro')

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

onMounted(async () => {
  const courseId = route.params.id
  const [detail, hw, ex] = await Promise.all([
    request.get(`/course/${courseId}`),
    request.get('/homework/list', { params: { courseId, page: 1, size: 50 } }),
    request.get('/exam/list', { params: { courseId, page: 1, size: 50 } })
  ])
  data.value = detail
  homeworks.value = hw.list
  exams.value = ex.list
})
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
