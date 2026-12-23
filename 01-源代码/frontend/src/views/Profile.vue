<template>
  <div style="max-width: 800px; margin: 0 auto">
    <div class="page-card">
      <h3>个人信息</h3>
      <el-form :model="profile" label-width="90px" style="margin-top: 16px; max-width: 460px">
        <el-form-item label="用户名">
          <el-input v-model="profile.username" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-tag>{{ roleName }}</el-tag>
        </el-form-item>
        <el-form-item v-if="profile.role === 'STUDENT'" label="学号">
          <el-input v-model="profile.studentNo" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="profile.realName" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profile.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="profile.phone" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveProfile">保存信息</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="page-card">
      <h3>修改密码</h3>
      <el-form :model="pwdForm" label-width="90px" style="margin-top: 16px; max-width: 460px">
        <el-form-item label="原密码" required>
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" required>
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="changePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../api/request'
import { useUserStore } from '../store/user'

const store = useUserStore()
const profile = reactive({})
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const roleName = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[store.role]))

async function load() {
  const me = await request.get('/auth/me')
  Object.assign(profile, me)
}

async function saveProfile() {
  await request.put('/auth/profile', {
    realName: profile.realName,
    email: profile.email,
    phone: profile.phone
  })
  const me = await request.get('/auth/me')
  store.setUser(me)
  ElMessage.success('保存成功')
}

async function changePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  await request.put('/auth/password', {
    oldPassword: pwdForm.oldPassword,
    newPassword: pwdForm.newPassword
  })
  ElMessage.success('密码修改成功')
  Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
}

onMounted(load)
</script>
