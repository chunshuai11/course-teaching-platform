<template>
  <main class="login-page">
    <section class="login-shell">
      <!-- 品牌展示 -->
      <aside class="brand-panel" aria-label="平台介绍">
        <svg class="brand-orbit" viewBox="0 0 520 520" aria-hidden="true">
          <circle cx="350" cy="300" r="170" fill="none" stroke="rgba(125,211,252,.10)" stroke-width="1" />
          <circle cx="350" cy="300" r="218" fill="none" stroke="rgba(167,139,250,.10)" stroke-width="1" stroke-dasharray="3 12" />
          <circle cx="350" cy="300" r="266" fill="none" stroke="rgba(125,211,252,.06)" stroke-width="1" />
          <g stroke="rgba(103,232,249,.20)" stroke-width="1">
            <line x1="172" y1="360" x2="268" y2="252" />
            <line x1="268" y1="252" x2="404" y2="280" />
            <line x1="404" y1="280" x2="444" y2="146" />
            <line x1="268" y1="252" x2="142" y2="160" />
            <line x1="404" y1="280" x2="480" y2="394" />
          </g>
          <g fill="#67e8f9">
            <circle cx="172" cy="360" r="4" opacity=".86" />
            <circle cx="268" cy="252" r="5" opacity=".95" />
            <circle cx="404" cy="280" r="3.5" opacity=".7" />
            <circle cx="480" cy="394" r="2.5" opacity=".6" />
          </g>
          <g fill="#a5b4fc">
            <circle cx="142" cy="160" r="3" opacity=".65" />
            <circle cx="444" cy="146" r="4" opacity=".8" />
          </g>
        </svg>

        <div class="brand-top">
          <div class="brand-logo"><el-icon><Reading /></el-icon></div>
          <div class="brand-word">
            <strong>课程智慧教学平台</strong>
            <span>COURSE INTELLIGENCE</span>
          </div>
          <span class="brand-badge">2026 · 专业实践</span>
        </div>

        <div class="brand-copy">
          <p class="eyebrow"><span class="eyebrow-line"></span> AI 赋能 · 智慧教学</p>
          <h1>让每一次教与学，<br /><span>都清晰可见。</span></h1>
          <p class="brand-desc">
            从课程、班级到作业、考试与实验，AI 助教与知识图谱贯穿全过程，
            让教师专注教学，让学生看见成长。
          </p>
        </div>

        <div class="feature-grid">
          <article class="feature-card">
            <div class="feature-icon"><el-icon><MagicStick /></el-icon></div>
            <h3>AI 助教</h3>
            <p>作业解析 · 启发式答疑</p>
          </article>
          <article class="feature-card">
            <div class="feature-icon"><el-icon><Connection /></el-icon></div>
            <h3>知识图谱</h3>
            <p>章节脉络 · 一图掌握</p>
          </article>
          <article class="feature-card">
            <div class="feature-icon"><el-icon><Monitor /></el-icon></div>
            <h3>在线评测</h3>
            <p>真实编译 · 即时反馈</p>
          </article>
        </div>

        <div class="brand-foot">
          <span><b>9</b> 大教学模块</span>
          <span><b>3</b> 类协作角色</span>
          <span class="foot-last">一个完整教学闭环</span>
        </div>
      </aside>

      <!-- 登录 / 注册面板 -->
      <section class="auth-panel">
        <div class="auth-mobile-brand">
          <div class="brand-logo"><el-icon><Reading /></el-icon></div>
          <span>课程智慧教学平台</span>
        </div>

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
          <h2>{{ tab === 'login' ? '欢迎回来' : '创建教师账号' }}</h2>
          <p>{{ tab === 'login' ? '登录后继续你的教学与学习' : '填写基本信息，加入课程智慧教学平台' }}</p>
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

        <p class="auth-footer">© 2026 课程智慧教学平台 · 专业实践项目</p>
      </section>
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
  Reading,
  MagicStick,
  Connection,
  Monitor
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
  justify-content: center;
  padding: 32px 24px;
  overflow: hidden;
  color: #eaf2ff;
  background:
    radial-gradient(1000px 680px at 8% 4%, rgba(56, 189, 248, 0.22), transparent 65%),
    radial-gradient(900px 650px at 95% 100%, rgba(124, 58, 237, 0.26), transparent 65%),
    linear-gradient(135deg, #06101f 0%, #0a1831 46%, #16143c 100%);
}

