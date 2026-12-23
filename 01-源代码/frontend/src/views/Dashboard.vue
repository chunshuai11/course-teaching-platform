<template>
  <div>
    <div class="page-card">
      <h3 style="margin-bottom: 16px">{{ title }}</h3>
      <el-row :gutter="16">
        <el-col v-for="c in cards" :key="c.label" :span="6">
          <div class="stat-card" :style="{ background: c.color }">
            <div class="stat-num">{{ c.value }}</div>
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
const data = ref({})
const title = computed(() => (role.value === 'ADMIN' ? '平台数据总览' : role.value === 'TEACHER' ? '教学工作台' : '我的学习看板'))

const cards = computed(() => {
  const d = data.value
  if (role.value === 'ADMIN') {
    return [
      { label: '教师数', value: d.teacherCount ?? 0, color: '#409EFF' },
      { label: '学生数', value: d.studentCount ?? 0, color: '#67C23A' },
      { label: '课程数', value: d.courseCount ?? 0, color: '#E6A23C' },
      { label: '班级数', value: d.classCount ?? 0, color: '#F56C6C' },
      { label: '题目数', value: d.questionCount ?? 0, color: '#909399' },
      { label: '作业数', value: d.homeworkCount ?? 0, color: '#9C27B0' },
      { label: '考试数', value: d.examCount ?? 0, color: '#00BCD4' },
      { label: 'AI会话数', value: d.aiSessionCount ?? 0, color: '#FF9800' }
    ]
  }
  if (role.value === 'TEACHER') {
    return [
      { label: '我的课程', value: d.courseCount ?? 0, color: '#409EFF' },
      { label: '题库题目', value: d.questionCount ?? 0, color: '#67C23A' },
      { label: '布置作业', value: d.homeworkCount ?? 0, color: '#E6A23C' },
      { label: '组织考试', value: d.examCount ?? 0, color: '#F56C6C' },
      { label: '实验项目', value: d.experimentCount ?? 0, color: '#9C27B0' },
      { label: '待批作业', value: d.pendingHomeworkCount ?? 0, color: '#FF9800' },
      { label: '待批试卷', value: d.pendingExamCount ?? 0, color: '#00BCD4' },
      { label: '学生人数', value: d.studentCount ?? 0, color: '#909399' }
    ]
  }
  return [
    { label: '课程数', value: d.courseCount ?? 0, color: '#409EFF' },
    { label: '作业总数', value: d.homeworkTotal ?? 0, color: '#67C23A' },
    { label: '待完成作业', value: d.homeworkPending ?? 0, color: '#E6A23C' },
    { label: '已完成作业', value: d.homeworkDone ?? 0, color: '#F56C6C' },
    { label: '作业平均分', value: d.avgHomeworkScore ?? '-', color: '#9C27B0' },
    { label: '实验通过数', value: (d.experimentPassCount ?? 0) + '/' + (d.experimentSubmitCount ?? 0), color: '#00BCD4' },
    { label: 'AI会话数', value: d.aiSessionCount ?? 0, color: '#FF9800' },
    { label: '待截止作业', value: (d.upcomingHomework || []).length, color: '#909399' }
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
.stat-card {
  border-radius: 8px;
  color: #fff;
  padding: 20px;
  margin-bottom: 12px;
}
.stat-num {
  font-size: 30px;
  font-weight: 700;
}
.stat-label {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.9;
}
</style>
