<template>
  <div class="portal-page">
    <header class="masthead">
      <div class="masthead-inner">
        <div class="masthead-brand">
          <span class="masthead-crest">课</span>
          <div class="masthead-title">
            <h1>课程智慧教学平台</h1>
            <p>教务管理系统</p>
          </div>
        </div>
        <div class="masthead-meta">
          <span class="meta-date">{{ todayText }}</span>
          <i class="meta-divider"></i>
          <span class="auth-label"><el-icon><Lock /></el-icon>统一身份认证</span>
        </div>
      </div>
    </header>

    <main class="portal-main">
      <section class="portal-intro">
        <p class="portal-kicker">教务管理 · 教学服务</p>
        <h2>教务管理系统</h2>
        <p class="portal-desc">课程 · 考试 · 实验 · 教学运行</p>

        <div class="notice-board">
          <div class="notice-heading">
            <h3>通知公告</h3>
            <span>NOTICES</span>
          </div>
          <ul class="notice-list">
            <li v-for="notice in notices" :key="notice.title">
              <span class="notice-tag">{{ notice.tag }}</span>
              <span class="notice-title">{{ notice.title }}</span>
              <time>{{ notice.date }}</time>
            </li>
          </ul>
        </div>
      </section>

      <section class="login-card">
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
        <h2>{{ tab === 'login' ? '用户登录' : '教师注册' }}</h2>
        <p>{{ tab === 'login' ? '请输入平台账号和密码' : '请填写教师账号信息' }}</p>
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

    <footer class="portal-footer">
      <span>版权所有 © 课程智慧教学平台</span>
      <span>教务管理系统</span>
    </footer>
  </div>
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
  ArrowRight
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

