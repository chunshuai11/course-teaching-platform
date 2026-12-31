<template>
  <main class="login-page">
    <section class="login-card">
      <header class="brand-head">
        <div class="brand-mark"><el-icon><Reading /></el-icon></div>
        <div class="brand-text">
          <strong>课程智慧教学平台</strong>
          <span>教学 · 学习 · 管理</span>
        </div>
      </header>

      <div class="auth-tabs" role="tablist" aria-label="登录或注册">
        <button
          type="button"
          role="tab"
          class="auth-tab"
          :class="{ active: tab === 'login' }"
          :aria-selected="tab === 'login'"
          @click="tab = 'login'"
        >
          登录
        </button>
        <button
          type="button"
          role="tab"
          class="auth-tab"
          :class="{ active: tab === 'register' }"
          :aria-selected="tab === 'register'"
          @click="tab = 'register'"
        >
          教师注册
        </button>
      </div>

      <div class="auth-heading">
        <h2>{{ tab === 'login' ? '欢迎登录' : '注册教师账号' }}</h2>
        <p>{{ tab === 'login' ? '使用平台账号进入教学工作台' : '填写基本信息，注册后即可登录使用' }}</p>
      </div>

      <el-form v-if="tab === 'login'" :model="form" class="auth-form" @keyup.enter="onLogin">
        <div class="field">
          <label for="login-username">账号</label>
          <el-input
            id="login-username"
            v-model="form.username"
            size="large"
            placeholder="用户名 / 学号"
            :prefix-icon="User"
            autocomplete="username"
          />
        </div>
        <div class="field">
          <label for="login-password">密码</label>
          <el-input
            id="login-password"
            v-model="form.password"
            type="password"
            size="large"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            autocomplete="current-password"
          />
        </div>
        <div class="form-extra">
          <el-checkbox v-model="remember">记住用户名</el-checkbox>
          <span class="form-hint">忘记密码请联系管理员</span>
        </div>
        <el-button class="submit-btn" size="large" :loading="loading" @click="onLogin">
          登 录
          <el-icon v-if="!loading"><ArrowRight /></el-icon>
        </el-button>
      </el-form>

      <el-form v-else :model="regForm" class="auth-form" @keyup.enter="onRegister">
        <div class="field-row">
          <div class="field">
            <label for="reg-username">用户名</label>
            <el-input
              id="reg-username"
              v-model="regForm.username"
              size="large"
              placeholder="登录用户名"
              :prefix-icon="User"
              autocomplete="username"
            />
          </div>
          <div class="field">
            <label for="reg-real-name">姓名</label>
            <el-input
              id="reg-real-name"
              v-model="regForm.realName"
              size="large"
              placeholder="真实姓名"
              :prefix-icon="Postcard"
              autocomplete="name"
            />
          </div>
        </div>
        <div class="field">
          <label for="reg-password">密码</label>
          <el-input
            id="reg-password"
            v-model="regForm.password"
            type="password"
            size="large"
            placeholder="至少 6 位"
            :prefix-icon="Lock"
            show-password
            autocomplete="new-password"
          />
        </div>
        <div class="field">
          <label for="reg-email">邮箱 <small>选填</small></label>
          <el-input
            id="reg-email"
            v-model="regForm.email"
            size="large"
            placeholder="name@example.com"
            :prefix-icon="Message"
            autocomplete="email"
          />
        </div>
        <el-button class="submit-btn" size="large" :loading="regLoading" @click="onRegister">
          注册教师账号
          <el-icon v-if="!regLoading"><ArrowRight /></el-icon>
        </el-button>
      </el-form>

      <div v-if="tab === 'login'" class="demo-panel">
        <div class="demo-title">
          <span>演示账号</span>
          <small>点击即可填入</small>
        </div>
        <div class="demo-grid">
          <button
            v-for="item in demoAccounts"
            :key="item.username"
            type="button"
            class="demo-card"
            @click="fillDemo(item)"
          >
            <span class="demo-label">{{ item.label }}</span>
            <span class="demo-user">{{ item.username }}</span>
            <small>{{ item.password }}</small>
          </button>
        </div>
      </div>

      <p class="auth-footer">© 课程智慧教学平台</p>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User,
  Lock,
  Postcard,
  Message,
  ArrowRight,
  Reading
} from '@element-plus/icons-vue'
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

const demoAccounts = [
  { label: '管理员', username: 'admin', password: 'admin123' },
  { label: '教师', username: 'teacher1', password: '123456' },
  { label: '学生', username: '2024010101', password: '123456' }
]

function fillDemo(item) {
  tab.value = 'login'
  form.username = item.username
  form.password = item.password
}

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
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 20px;
  color: #223246;
  background-color: #edf3f9;
  background-image:
    radial-gradient(circle at 12% 12%, rgba(188, 212, 236, 0.55), transparent 34%),
    radial-gradient(circle at 94% 90%, rgba(177, 204, 229, 0.48), transparent 36%);
}

.login-card {
  width: min(440px, 100%);
  padding: 32px 36px 26px;
  border: 1px solid #e5edf5;
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 24px 60px rgba(29, 54, 87, 0.14);
}

.brand-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.brand-mark {
  display: grid;
  place-items: center;
  flex: none;
  width: 42px;
  height: 42px;
  border-radius: 11px;
  color: #f2ead8;
  background: #1d3657;
  font-size: 22px;
}

