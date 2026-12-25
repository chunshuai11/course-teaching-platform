<template>
  <div class="login-page">
    <div class="login-box">
      <div class="login-left">
        <div class="illust">
          <svg viewBox="0 0 360 220" width="320" xmlns="http://www.w3.org/2000/svg">
            <circle cx="300" cy="30" r="46" fill="rgba(255,255,255,0.08)" />
            <circle cx="40" cy="180" r="60" fill="rgba(255,255,255,0.07)" />
            <circle cx="330" cy="180" r="26" fill="rgba(255,255,255,0.1)" />
            <!-- 学士帽 -->
            <g transform="translate(70,18)">
              <path d="M0 40 L60 12 L120 40 L60 68 Z" fill="#ffd666" />
              <path d="M0 40 L60 68 L120 40" fill="none" stroke="#e6a23c" stroke-width="2" />
              <path d="M60 68 L60 96" stroke="#e6a23c" stroke-width="4" stroke-linecap="round" />
              <circle cx="60" cy="100" r="6" fill="#ffd666" stroke="#e6a23c" stroke-width="2" />
              <path d="M120 40 L150 26 L150 58 L120 40 Z" fill="#ffd666" />
            </g>
            <!-- 打开的书 -->
            <g transform="translate(40,130)">
              <path d="M0 30 Q35 8 70 30 L70 62 Q35 40 0 62 Z" fill="#ffffff" opacity="0.95" />
              <path d="M70 30 Q105 8 140 30 L140 62 Q105 40 70 62 Z" fill="#d9ecff" opacity="0.95" />
              <path d="M0 30 Q35 8 70 30 L70 62 Q35 40 0 62 Z" fill="none" stroke="#409EFF" stroke-width="2" />
              <path d="M70 30 Q105 8 140 30 L140 62 Q105 40 70 62 Z" fill="none" stroke="#409EFF" stroke-width="2" />
              <line x1="70" y1="30" x2="70" y2="62" stroke="#409EFF" stroke-width="2" />
              <line x1="14" y1="38" x2="56" y2="48" stroke="#b3cff2" stroke-width="2" />
              <line x1="14" y1="48" x2="56" y2="58" stroke="#b3cff2" stroke-width="2" />
              <line x1="84" y1="48" x2="126" y2="38" stroke="#b3cff2" stroke-width="2" />
              <line x1="84" y1="58" x2="126" y2="48" stroke="#b3cff2" stroke-width="2" />
            </g>
            <!-- 上升箭头 -->
            <g transform="translate(240,120)">
              <path d="M10 90 L55 35 L100 90" fill="none" stroke="#67C23A" stroke-width="6" stroke-linecap="round" stroke-linejoin="round" />
              <path d="M55 35 L55 8" stroke="#67C23A" stroke-width="6" stroke-linecap="round" />
              <path d="M40 22 L55 8 L70 22" fill="none" stroke="#67C23A" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" />
            </g>
            <text x="220" y="200" font-size="15" fill="rgba(255,255,255,0.75)" font-family="Microsoft YaHei">AI 赋能 · 智慧教学</text>
          </svg>
        </div>
        <h1>课程智慧教学平台</h1>
        <p class="slogan">让教与学更高效、更智能</p>
        <ul class="features">
          <li><el-icon><CircleCheck /></el-icon>九大教学模块 · 三角色协作</li>
          <li><el-icon><CircleCheck /></el-icon>AI助教 · 知识图谱 · 在线评测</li>
          <li><el-icon><CircleCheck /></el-icon>题库组卷 · 自动判分 · 成绩分析</li>
        </ul>
      </div>
      <div class="login-right">
        <h2 class="form-title">{{ tab === 'login' ? '欢迎登录' : '教师注册' }}</h2>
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
          <div class="form-extra">
            <el-checkbox v-model="remember">记住用户名</el-checkbox>
          </div>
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
import { User, Lock, Postcard, Message, CircleCheck } from '@element-plus/icons-vue'
import request from '../api/request'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const tab = ref('login')
const loading = ref(false)
const regLoading = ref(false)
const remember = ref(localStorage.getItem('tpt_remember') === '1')
const form = reactive({
  username: remember.value ? (localStorage.getItem('tpt_username') || '') : '',
  password: ''
})
const regForm = reactive({ username: '', realName: '', password: '', email: '' })

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await request.post('/auth/login', form)
    if (remember.value) {
      localStorage.setItem('tpt_username', form.username)
      localStorage.setItem('tpt_remember', '1')
    } else {
      localStorage.removeItem('tpt_username')
      localStorage.removeItem('tpt_remember')
    }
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
  width: 880px;
  min-height: 540px;
  background: #fff;
  border-radius: 14px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
}
.login-left {
  flex: 1.1;
  background: linear-gradient(180deg, #001529, #003a70 70%, #00509e);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 30px;
}
.illust {
  margin-bottom: 8px;
}
.login-left h1 {
  font-size: 24px;
  margin-bottom: 8px;
  letter-spacing: 2px;
}
.slogan {
  color: #a8c6e8;
  margin-bottom: 26px;
  font-size: 14px;
}
.features {
  list-style: none;
  width: 100%;
}
.features li {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #cfe0f5;
  font-size: 13px;
  margin: 8px 0;
}
.login-right {
  width: 420px;
  padding: 34px 40px;
}
.form-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 6px;
}
.form-extra {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.tips {
  margin-top: 12px;
  font-size: 12px;
  line-height: 1.8;
}
</style>