const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
const now = new Date()
const todayText = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekdays[now.getDay()]}`

const notices = [
  { tag: '考试管理', title: '关于2026-2027学年第一学期期末考试安排的通知', date: '12-28' },
  { tag: '实践教学', title: '关于开展本学期实验在线评测工作的通知', date: '12-24' },
  { tag: '教师发展', title: '课程知识图谱建设专题培训安排', date: '12-19' },
  { tag: '教学运行', title: '2026-2027学年第二学期选课工作预通知', date: '12-15' }
]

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
.portal-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  color: #223246;
  background-color: #eef3f8;
  background-image:
    radial-gradient(circle at 7% 15%, rgba(202, 221, 239, 0.72), transparent 29%),
    radial-gradient(circle at 95% 84%, rgba(168, 197, 223, 0.4), transparent 32%);
}

.masthead {
  border-bottom: 3px solid #b59356;
  color: #ffffff;
  background: #0c2c4b;
}

.masthead-inner {
  width: min(1160px, calc(100% - 48px));
  min-height: 88px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.masthead-brand {
  display: flex;
  align-items: center;
  gap: 15px;
}

.masthead-crest {
  display: grid;
  place-items: center;
  flex: none;
  width: 46px;
  height: 46px;
  border: 1px solid rgba(215, 183, 119, 0.92);
  border-radius: 50%;
  color: #f3e3c2;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: 21px;
  font-weight: 600;
  line-height: 1;
  box-shadow: inset 0 0 0 2px #0c2c4b, inset 0 0 0 3px rgba(215, 183, 119, 0.36);
}

.masthead-title h1 {
  margin: 0;
  color: #ffffff;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 2.5px;
  line-height: 1.35;
}

.masthead-title p {
  margin: 4px 0 0;
  color: #a7bdd2;
  font-size: 10.5px;
  letter-spacing: 2.6px;
}

.masthead-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #aec3d7;
  font-size: 12px;
  letter-spacing: 0.3px;
  white-space: nowrap;
}

.meta-divider {
  width: 1px;
  height: 15px;
  background: rgba(196, 217, 235, 0.26);
}

.auth-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 11px;
  border: 1px solid rgba(196, 217, 235, 0.27);
  border-radius: 999px;
  color: #d7e5f0;
  background: rgba(255, 255, 255, 0.055);
  font-size: 11.5px;
  letter-spacing: 0.5px;
}

.auth-label .el-icon {
  font-size: 12px;
}

.portal-main {
  flex: 1;
  width: min(1160px, calc(100% - 48px));
  margin: 0 auto;
  padding: 46px 0 44px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 424px;
  gap: clamp(42px, 5.5vw, 82px);
  align-items: center;
}

.portal-intro {
  min-width: 0;
}

.portal-kicker {
  margin: 0 0 13px;
  color: #29608a;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 3.5px;
}

.portal-intro h2 {
  margin: 0 0 13px;
  color: #0b2f4f;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: clamp(46px, 4.8vw, 62px);
  font-weight: 700;
  letter-spacing: 4px;
  line-height: 1.22;
}

.portal-desc {
  margin: 0;
  color: #5e7891;
  font-size: 14px;
  letter-spacing: 1.8px;
}

.notice-board {
  max-width: 620px;
  margin-top: 35px;
  padding: 23px 26px 8px;
  border: 1px solid rgba(198, 215, 229, 0.88);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 14px 36px rgba(20, 57, 92, 0.065);
}

.notice-heading {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 4px;
  padding-bottom: 12px;
  border-bottom: 2px solid #143b5c;
}

.notice-heading h3 {
  margin: 0;
  color: #123555;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
}

.notice-heading span {
  color: #8199ae;
  font-size: 10px;
  letter-spacing: 1.8px;
}

.notice-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.notice-list li {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #e5edf4;
}

.notice-list li:last-child {
  border-bottom: 0;
}

.notice-tag {
  padding: 3px 8px;
  border-radius: 3px;
  color: #145b8e;
  background: #e5f1fb;
  font-size: 11px;
  white-space: nowrap;
}

.notice-title {
  color: #223e56;
  font-size: 13.5px;
  line-height: 1.55;
}

.notice-list time {
  color: #8299ad;
  font-size: 11.5px;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.portal-footer {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  width: min(1160px, calc(100% - 48px));
  margin: 0 auto;
  padding: 14px 0 20px;
  border-top: 1px solid rgba(117, 147, 175, 0.22);
  color: #8197ad;
  font-size: 11.5px;
  letter-spacing: 0.4px;
}

.login-card {
  width: 100%;
  padding: 30px 34px 24px;
  border: 1px solid #dce7f1;
  border-top: 4px solid #0c2c4b;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 26px 60px rgba(15, 47, 78, 0.15), 0 2px 5px rgba(15, 47, 78, 0.04);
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

@media (max-width: 1000px) {
  .portal-main {
    grid-template-columns: 1fr;
    gap: 30px;
    padding: 32px 0 30px;
  }

  .login-card {
    order: 1;
    width: min(440px, 100%);
    justify-self: center;
  }

  .portal-intro {
    order: 2;
  }

  .portal-kicker,
  .portal-intro h2,
  .portal-desc {
    display: none;
  }

  .notice-board {
    max-width: none;
    margin-top: 0;
  }
}

@media (max-width: 560px) {
  .masthead-inner {
    width: calc(100% - 28px);
    min-height: 76px;
    gap: 12px;
  }

  .masthead-crest {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }

  .masthead-title h1 {
    font-size: 17px;
    letter-spacing: 1.3px;
  }

  .masthead-title p {
    font-size: 9.5px;
    letter-spacing: 1.8px;
  }

  .meta-date,
  .meta-divider {
    display: none;
  }

  .masthead-meta {
    gap: 8px;
    font-size: 10.5px;
  }

  .auth-label {
    gap: 4px;
    padding: 4px 8px;
    font-size: 10.5px;
  }

  .portal-main {
    width: calc(100% - 28px);
    padding: 24px 0 26px;
  }

  .login-card {
    padding: 26px 22px 20px;
    border-radius: 14px;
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

  .notice-board {
    padding: 18px 16px 5px;
  }

  .notice-list li {
    gap: 8px;
    align-items: start;
  }

  .notice-tag {
    margin-top: 2px;
    font-size: 10px;
  }

  .notice-title {
    font-size: 12.5px;
  }

  .notice-list time {
    margin-top: 2px;
    font-size: 11px;
  }

  .portal-footer {
    flex-direction: column;
    gap: 3px;
    width: calc(100% - 28px);
    padding: 13px 0 18px;
  }
}

@media (prefers-reduced-motion: reduce) {
  * {
    animation: none !important;
    transition: none !important;
  }
}
</style>
