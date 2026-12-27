<template>
  <div>
    <div class="page-card">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="按课程名称/编号搜索" clearable style="width: 260px" @keyup.enter="load" />
        <el-select v-model="status" placeholder="课程状态" clearable style="width: 140px">
          <el-option label="开课中" value="OPEN" />
          <el-option label="已结课" value="CLOSED" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <div style="flex: 1" />
        <el-button v-if="canManage" type="success" @click="$router.push('/course/edit')">创建课程</el-button>
      </div>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column width="64" align="center">
          <template #default="{ row }">
            <div class="course-avatar" :style="{ background: avatarColor(row.name) }">{{ firstChar(row.name) }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="课程名称" min-width="180" />
        <el-table-column prop="code" label="课程编号" width="120" />
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column prop="studentCount" label="学生数" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'OPEN' ? 'success' : 'info'">{{ row.status === 'OPEN' ? '开课中' : '已结课' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="$router.push('/course/detail/' + row.id)">详情</el-button>
            <template v-if="canEditRow(row)">
              <el-button size="small" @click="$router.push('/course/edit/' + row.id)">编辑</el-button>
              <el-button size="small" :type="row.status === 'OPEN' ? 'warning' : 'success'"
                         @click="toggleStatus(row)">{{ row.status === 'OPEN' ? '结课' : '开课' }}</el-button>
              <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
            </template>
            <el-tag v-else-if="canManage" type="warning" size="small" effect="dark">非本人课程 · 只读</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!list.length && !loading" description="暂无课程" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const store = useUserStore()
// 课程管理服务教师角色，管理员只读查看
const canManage = computed(() => ['TEACHER'].includes(store.role))

function canEditRow(row) {
  return canManage.value && row.teacherId === store.user?.id
}
const list = ref([])
const loading = ref(false)
const keyword = ref('')
const status = ref('')

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/course/list', { params: { keyword: keyword.value, status: status.value } })
  } finally {
    loading.value = false
  }
}

const AVATAR_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0', '#00BCD4', '#FF9800', '#5C7CFA']

function firstChar(name) {
  return (name || '?').trim().slice(0, 1)
}

function reset() {
  keyword.value = ''
  status.value = ''
  load()
}

function avatarColor(name) {
  const s = name || ''
  let h = 0
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 997
  return AVATAR_COLORS[h % AVATAR_COLORS.length]
}

async function toggleStatus(row) {
  await request.put(`/course/${row.id}/status`, { status: row.status === 'OPEN' ? 'CLOSED' : 'OPEN' })
  ElMessage.success('操作成功')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`删除课程「${row.name}」将同时删除其下所有题目、作业、考试、实验等数据，确认删除？`, '警告', { type: 'warning' })
  await request.delete(`/course/${row.id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.course-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
