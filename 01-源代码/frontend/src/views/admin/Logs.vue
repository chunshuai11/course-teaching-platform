<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="module" placeholder="全部模块" clearable style="width: 150px" @change="reload">
        <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索操作人/动作/详情" clearable style="width: 240px" @keyup.enter="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
      <div style="flex: 1" />
      <el-button @click="reload">刷新</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="createdAt" label="时间" width="170" />
      <el-table-column prop="username" label="操作人" width="130">
        <template #default="{ row }">
          <span>{{ row.username || '-' }}</span>
          <el-tag size="small" style="margin-left: 6px">{{ roleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="module" label="模块" width="100" />
      <el-table-column prop="action" label="操作" width="110" />
      <el-table-column prop="detail" label="详情" min-width="260">
        <template #default="{ row }"><span style="color: #606266">{{ row.detail || '-' }}</span></template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="130" />
    </el-table>
    <el-pagination style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                   :page-size="15" :current-page="page" @current-change="p => { page = p; load() }" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '../../api/request'

const modules = ['认证', '用户管理', '课程管理', '班级管理', '题库管理', '作业管理', '考试管理', '实验管理']
const list = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const module = ref('')
const keyword = ref('')

const roleName = r => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[r] || r || '')

async function load() {
  loading.value = true
  try {
    const data = await request.get('/log/list', {
      params: { module: module.value || null, keyword: keyword.value || null, page: page.value, size: 15 }
    })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

onMounted(load)
</script>
