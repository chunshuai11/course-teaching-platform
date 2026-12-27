<template>
  <div>
    <div class="welcome-banner">
      <div>
        <h2 class="w-title">{{ greeting }}，{{ userName }}！</h2>
        <p class="w-sub">{{ dateText }} · {{ subText }}</p>
      </div>
      <svg viewBox="0 0 220 90" width="200" xmlns="http://www.w3.org/2000/svg">
        <circle cx="30" cy="70" r="40" fill="rgba(255,255,255,0.12)" />
        <circle cx="200" cy="14" r="30" fill="rgba(255,255,255,0.1)" />
        <path d="M10 60 L110 12 L210 60 L110 108 Z" fill="none" stroke="rgba(255,255,255,0.85)" stroke-width="3" stroke-linejoin="round" />
        <path d="M10 60 L110 108 L210 60" fill="none" stroke="rgba(255,255,255,0.45)" stroke-width="2" />
        <path d="M110 60 L110 108" stroke="rgba(255,255,255,0.85)" stroke-width="3" />
        <circle cx="110" cy="76" r="5" fill="#ffd666" />
      </svg>
    </div>

    <div class="page-card">
      <h3 style="margin-bottom: 16px">{{ title }}</h3>
      <el-row :gutter="16">
        <el-col v-for="c in cards" :key="c.label" :span="6">
          <div class="stat-card" :class="{ clickable: !!c.to }" :style="{ background: c.color }" @click="go(c)">
            <div class="stat-top">
              <div class="stat-num">{{ c.value }}</div>
              <el-icon :size="30" class="stat-icon"><component :is="c.icon" /></el-icon>
            </div>
            <div class="stat-label">
              {{ c.label }}
              <el-icon v-if="c.to" :size="12" style="vertical-align: -1px"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 教师：待批处理 -->
    <el-row v-if="role === 'TEACHER'" :gutter="16" style="margin: 0 16px">
      <el-col :span="12">
        <div class="page-card" style="margin: 0">
          <h3 class="panel-title"><el-icon color="#E6A23C"><EditPen /></el-icon> 待批作业</h3>
          <el-empty v-if="!(data.pendingHomeworkItems || []).length" description="暂无待批作业" :image-size="70" />
          <div v-for="it in data.pendingHomeworkItems || []" :key="'h' + it.submissionId" class="todo-item"
               @click="$router.push('/homework/detail/' + it.homeworkId)">
            <div class="todo-chip" :style="{ background: chipColor(it.homeworkTitle) }">{{ (it.homeworkTitle || '?').slice(0, 1) }}</div>
            <div class="todo-main">
              <div class="todo-title">{{ it.homeworkTitle }}</div>
              <div class="todo-sub">{{ it.studentName }}（{{ it.studentNo }}）· {{ it.submitTime }}</div>
            </div>
            <el-button size="small" type="warning" link>去批改</el-button>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card" style="margin: 0">
          <h3 class="panel-title"><el-icon color="#9C27B0"><DocumentChecked /></el-icon> 待批试卷</h3>
          <el-empty v-if="!(data.pendingExamItems || []).length" description="暂无待批试卷" :image-size="70" />
          <div v-for="it in data.pendingExamItems || []" :key="'e' + it.recordId" class="todo-item"
               @click="$router.push('/exam/detail/' + it.examId)">
            <div class="todo-chip" :style="{ background: chipColor(it.examTitle) }">{{ (it.examTitle || '?').slice(0, 1) }}</div>
            <div class="todo-main">
              <div class="todo-title">{{ it.examTitle }}</div>
              <div class="todo-sub">{{ it.studentName }}（{{ it.studentNo }}）· {{ it.submitTime }}</div>
            </div>
            <el-button size="small" type="primary" link>去批改</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 学生：即将截止的作业 -->
    <div v-if="role === 'STUDENT'" class="page-card">
      <h3 class="panel-title"><el-icon color="#E6A23C"><AlarmClock /></el-icon> 即将截止的作业</h3>
      <el-table :data="data.upcomingHomework || []" size="small" empty-text="暂无即将截止的作业">
        <el-table-column prop="title" label="作业标题" show-overflow-tooltip />
        <el-table-column prop="deadline" label="截止时间" width="170" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="$router.push('/homework/detail/' + row.id)">去完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const role = computed(() => store.role)
