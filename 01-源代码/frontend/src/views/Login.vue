<template>
  <main class="login-page">
    <header class="site-brand">
      <span class="brand-mark"><el-icon><Reading /></el-icon></span>
      <h1>课程智慧教学平台</h1>
    </header>

    <section class="login-card" aria-label="登录或注册">
      <span class="card-stamp" aria-hidden="true">课</span>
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
        </div>
        <el-button class="submit-btn" size="large" :loading="loading" @click="onLogin">
          登录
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

      <div v-if="tab === 'login'" class="demo-line">
        <span class="demo-label">演示账号</span>
        <button
          v-for="item in demoAccounts"
          :key="item.username"
          type="button"
          class="demo-chip"
          :title="`点击填入：${item.username} / ${item.password}`"
          @click="fillDemo(item)"
        >
          {{ item.label }}
        </button>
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
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 40px clamp(24px, 6vw, 96px);
  overflow: hidden;
  background: #14261f url('/login-bg.jpg') center / cover no-repeat;
}

.login-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(10, 24, 20, 0.78) 0%, rgba(10, 24, 20, 0.46) 35%, rgba(10, 24, 20, 0.15) 72%, rgba(10, 24, 20, 0.3) 100%),
    linear-gradient(180deg, rgba(10, 24, 20, 0.18) 0%, rgba(10, 24, 20, 0.32) 100%);
}

.site-brand {
  position: absolute;
  top: 38px;
  left: clamp(24px, 5vw, 72px);
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 11px;
  color: #f8f1e4;
}

.site-brand h1 {
  margin: 0;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 2px;
  text-shadow: 0 1px 12px rgba(0, 0, 0, 0.28);
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border: 1px solid rgba(255, 248, 233, 0.45);
  border-radius: 9px;
  color: #f8f1e4;
  background: rgba(15, 36, 30, 0.28);
  font-size: 19px;
  -webkit-backdrop-filter: blur(6px);
  backdrop-filter: blur(6px);
}

.login-card {
  position: relative;
  z-index: 1;
  width: min(400px, 100%);
  padding: 30px 32px 24px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.62);
  border-radius: 22px;
  background: #fffdf8;
  box-shadow: 0 30px 80px rgba(8, 19, 15, 0.42), 0 2px 8px rgba(8, 19, 15, 0.12);
}

.login-card::before {
  content: '';
  position: absolute;
  inset: 10px;
  border: 1px solid rgba(137, 108, 74, 0.14);
  border-radius: 14px;
  pointer-events: none;
}