.brand-text strong {
  display: block;
  color: #1b2d42;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.brand-text span {
  display: block;
  margin-top: 3px;
  color: #8a9bad;
  font-size: 11px;
  letter-spacing: 1.6px;
}

.auth-tabs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px;
  margin-bottom: 22px;
  padding: 4px;
  border-radius: 12px;
  background: #edf3f9;
}

.auth-tab {
  padding: 10px 12px;
  border: 0;
  border-radius: 9px;
  color: #61758a;
  background: transparent;
  font-family: inherit;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
}

.auth-tab:hover:not(.active) {
  color: #1e3a5f;
}

.auth-tab.active {
  color: #ffffff;
  background: #1e3a5f;
  box-shadow: 0 5px 12px rgba(30, 58, 95, 0.16);
}

.auth-heading {
  margin-bottom: 20px;
}

.auth-heading h2 {
  margin: 0 0 7px;
  color: #1b2d42;
  font-size: 26px;
  font-weight: 700;
}

.auth-heading p {
  margin: 0;
  color: #6a7c90;
  font-size: 13.5px;
  line-height: 1.6;
}

.auth-form {
  animation: form-in 0.25s ease;
}

@keyframes form-in {
  from {
    opacity: 0;
    transform: translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.field {
  min-width: 0;
  margin-bottom: 15px;
}

.field label {
  display: block;
  margin-bottom: 7px;
  color: #33475b;
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.2px;
}

.field label small {
  margin-left: 4px;
  color: #8b9caf;
  font-weight: 400;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.field-row .field {
  margin-bottom: 15px;
}

:deep(.el-input__wrapper) {
  height: 48px;
  padding: 1px 14px;
  border-radius: 10px;
  background: #f9fbfd;
  box-shadow: 0 0 0 1px #dae4ee inset;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #a6c3df inset;
}

:deep(.el-input__wrapper.is-focus) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #3c75ad inset, 0 0 0 3px rgba(60, 117, 173, 0.11);
}

:deep(.el-input__inner) {
  color: #1b2d42;
  font-size: 14px;
}

:deep(.el-input__inner::placeholder) {
  color: #96a6b7;
}

:deep(.el-input__prefix-inner) {
  color: #8ea1b4;
  font-size: 17px;
}

:deep(.el-input__suffix) {
  color: #8ea1b4;
}

.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: -1px 0 17px;
}

.form-hint {
  color: #8fa0b1;
  font-size: 12px;
}

:deep(.el-checkbox) {
  height: auto;
  color: #61758a;
}

:deep(.el-checkbox__label) {
  padding-left: 8px;
  color: #61758a;
  font-size: 12.5px;
  font-weight: 400;
}

.submit-btn.el-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 50px;
  margin: 0;
  border: none;
  border-radius: 10px;
  color: #ffffff !important;
  background: #245788;
  box-shadow: 0 8px 18px rgba(36, 87, 136, 0.22);
  font-family: inherit;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  transition: background 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.submit-btn.el-button:hover,
.submit-btn.el-button:focus-visible {
  color: #ffffff !important;
  background: #1d4a77;
  box-shadow: 0 11px 22px rgba(36, 87, 136, 0.28);
  transform: translateY(-1px);
}

.submit-btn .el-icon {
  margin: 0;
  font-size: 16px;
  letter-spacing: 0;
}

.demo-panel {
  margin-top: 20px;
  padding: 13px 13px 12px;
  border: 1px solid #e3ebf4;
  border-radius: 14px;
  background: #f7fafd;
}

.demo-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 9px;
  color: #33475b;
  font-size: 12px;
  font-weight: 600;
}

.demo-title small {
  color: #8fa0b1;
  font-size: 11px;
  font-weight: 400;
}

.demo-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.demo-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  min-width: 0;
  padding: 9px 10px;
  border: 1px solid #dce6f0;
  border-radius: 9px;
  background: #ffffff;
  cursor: pointer;
  font-family: inherit;
  text-align: left;
  transition: transform 0.2s ease, border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.demo-card:hover {
  border-color: #9ebedb;
  background: #f9fcff;
  box-shadow: 0 5px 12px rgba(36, 87, 136, 0.08);
  transform: translateY(-1px);
}

.demo-label {
  color: #33475b;
  font-size: 12px;
  font-weight: 600;
}

.demo-user {
  max-width: 100%;
  overflow: hidden;
  color: #60758a;
  font-size: 10.5px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.demo-card small {
  color: #8fa0b1;
  font-size: 10.5px;
}

.auth-footer {
  margin: 22px 0 0;
  color: #8fa0b1;
  font-size: 11px;
  text-align: center;
}

@media (max-width: 560px) {
  .login-page {
    align-items: flex-start;
    padding: 18px 16px;
  }

  .login-card {
    padding: 28px 22px 22px;
    border-radius: 18px;
  }

  .auth-heading h2 {
    font-size: 24px;
  }

  .field-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .demo-grid {
    gap: 6px;
  }

  .demo-card {
    padding: 8px;
  }
}

@media (prefers-reduced-motion: reduce) {
  * {
    animation: none !important;
    transition: none !important;
  }
}
</style>
