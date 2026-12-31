<template>
  <div class="dashboard">
    <section class="welcome-banner">
      <div class="welcome-copy">
        <h2 class="w-title">{{ greeting }}，{{ userName }}！</h2>
        <p class="w-sub">
          <span>{{ dateText }}</span>
          <i>·</i>
          <span>{{ subText }}</span>
        </p>
      </div>
      <div class="welcome-art" aria-hidden="true">
        <svg viewBox="0 0 220 90" width="240" xmlns="http://www.w3.org/2000/svg">
          <circle cx="30" cy="70" r="40" fill="rgba(234,244,255,0.07)" />
          <circle cx="200" cy="14" r="30" fill="rgba(234,244,255,0.06)" />
          <path d="M10 60 L110 12 L210 60 L110 108 Z" fill="none" stroke="rgba(235,245,255,0.8)" stroke-width="2.4" stroke-linejoin="round" />
          <path d="M10 60 L110 108 L210 60" fill="none" stroke="rgba(235,245,255,0.4)" stroke-width="1.8" />
          <path d="M110 60 L110 108" stroke="rgba(235,245,255,0.8)" stroke-width="2.4" />
          <circle cx="110" cy="76" r="4.5" fill="#8cc4f4" />
        </svg>
      </div>
    </section>

    <section class="page-card overview-card">
      <div class="section-head">
        <h3 class="section-title">{{ title }}</h3>
        <span class="section-rule" aria-hidden="true"></span>
      </div>
      <div class="stat-grid">
        <div
          v-for="c in cards"
          :key="c.label"
          class="stat-card"
          :class="{ clickable: !!c.to }"
          :style="{ '--accent': c.color }"
          @click="go(c)"
        >
          <div class="stat-top">
            <span class="stat-label">{{ c.label }}</span>
            <span class="stat-icon"><el-icon :size="20"><component :is="c.icon" /></el-icon></span>
          </div>
          <div class="stat-bottom">
            <span class="stat-num">{{ c.value }}</span>
            <span v-if="c.to" class="stat-arrow"><el-icon><ArrowRight /></el-icon></span>
          </div>
        </div>
      </div>
    </section>

    <!-- 教师：待批处理 -->
    <div v-if="role === 'TEACHER'" class="todo-grid">
      <section class="page-card todo-card">
        <div class="panel-head">
          <div class="panel-heading">
            <span class="panel-icon amber"><el-icon><EditPen /></el-icon></span>
            <h3 class="panel-title">待批作业</h3>
          </div>
          <span class="panel-count">{{ (data.pendingHomeworkItems || []).length }}</span>
        </div>
        <el-empty v-if="!(data.pendingHomeworkItems || []).length" description="暂无待批作业" :image-size="64" />
        <div v-for="it in data.pendingHomeworkItems || []" :key="'h' + it.submissionId" class="todo-item"
             @click="$router.push('/homework/detail/' + it.homeworkId)">
          <div class="todo-chip" :style="{ background: chipColor(it.homeworkTitle) }">{{ (it.homeworkTitle || '?').slice(0, 1) }}</div>
          <div class="todo-main">
            <div class="todo-title">{{ it.homeworkTitle }}</div>
            <div class="todo-sub">{{ it.studentName }}（{{ it.studentNo }}）· {{ it.submitTime }}</div>
          </div>
          <el-button size="small" type="warning" link>去批改</el-button>
        </div>
      </section>
      <section class="page-card todo-card">
        <div class="panel-head">
          <div class="panel-heading">
            <span class="panel-icon plum"><el-icon><DocumentChecked /></el-icon></span>
            <h3 class="panel-title">待批试卷</h3>
          </div>
          <span class="panel-count">{{ (data.pendingExamItems || []).length }}</span>
        </div>
        <el-empty v-if="!(data.pendingExamItems || []).length" description="暂无待批试卷" :image-size="64" />
        <div v-for="it in data.pendingExamItems || []" :key="'e' + it.recordId" class="todo-item"
             @click="$router.push('/exam/detail/' + it.examId)">
          <div class="todo-chip" :style="{ background: chipColor(it.examTitle) }">{{ (it.examTitle || '?').slice(0, 1) }}</div>
          <div class="todo-main">
            <div class="todo-title">{{ it.examTitle }}</div>
            <div class="todo-sub">{{ it.studentName }}（{{ it.studentNo }}）· {{ it.submitTime }}</div>
          </div>
          <el-button size="small" type="primary" link>去批改</el-button>
        </div>
      </section>
    </div>

    <!-- 学生：即将截止的作业 -->
    <section v-if="role === 'STUDENT'" class="page-card upcoming-card">
      <div class="panel-head">
        <div class="panel-heading">
          <span class="panel-icon gold"><el-icon><AlarmClock /></el-icon></span>
          <h3 class="panel-title">即将截止的作业</h3>
        </div>
      </div>
      <el-table :data="data.upcomingHomework || []" size="small" empty-text="暂无即将截止的作业">
        <el-table-column prop="title" label="作业标题" show-overflow-tooltip />
        <el-table-column prop="deadline" label="截止时间" width="170" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="$router.push('/homework/detail/' + row.id)">去完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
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
.dashboard {
  padding: 24px 24px 34px;
}