.login-card::after {
  content: '';
  position: absolute;
  top: 38px;
  bottom: 38px;
  left: 0;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: linear-gradient(180deg, #bd6848 0 25%, #d0a13d 25% 50%, #4e8777 50% 75%, #395b83 75% 100%);
  opacity: 0.82;
}

.card-stamp {
  position: absolute;
  top: 22px;
  right: 24px;
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border: 1.5px solid rgba(184, 94, 61, 0.55);
  border-radius: 50%;
  color: #b45d3e;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: 17px;
  font-weight: 700;
  line-height: 1;
  opacity: 0.84;
  transform: rotate(9deg);
  box-shadow: inset 0 0 0 2px #fffdf8, inset 0 0 0 3px rgba(184, 94, 61, 0.22);
  pointer-events: none;
}

.auth-tabs {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 26px;
  margin-bottom: 24px;
  border-bottom: 1px solid #e7dfd3;
}

.auth-tab {
  margin-bottom: -1px;
  padding: 0 0 12px;
  border: 0;
  border-bottom: 2px solid transparent;
  color: #9a8b79;
  background: transparent;
  font-family: inherit;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: color 0.2s ease, border-color 0.2s ease;
}

.auth-tab::before {
  content: '';
  display: inline-block;
  width: 5px;
  height: 5px;
  margin-right: 7px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.35;
  vertical-align: 2px;
}

.auth-tab:hover {
  color: #345c50;
}

.auth-tab.active {
  color: #1f3d34;
  border-bottom-color: #1f3d34;
  font-weight: 600;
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
  color: #554b3e;
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.field label small {
  margin-left: 4px;
  color: #aa9d8c;
  font-weight: 400;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

:deep(.el-input__wrapper) {
  height: 46px;
  padding: 1px 13px;
  border-radius: 10px;
  background: #fbf8f1;
  box-shadow: 0 0 0 1px #e2dacd inset;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c4b8a6 inset;
}

:deep(.el-input__wrapper.is-focus) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #3f6d5f inset, 0 0 0 3px rgba(63, 109, 95, 0.11);
}

:deep(.el-input__inner) {
  color: #26382f;
  font-size: 14px;
}

:deep(.el-input__inner::placeholder) {
  color: #a99d8e;
}

:deep(.el-input__prefix-inner) {
  color: #9e9181;
  font-size: 16px;
}

:deep(.el-input__suffix) {
  color: #9e9181;
}

.form-extra {
  margin: -1px 0 16px;
}

:deep(.el-checkbox) {
  height: auto;
  color: #786b5b;
}

:deep(.el-checkbox__label) {
  padding-left: 8px;
  color: #786b5b;
  font-size: 12.5px;
  font-weight: 400;
}

:deep(.el-checkbox__inner:hover) {
  border-color: #3f6d5f;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  border-color: #2f5a4d;
  background: #2f5a4d;
}

:deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #2f5a4d;
}

.submit-btn.el-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 48px;
  margin: 0;
  border: none;
  border-radius: 10px;
  color: #fffaf0 !important;
  background: #1f3d34;
  box-shadow: 0 8px 18px rgba(31, 61, 52, 0.22);
  font-family: inherit;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 5px;
  transition: background 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.submit-btn.el-button:hover,
.submit-btn.el-button:focus-visible {
  color: #fffaf0 !important;
  background: #163329;
  box-shadow: 0 11px 22px rgba(24, 51, 42, 0.28);
  transform: translateY(-1px);
}

.submit-btn .el-icon {
  margin: 0;
  font-size: 15px;
  letter-spacing: 0;
}

.demo-line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 19px;
  padding-top: 16px;
  border-top: 1px solid #ebe3d7;
}

.demo-label {
  margin-right: 2px;
  color: #ad9f8d;
  font-size: 11.5px;
}

.demo-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 11px;
  border: 1px solid #e0d6c7;
  border-radius: 999px;
  color: #6f6252;
  background: transparent;
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}

.demo-chip::before {
  content: '';
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--chip-dot, #b48d6f);
}

.demo-chip:nth-of-type(1) { --chip-dot: #b45d3e; }
.demo-chip:nth-of-type(2) { --chip-dot: #3f786a; }
.demo-chip:nth-of-type(3) { --chip-dot: #47688f; }

.demo-chip:hover {
  border-color: #b9ab98;
  color: #2e4d42;
  background: #f3ecdf;
}

.auth-footer {
  margin: 19px 0 0;
  color: #b4a695;
  font-size: 10.5px;
  text-align: center;
}

@media (max-width: 760px) {
  .login-page {
    align-items: flex-start;
    justify-content: center;
    padding: 90px 16px 28px;
    background-position: 42% center;
  }

  .login-page::before {
    background: linear-gradient(180deg, rgba(10, 24, 20, 0.66) 0%, rgba(10, 24, 20, 0.44) 34%, rgba(10, 24, 20, 0.3) 100%);
  }

  .site-brand {
    top: 28px;
    left: 22px;
  }

  .site-brand h1 {
    font-size: 20px;
  }

  .login-card {
    padding: 26px 22px 21px;
    border-radius: 18px;
  }
}

@media (max-width: 390px) {
  .field-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  * {
    animation: none !important;
    transition: none !important;
  }
}
</style>