const userName = computed(() => (store.user && (store.user.realName || store.user.username)) || '')
const data = ref({})
const title = computed(() => (role.value === 'ADMIN' ? '平台数据总览' : role.value === 'TEACHER' ? '教学工作台' : '我的学习看板'))

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const dateText = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()]
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week}`
})
const subText = computed(() => ({
  ADMIN: '平台运行平稳，各模块数据一目了然',
  TEACHER: '用心备课，轻松掌握每一份作业与考试',
  STUDENT: '每天进步一点点，AI助教伴你学习'
}[role.value] || ''))

const CHIP_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0', '#00BCD4', '#FF9800', '#5C7CFA']

function chipColor(name) {
  const s = name || ''
  let h = 0
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 997
  return CHIP_COLORS[h % CHIP_COLORS.length]
}

const cards = computed(() => {
  const d = data.value
  if (role.value === 'ADMIN') {
    return [
      { label: '教师数', value: d.teacherCount ?? 0, color: '#409EFF', icon: 'User', to: '/admin/users' },
      { label: '学生数', value: d.studentCount ?? 0, color: '#67C23A', icon: 'Avatar', to: '/admin/users' },
      { label: '课程数', value: d.courseCount ?? 0, color: '#E6A23C', icon: 'Notebook', to: '/course/list' },
      { label: '班级数', value: d.classCount ?? 0, color: '#F56C6C', icon: 'School', to: '/class/list' }
    ]
  }
  if (role.value === 'TEACHER') {
    return [
      { label: '我的课程', value: d.courseCount ?? 0, color: '#409EFF', icon: 'Notebook', to: '/course/list' },
      { label: '题库题目', value: d.questionCount ?? 0, color: '#67C23A', icon: 'Files', to: '/question/index' },
      { label: '布置作业', value: d.homeworkCount ?? 0, color: '#E6A23C', icon: 'EditPen', to: '/homework/list' },
      { label: '组织考试', value: d.examCount ?? 0, color: '#F56C6C', icon: 'DocumentChecked', to: '/exam/list' },
      { label: '实验项目', value: d.experimentCount ?? 0, color: '#9C27B0', icon: 'Monitor', to: '/experiment/list' },
      { label: '待批作业', value: d.pendingHomeworkCount ?? 0, color: '#FF9800', icon: 'Warning', to: '/homework/list' },
      { label: '待批试卷', value: d.pendingExamCount ?? 0, color: '#00BCD4', icon: 'Stamp', to: '/exam/list' },
      { label: '学生人数', value: d.studentCount ?? 0, color: '#909399', icon: 'Avatar', to: '/class/list' }
    ]
  }
  return [
    { label: '课程数', value: d.courseCount ?? 0, color: '#409EFF', icon: 'Notebook', to: '/course/list' },
    { label: '作业总数', value: d.homeworkTotal ?? 0, color: '#67C23A', icon: 'EditPen', to: '/homework/list' },
    { label: '待完成作业', value: d.homeworkPending ?? 0, color: '#E6A23C', icon: 'Clock', to: '/homework/list' },
    { label: '已完成作业', value: d.homeworkDone ?? 0, color: '#F56C6C', icon: 'CircleCheck', to: '/homework/list' },
    { label: '作业平均分', value: d.avgHomeworkScore ?? '-', color: '#9C27B0', icon: 'TrendCharts', to: '/homework/list' },
    { label: '实验通过数', value: (d.experimentPassCount ?? 0) + '/' + (d.experimentSubmitCount ?? 0), color: '#00BCD4', icon: 'Monitor', to: '/experiment/list' },
    { label: 'AI会话数', value: d.aiSessionCount ?? 0, color: '#FF9800', icon: 'ChatDotRound', to: '/ai/chat' },
    { label: '待截止作业', value: (d.upcomingHomework || []).length, color: '#909399', icon: 'AlarmClock', to: '/homework/list' }
  ]
})

function go(c) {
  if (c.to) {
    router.push(c.to)
  }
}

onMounted(async () => {
  data.value = await request.get('/stats/dashboard')
})
</script>

<style scoped>
.welcome-banner {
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
.w-title {
  font-size: 20px;
  font-weight: 600;
}
.w-sub {
  margin-top: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
}
.stat-card {
  border-radius: 10px;
  color: #fff;
  padding: 18px 20px;
  margin-bottom: 12px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}
.stat-card.clickable {
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.15s;
}
.stat-card.clickable:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.16);
}
.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.stat-num {
  font-size: 28px;
  font-weight: 700;
}
.stat-icon {
  opacity: 0.85;
}
.stat-label {
  margin-top: 8px;
  font-size: 13px;
  opacity: 0.92;
}
.panel-title {
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}
.todo-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 8px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.15s;
}
.todo-item:hover {
  background: #f5f7fa;
}
.todo-chip {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.todo-main {
  flex: 1;
  min-width: 0;
}
.todo-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.todo-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
