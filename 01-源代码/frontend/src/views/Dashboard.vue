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
          <div class="stat-card" :style="{ background: c.color }">
            <div class="stat-top">
              <div class="stat-num">{{ c.value }}</div>
              <el-icon :size="30" class="stat-icon"><component :is="c.icon" /></el-icon>
            </div>
            <div class="stat-label">{{ c.label }}</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 管理员：课程统计 -->
    <div v-if="role === 'ADMIN'" class="page-card">
      <h3 style="margin-bottom: 12px">课程资源统计</h3>
      <el-table :data="data.courseStats || []" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="questionCount" label="题目数" width="100" />
        <el-table-column prop="homeworkCount" label="作业数" width="100" />
        <el-table-column prop="examCount" label="考试数" width="100" />
      </el-table>
    </div>

    <!-- 教师：最近作业与待办 -->
    <div v-if="role === 'TEACHER'" class="page-card">
      <h3 style="margin-bottom: 12px">最近布置的作业</h3>
      <el-table :data="data.recentHomework || []" stripe>
        <el-table-column prop="title" label="作业标题" />
        <el-table-column label="提交情况" width="200">
          <template #default="{ row }">
            <el-progress :percentage="totalPercent(row)" :format="() => row.submittedCount + '/' + row.totalCount" />
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="180" />
      </el-table>
      <el-alert v-if="(data.pendingHomeworkCount || 0) > 0" style="margin-top: 12px" type="warning" :closable="false"
                :title="`有 ${data.pendingHomeworkCount} 份作业待批改，${data.pendingExamCount} 份试卷待批改`" />
    </div>

    <!-- 学生：即将截止的作业 -->
    <div v-if="role === 'STUDENT'" class="page-card">
      <h3 style="margin-bottom: 12px">即将截止的作业</h3>
      <el-table :data="data.upcomingHomework || []" stripe>
        <el-table-column prop="title" label="作业标题" />
        <el-table-column prop="deadline" label="截止时间" width="200" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push('/homework/detail/' + row.id)">去完成</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!(data.upcomingHomework || []).length" description="暂无即将截止的作业" :image-size="60" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '../api/request'
import { useUserStore } from '../store/user'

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

const cards = computed(() => {
  const d = data.value
  if (role.value === 'ADMIN') {
    return [
      { label: '教师数', value: d.teacherCount ?? 0, color: '#409EFF', icon: 'User' },
      { label: '学生数', value: d.studentCount ?? 0, color: '#67C23A', icon: 'Avatar' },
      { label: '课程数', value: d.courseCount ?? 0, color: '#E6A23C', icon: 'Notebook' },
      { label: '班级数', value: d.classCount ?? 0, color: '#F56C6C', icon: 'School' },
      { label: '题目数', value: d.questionCount ?? 0, color: '#909399', icon: 'Files' },
      { label: '作业数', value: d.homeworkCount ?? 0, color: '#9C27B0', icon: 'EditPen' },
      { label: '考试数', value: d.examCount ?? 0, color: '#00BCD4', icon: 'DocumentChecked' },
      { label: 'AI会话数', value: d.aiSessionCount ?? 0, color: '#FF9800', icon: 'ChatDotRound' }
    ]
  }
  if (role.value === 'TEACHER') {
    return [
      { label: '我的课程', value: d.courseCount ?? 0, color: '#409EFF', icon: 'Notebook' },
      { label: '题库题目', value: d.questionCount ?? 0, color: '#67C23A', icon: 'Files' },
      { label: '布置作业', value: d.homeworkCount ?? 0, color: '#E6A23C', icon: 'EditPen' },
      { label: '组织考试', value: d.examCount ?? 0, color: '#F56C6C', icon: 'DocumentChecked' },
      { label: '实验项目', value: d.experimentCount ?? 0, color: '#9C27B0', icon: 'Monitor' },
      { label: '待批作业', value: d.pendingHomeworkCount ?? 0, color: '#FF9800', icon: 'Warning' },
      { label: '待批试卷', value: d.pendingExamCount ?? 0, color: '#00BCD4', icon: 'Stamp' },
      { label: '学生人数', value: d.studentCount ?? 0, color: '#909399', icon: 'Avatar' }
    ]
  }
  return [
    { label: '课程数', value: d.courseCount ?? 0, color: '#409EFF', icon: 'Notebook' },
    { label: '作业总数', value: d.homeworkTotal ?? 0, color: '#67C23A', icon: 'EditPen' },
    { label: '待完成作业', value: d.homeworkPending ?? 0, color: '#E6A23C', icon: 'Clock' },
    { label: '已完成作业', value: d.homeworkDone ?? 0, color: '#F56C6C', icon: 'CircleCheck' },
    { label: '作业平均分', value: d.avgHomeworkScore ?? '-', color: '#9C27B0', icon: 'TrendCharts' },
    { label: '实验通过数', value: (d.experimentPassCount ?? 0) + '/' + (d.experimentSubmitCount ?? 0), color: '#00BCD4', icon: 'Monitor' },
    { label: 'AI会话数', value: d.aiSessionCount ?? 0, color: '#FF9800', icon: 'ChatDotRound' },
    { label: '待截止作业', value: (d.upcomingHomework || []).length, color: '#909399', icon: 'AlarmClock' }
  ]
})

function totalPercent(row) {
  if (!row.totalCount) return 0
  return Math.round((row.submittedCount / row.totalCount) * 100)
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
  border-radius: 8px;
  color: #fff;
  padding: 18px 20px;
  margin-bottom: 12px;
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
</style>
