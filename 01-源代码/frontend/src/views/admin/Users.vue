<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 140px">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="教师" value="TEACHER" />
        <el-option label="学生" value="STUDENT" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="搜索用户名/姓名/学号" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex: 1" />
      <el-button type="success" @click="openCreate">新增教师</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" width="140" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="roleTag(row.role)">{{ roleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="studentNo" label="学号" width="140" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.role !== 'ADMIN'" size="small" :type="row.status === 1 ? 'warning' : 'success'"
                     @click="toggleStatus(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
          <el-button v-if="row.role !== 'ADMIN'" size="small" type="primary" @click="openReset(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.page" @current-change="p => { query.page = p; load() }" />

    <el-dialog v-model="createVisible" title="新增教师" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名" required><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="密码" required><el-input v-model="form.password" show-password /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="createTeacher">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resetVisible" title="重置密码" width="420px">
      <el-alert type="warning" :closable="false" style="margin-bottom: 12px">
        <p>将把用户 <b>{{ resetForm.username }}</b> 的密码重置为默认密码 <b>123456</b>，确定继续？</p>
      </el-alert>
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" @click="doReset">确定重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, role: '', keyword: '' })
const createVisible = ref(false)
const resetVisible = ref(false)
const form = reactive({ username: '', realName: '', password: '', email: '' })
const resetForm = reactive({ id: null, username: '' })

const roleName = r => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[r] || r)
const roleTag = r => ({ ADMIN: 'danger', TEACHER: 'primary', STUDENT: 'success' }[r] || 'info')

async function load() {
  loading.value = true
  try {
    const data = await request.get('/user/list', { params: query })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  query.role = ''
  query.keyword = ''
  query.page = 1
  load()
}

function openCreate() {
  Object.assign(form, { username: '', realName: '', password: '', email: '' })
  createVisible.value = true
}

async function createTeacher() {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  await request.post('/user/teacher', form)
  ElMessage.success('创建成功')
  createVisible.value = false
  load()
}

async function toggleStatus(row) {
  await request.put('/user/status', { id: row.id, status: row.status === 1 ? 0 : 1 })
  ElMessage.success('操作成功')
  load()
}

function openReset(row) {
  resetForm.id = row.id
  resetForm.username = row.username
  resetVisible.value = true
}

async function doReset() {
  const res = await request.put('/user/resetPassword', { id: resetForm.id })
  ElMessage.success(`重置成功，新密码为 ${res.newPassword}`)
  resetVisible.value = false
}

onMounted(load)
</script>