.welcome-banner {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  min-height: 148px;
  padding: 26px 34px;
  overflow: hidden;
  border: 1px solid rgba(151, 192, 232, 0.24);
  border-radius: 22px;
  color: #fffdf5;
  background-color: #0d2a47;
  background-image:
    radial-gradient(circle at 92% 4%, rgba(93, 162, 232, 0.24), transparent 30%),
    radial-gradient(circle at 4% 100%, rgba(70, 133, 194, 0.23), transparent 38%),
    linear-gradient(115deg, #0a213b 0%, #123b61 56%, #1d5584 100%);
  box-shadow: 0 18px 42px rgba(10, 38, 68, 0.24);
}

.welcome-banner::after {
  content: '';
  position: absolute;
  top: -132px;
  right: -46px;
  width: 350px;
  height: 350px;
  border: 1px solid rgba(175, 210, 244, 0.14);
  border-radius: 50%;
  pointer-events: none;
}

.welcome-copy {
  position: relative;
  z-index: 1;
  min-width: 0;
}

.w-title {
  font-family: var(--tpt-serif);
  font-size: clamp(25px, 2.3vw, 33px);
  font-weight: 600;
  letter-spacing: 1.2px;
  line-height: 1.35;
}

.w-sub {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  color: rgba(232, 242, 253, 0.78);
  font-size: 13px;
  letter-spacing: 0.2px;
}

.w-sub i {
  color: #9bc9f4;
  font-style: normal;
}

.welcome-art {
  position: relative;
  z-index: 1;
  flex: none;
  opacity: 0.9;
  filter: drop-shadow(0 8px 16px rgba(0, 0, 0, 0.1));
}

.welcome-art svg {
  display: block;
  width: 240px;
  height: auto;
}

.dashboard .page-card {
  margin: 20px 0;
}

.overview-card {
  padding: 25px 28px 27px;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}

.section-title {
  margin: 0;
  color: #183552;
  font-family: var(--tpt-serif);
  font-size: 21px;
  font-weight: 700;
  letter-spacing: 0.8px;
  line-height: 1.4;
  white-space: nowrap;
}

.section-rule {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, #d8e5f0, rgba(216, 229, 240, 0));
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  position: relative;
  min-width: 0;
  overflow: hidden;
  padding: 17px 18px 15px;
  border: 1px solid #d9e5ef;
  border-radius: 15px;
  color: var(--tpt-ink);
  background: #ffffff;
  box-shadow: 0 6px 16px rgba(22, 51, 79, 0.05);
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.stat-card::after {
  content: '';
  position: absolute;
  right: -28px;
  bottom: -34px;
  width: 108px;
  height: 108px;
  border-radius: 50%;
  background: var(--accent);
  opacity: 0.06;
  pointer-events: none;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  transform: translateY(-3px);
  border-color: #aac3da;
  box-shadow: 0 16px 30px rgba(22, 51, 79, 0.11);
}

.stat-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.stat-num {
  color: #183552;
  font-family: var(--tpt-serif);
  font-size: 30px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.3px;
  font-variant-numeric: tabular-nums;
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  color: var(--accent);
  background: #eef5fc;
  transition: background 0.2s ease, transform 0.2s ease;
}

.stat-card:hover .stat-icon {
  transform: rotate(-3deg);
  background: #e3f0fb;
}

.stat-bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-top: 11px;
}

.stat-label {
  color: #768a9e;
  font-size: 12.5px;
  letter-spacing: 0.3px;
}

.stat-arrow {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  border: 1px solid #d4e1ed;
  border-radius: 50%;
  color: var(--accent);
  font-size: 12px;
  transition: color 0.2s ease, background 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.stat-card.clickable:hover .stat-arrow {
  color: #ffffff;
  background: var(--accent);
  border-color: var(--accent);
  transform: translateX(2px);
}

.todo-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.todo-grid .todo-card {
  margin: 0;
  padding: 22px 24px 18px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.panel-heading {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.panel-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  font-size: 16px;
}

.panel-icon.amber {
  color: #3f80b8;
  background: #edf5fc;
}

.panel-icon.plum {
  color: #617ea8;
  background: #eef2f9;
}

.panel-icon.gold {
  color: #4a86bf;
  background: #edf5fc;
}

.panel-title {
  margin: 0;
  color: #233f57;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.1px;
}

.panel-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 24px;
  padding: 0 9px;
  border-radius: 12px;
  color: #4d6c88;
  background: #eef4fb;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}

.todo-card .el-empty {
  padding: 10px 0 18px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0 -8px;
  padding: 10px 8px;
  border-top: 1px solid #e6eef7;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.18s ease;
}

.todo-item:hover {
  background: #f2f8fd;
}

.todo-chip {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  color: #ffffff;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.todo-main {
  flex: 1;
  min-width: 0;
}

.todo-title {
  color: #243f58;
  font-size: 13.5px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-sub {
  margin-top: 3px;
  color: #8296a8;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upcoming-card {
  padding-bottom: 22px;
}

@media (max-width: 1180px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .dashboard {
    padding: 16px 16px 26px;
  }

  .welcome-banner {
    min-height: auto;
    padding: 23px 24px;
  }

  .welcome-art {
    display: none;
  }

  .todo-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
