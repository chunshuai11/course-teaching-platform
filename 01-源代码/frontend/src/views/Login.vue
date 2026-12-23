<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-left">
        <h1>课程智慧教学平台</h1>
        <p>用户管理 · 课程管理 · 班级管理 · 作业管理 · AI助教</p>
        <p>题型题库 · 考试管理 · 知识图谱 · 实验在线评测</p>
      </div>
      <div class="login-right">
        <el-tabs v-model="tab" stretch>
          <el-tab-pane label="登录" name="login" />
          <el-tab-pane label="教师注册" name="register" />
        </el-tabs>
        <el-form v-if="tab === 'login'" :model="form" size="large" @keyup.enter="onLogin">
          <el-form-item>
            <el-input v-model="form.username" placeholder="用户名 / 学号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="onLogin">登 录</el-button>
        </el-form>
        <el-form v-else :model="regForm" size="large">
          <el-form-item>
            <el-input v-model="regForm.username" placeholder="用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.realName" placeholder="姓名" :prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.password" type="password" placeholder="密码(至少6位)" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.email" placeholder="邮箱(选填)" :prefix-icon="Message" />
          </el-form-item>
          <el-button type="success" size="large" style="width: 100%" :loading="regLoading" @click="onRegister">注 册</el-button>
        </el-form>
        <div class="tips">
          <el-alert type="info" :closable="false">
            <p>演示账号：</p>
            <p>管理员 admin / admin123</p>
            <p>教师 teacher1 / 123456</p>
            <p>学生 2024010101 / 123456</p>
          </el-alert>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard, Message } from '@element-plus/icons-vue'
import request from '../api/request'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const tab = ref('login')
const loading = ref(false)
const regLoading = ref(false)
const form = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', realName: '', password: '', email: '' })

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await request.post('/auth/login', form)
    store.setLogin(data.token, data.user)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}

async function onRegister() {
  if (!regForm.username || !regForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  regLoading.value = true
  try {
    await request.post('/auth/register', regForm)
    ElMessage.success('注册成功，请登录')
    tab.value = 'login'
    form.username = regForm.username
    form.password = ''
  } finally {
    regLoading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #409eff 100%);
}
.login-box {
  width: 820px;
  min-height: 460px;
  background: #fff;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
.login-left {
  flex: 1;
  background: linear-gradient(180deg, #001529, #003a70);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px;
}
.login-left h1 {
  font-size: 26px;
  margin-bottom: 20px;
}
.login-left p {
  margin: 6px 0;
  color: #a8c6e8;
}
.login-right {
  width: 400px;
  padding: 30px 40px;
}
.tips {
  margin-top: 12px;
  font-size: 12px;
  line-height: 1.8;
}
</style>
