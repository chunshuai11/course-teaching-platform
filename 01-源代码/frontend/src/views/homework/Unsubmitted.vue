<template>
  <div v-if="data.id">
    <BackButton fallback="/homework/list" />
    <div class="banner">
      <div class="banner-left">
        <h2 class="banner-title">{{ data.title }}</h2>
        <div class="banner-meta">
          <span class="meta-item"><el-icon><Notebook /></el-icon>{{ data.courseName }}</span>
          <span class="meta-item"><el-icon><School /></el-icon>{{ data.className }}</span>
          <span class="meta-item"><el-icon><Calendar /></el-icon>截止时间：{{ data.deadline }}</span>
          <span class="meta-item"><el-icon><EditPen /></el-icon>已提交 {{ data.submittedCount }}/{{ data.studentCount }}</span>
        </div>
      </div>
      <el-button plain @click="$router.push('/homework/detail/' + data.id)">返回作业详情</el-button>
    </div>

    <div class="page-card" style="margin: 16px 16px 0">
      <h3 class="panel-title">未提交学生（{{ (data.unsubmitted || []).length }}人）</h3>
      <div v-if="(data.unsubmitted || []).length" class="unsub-chips">
        <div v-for="u in data.unsubmitted" :key="u.studentId" class="unsub-chip">
          <span class="chip-avatar" :style="{ background: chipColor(u.realName) }">{{ (u.realName || '?').slice(0, 1) }}</span>
          <span class="chip-name">{{ u.realName }}</span>
          <span class="chip-no">{{ u.studentNo }}</span>
        </div>
      </div>
      <el-empty v-else description="全班学生均已提交，太棒了！" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'

const route = useRoute()
const router = useRouter()
const data = ref({})

const CHIP_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0', '#00BCD4', '#FF9800', '#5C7CFA']

function chipColor(name) {
  const s = name || ''
  let h = 0
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 997
  return CHIP_COLORS[h % CHIP_COLORS.length]
}

onMounted(async () => {
  data.value = await request.get(`/homework/${route.params.id}`)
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
  flex-wrap: wrap;
}
.banner-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 10px;
}
.banner-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.92);
}
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.panel-title {
  font-size: 15px;
}
.unsub-chips {
  margin-top: 14px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.unsub-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px 6px 6px;
  background: #f7f9fc;
  border: 1px solid #e4e7ed;
  border-radius: 22px;
  transition: all 0.15s;
}
.unsub-chip:hover {
  border-color: #409EFF;
  background: #ecf5ff;
}
.chip-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: #fff;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.chip-name {
  font-size: 14px;
  color: #303133;
}
.chip-no {
  font-size: 12px;
  color: #909399;
}
</style>
