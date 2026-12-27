<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="module" placeholder="全部模块" clearable style="width: 150px">
        <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索操作人/动作/详情" clearable style="width: 240px" @keyup.enter="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex: 1" />
      <span style="font-size: 12px; color: #909399">设置筛选条件后点击"查询"查看日志</span>
    </div>

    <el-table v-if="searched" :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" align="center" />
      <el-table-column prop="createdAt" label="操作时间" width="165" />
      <el-table-column prop="username" label="操作人" width="120" show-overflow-tooltip />
      <el-table-column label="角色" width="90" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="roleTag(row.role)">{{ roleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="module" label="模块" width="95" align="center" />
      <el-table-column prop="action" label="操作" width="105" align="center" />
      <el-table-column prop="detail" label="详情" min-width="240" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="125" show-overflow-tooltip />
    </el-table>
    <el-pagination v-if="searched" style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                   :page-size="15" :current-page="page" @current-change="p => { page = p; load() }" />
    <el-empty v-if="!searched" description="设置筛选条件后点击「查询」查看操作日志" :image-size="100" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '../../api/request'

const modules = ['认证', '用户管理', '课程管理', '班级管理', '题库管理', '作业管理', '考试管理', '实验管理']
const list = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const module = ref('')
const keyword = ref('')
const searched = ref(false)

const roleName = r => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[r] || '-')
const roleTag = r => ({ ADMIN: 'danger', TEACHER: 'primary', STUDENT: 'success' }[r] || 'info')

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
  searched.value = true
  load()
}

function reset() {
  module.value = ''
  keyword.value = ''
  page.value = 1
  list.value = []
  total.value = 0
  searched.value = false
}
</script>