.login-page::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 64px 64px;
  -webkit-mask-image: radial-gradient(ellipse at center, #000 15%, transparent 78%);
  mask-image: radial-gradient(ellipse at center, #000 15%, transparent 78%);
  pointer-events: none;
}

.login-page::after {
  content: '';
  position: absolute;
  top: -180px;
  right: -140px;
  width: 460px;
  height: 460px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(103, 232, 249, 0.14), transparent 65%);
  filter: blur(4px);
  pointer-events: none;
}

.login-shell {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 480px;
  width: min(1160px, 100%);
  min-height: 660px;
  overflow: hidden;
  border-radius: 32px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: rgba(5, 12, 30, 0.44);
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.45);
  -webkit-backdrop-filter: blur(16px);
  backdrop-filter: blur(16px);
}

.brand-panel {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  min-height: 660px;
  padding: 42px 46px 34px;
  overflow: hidden;
  background: linear-gradient(155deg, rgba(18, 35, 74, 0.86), rgba(8, 18, 43, 0.70));
}

.brand-orbit {
  position: absolute;
  right: -56px;
  bottom: -72px;
  z-index: -1;
  width: 520px;
  height: 520px;
  opacity: 0.8;
  pointer-events: none;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo {
  display: grid;
  place-items: center;
  flex: none;
  width: 38px;
  height: 38px;
  border-radius: 12px;
  color: #06263f;
  font-size: 21px;
  background: linear-gradient(135deg, #99f6e4 0%, #67e8f9 45%, #93c5fd 100%);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.25) inset, 0 8px 24px rgba(56, 189, 248, 0.2);
}

.brand-word strong {
  display: block;
  color: #f1f7ff;
  font-size: 16px;
  font-weight: 650;
  letter-spacing: 0.3px;
}

.brand-word span {
  display: block;
  margin-top: 3px;
  color: rgba(191, 219, 254, 0.55);
  font-size: 9.5px;
  letter-spacing: 2px;
}

.brand-badge {
  margin-left: auto;
  padding: 6px 11px;
  border: 1px solid rgba(148, 163, 184, 0.25);
  border-radius: 999px;
  color: #c7d9f5;
  background: rgba(255, 255, 255, 0.04);
  font-size: 10.5px;
  white-space: nowrap;
}

.brand-copy {
  margin-top: 54px;
}

.eyebrow {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  color: #7dd3fc;
  font-size: 11px;
  letter-spacing: 2.4px;
}

.eyebrow-line {
  width: 28px;
  height: 1px;
  background: linear-gradient(90deg, #67e8f9, transparent);
}

.brand-copy h1 {
  margin: 0 0 18px;
  color: #f5f8ff;
  font-size: clamp(36px, 3.9vw, 54px);
  font-weight: 800;
  line-height: 1.28;
  letter-spacing: -1px;
}

.brand-copy h1 span {
  color: transparent;
  background: linear-gradient(90deg, #7dd3fc 0%, #a5b4fc 52%, #d8b4fe 100%);
  -webkit-background-clip: text;
  background-clip: text;
}

.brand-desc {
  max-width: 500px;
  color: rgba(203, 218, 240, 0.78);
  font-size: 14px;
  line-height: 1.85;
}

.feature-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-top: 36px;
}

.feature-card {
  min-width: 0;
  padding: 14px 14px 13px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.055);
  -webkit-backdrop-filter: blur(8px);
  backdrop-filter: blur(8px);
  transition: transform 0.25s ease, background 0.25s ease, border-color 0.25s ease;
}

.feature-card:hover {
  transform: translateY(-2px);
  border-color: rgba(125, 211, 252, 0.25);
  background: rgba(255, 255, 255, 0.08);
}

.feature-icon {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  margin-bottom: 11px;
  border-radius: 10px;
  color: #7dd3fc;
  background: rgba(56, 189, 248, 0.13);
  font-size: 17px;
}

.feature-card h3 {
  margin: 0 0 4px;
  color: #f1f5ff;
  font-size: 14px;
  font-weight: 600;
}

.feature-card p {
  margin: 0;
  color: rgba(186, 206, 235, 0.62);
  font-size: 11.5px;
  line-height: 1.5;
}

.brand-foot {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: auto;
  padding-top: 28px;
  color: rgba(186, 206, 235, 0.62);
  font-size: 11.5px;
}

.brand-foot b {
  margin-right: 2px;
  color: #e0f2fe;
  font-size: 19px;
  font-weight: 700;
}

.foot-last {
  margin-left: auto;
}

.auth-panel {
  display: flex;
  flex-direction: column;
  padding: 40px 44px 28px;
  color: #0f172a;
  background: linear-gradient(160deg, #ffffff 0%, #f8faff 100%);
}

.auth-mobile-brand {
  display: none;
  align-items: center;
  gap: 10px;
  margin-bottom: 22px;
  color: #0f172a;
  font-size: 16px;
  font-weight: 700;
}

.auth-mobile-brand .brand-logo {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  font-size: 18px;
}

.auth-tabs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px;
  margin-bottom: 26px;
  padding: 4px;
  border-radius: 14px;
  background: #eef2f8;
}

.auth-tab {
  padding: 10px 12px;
  border: 0;
  border-radius: 11px;
  color: #64748b;
  background: transparent;
  font-family: inherit;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
}

.auth-tab:hover:not(.active) {
  color: #1e3a8a;
}

.auth-tab.active {
  color: #ffffff;
  background: #0f172a;
  box-shadow: 0 6px 14px rgba(15, 23, 42, 0.16);
}

.auth-heading {
  margin-bottom: 22px;
}

.auth-heading h2 {
  margin: 0 0 7px;
  color: #0f172a;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.auth-heading p {
  margin: 0;
  color: #64748b;
  font-size: 13.5px;
  line-height: 1.6;
}

.auth-form {
  animation: form-in 0.28s ease;
}

@keyframes form-in {
  from {
    opacity: 0;
    transform: translateY(6px);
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
  color: #334155;
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.2px;
}

.field label small {
  margin-left: 4px;
  color: #94a3b8;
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
  border-radius: 12px;
  background: #f8faff;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #93c5fd inset;
}

:deep(.el-input__wrapper.is-focus) {
  background: #ffffff;
  box-shadow: 0 0 0 1px #3b82f6 inset, 0 0 0 4px rgba(59, 130, 246, 0.1);
}

:deep(.el-input__inner) {
  color: #0f172a;
  font-size: 14px;
}

:deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}

:deep(.el-input__prefix-inner) {
  color: #94a3b8;
  font-size: 17px;
}

:deep(.el-input__suffix) {
  color: #94a3b8;
}

.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: -1px 0 17px;
}

.form-hint {
  color: #94a3b8;
  font-size: 12px;
}

:deep(.el-checkbox) {
  height: auto;
  color: #64748b;
}

:deep(.el-checkbox__label) {
  padding-left: 8px;
  color: #64748b;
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
  border-radius: 14px;
  color: #ffffff !important;
  background: linear-gradient(135deg, #2563eb 0%, #4f46e5 100%);
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.24);
  font-family: inherit;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, filter 0.2s ease;
}

.submit-btn.el-button:hover,
.submit-btn.el-button:focus-visible {
  color: #ffffff !important;
  background: linear-gradient(135deg, #1d4ed8 0%, #4338ca 100%);
  box-shadow: 0 15px 28px rgba(37, 99, 235, 0.32);
  transform: translateY(-1px);
}

.submit-btn.el-button:active {
  transform: translateY(0);
}

.submit-btn .el-icon {
  margin: 0;
  font-size: 16px;
  letter-spacing: 0;
}

.demo-panel {
  margin-top: 20px;
  padding: 13px 13px 12px;
  border: 1px solid #e8eef8;
  border-radius: 16px;
  background: #f8fafc;
}

.demo-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 9px;
  color: #334155;
  font-size: 12px;
  font-weight: 600;
}

.demo-title small {
  color: #94a3b8;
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
  border: 1px solid #e2e8f0;
  border-radius: 11px;
  background: #ffffff;
  cursor: pointer;
  font-family: inherit;
  text-align: left;
  transition: transform 0.2s ease, border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.demo-card:hover {
  border-color: #93c5fd;
  background: #f8fbff;
  box-shadow: 0 6px 14px rgba(37, 99, 235, 0.08);
  transform: translateY(-1px);
}

.demo-label {
  color: #334155;
  font-size: 12px;
  font-weight: 600;
}

.demo-user {
  max-width: 100%;
  overflow: hidden;
  color: #64748b;
  font-size: 10.5px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.demo-card small {
  color: #94a3b8;
  font-size: 10.5px;
}

.auth-footer {
  margin: auto 0 0;
  padding-top: 22px;
  color: #94a3b8;
  font-size: 11px;
  text-align: center;
}

@media (max-width: 1060px) {
  .login-shell {
    display: block;
    width: min(480px, 100%);
    min-height: 0;
    border-radius: 28px;
  }

  .brand-panel {
    display: none;
  }

  .auth-panel {
    min-height: 0;
  }

  .auth-mobile-brand {
    display: flex;
  }
}

@media (max-width: 560px) {
  .login-page {
    align-items: flex-start;
    padding: 16px;
  }

  .login-shell {
    border-radius: 24px;
  }

  .auth-panel {
    padding: 30px 22px 22px;
  }

  .auth-heading h2 {
    font-size: 25px;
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
