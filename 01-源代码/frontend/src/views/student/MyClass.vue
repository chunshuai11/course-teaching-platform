<template>
  <div v-if="classes.length">
    <el-row :gutter="16" style="margin: 16px">
      <el-col :span="7">
        <div class="page-card" style="margin: 0">
          <h3 class="side-head">我的班级</h3>
          <div v-for="c in classes" :key="c.id" class="cls-card" :class="{ active: c.id === currentId }" @click="select(c)">
            <div class="cls-name">{{ c.name }}</div>
            <div class="cls-sub">{{ c.grade }} · {{ c.major || '未填专业' }} · {{ c.studentCount }}人</div>
          </div>
        </div>
      </el-col>
      <el-col :span="17">
        <div class="page-card" style="margin: 0" v-if="detail">
          <div class="detail-head">
            <h3>{{ detail.name }}</h3>
            <el-tag type="primary" effect="plain">{{ detail.grade || '未分年级' }}</el-tag>
          </div>
          <el-descriptions :column="3" border style="margin-top: 14px">
            <el-descriptions-item label="年级">{{ detail.grade || '-' }}</el-descriptions-item>
            <el-descriptions-item label="专业">{{ detail.major || '-' }}</el-descriptions-item>
            <el-descriptions-item label="班主任">{{ detail.headTeacherName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="成立时间">{{ (detail.createdAt || '').slice(0, 10) || '-' }}</el-descriptions-item>
            <el-descriptions-item label="班级人数">{{ detail.studentCount }} 人</el-descriptions-item>
            <el-descriptions-item label="关联课程">
              {{ (detail.courses || []).map(c => c.name).join('、') || '-' }}
            </el-descriptions-item>
          </el-descriptions>
          <h4 style="margin: 18px 0 8px">本班同学名单（{{ detail.classmates?.length || 0 }}人）</h4>
          <el-table :data="detail.classmates || []" size="small" stripe empty-text="暂无同学">
            <el-table-column type="index" label="#" width="55" align="center" />
            <el-table-column prop="studentNo" label="学号" width="150" />
            <el-table-column prop="realName" label="姓名" width="140" />
            <el-table-column prop="email" label="邮箱" min-width="180" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
  <div v-else class="page-card" style="margin: 16px">
    <el-empty description="你还没有加入任何班级，请联系班主任或教师" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '../../api/request'

const classes = ref([])
const currentId = ref(null)
const detail = ref(null)

async function load() {
  classes.value = await request.get('/class/my')
  if (classes.value.length) {
    await select(classes.value[0])
  }
}

async function select(c) {
  currentId.value = c.id
  detail.value = await request.get(`/class/my/${c.id}`)
}

onMounted(load)
</script>

<style scoped>
.side-head {
  margin-bottom: 12px;
}
.cls-card {
  padding: 12px 14px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  margin-bottom: 10px;
  transition: all 0.15s;
}
.cls-card:hover {
  border-color: #409EFF;
}
.cls-card.active {
  border-color: #409EFF;
  background: #ecf5ff;
}
.cls-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
.cls-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.detail-head {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>
