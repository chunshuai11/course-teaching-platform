<template>
  <main class="login-page">
    <section class="login-shell">
      <!-- 平台介绍 -->
      <aside class="brand-panel" aria-label="平台介绍">
        <div class="brand-top">
          <div class="brand-logo"><el-icon><Reading /></el-icon></div>
          <div class="brand-word">
            <strong>课程智慧教学平台</strong>
            <span>教学 · 学习 · 管理</span>
          </div>
        </div>

        <div class="brand-copy">
          <p class="brand-overline">课程教学一体化平台</p>
          <h1>教与学，<br />都在这里。</h1>
          <p class="brand-desc">
            课程、班级、作业、考试、实验与知识图谱，教师和学生在同一个平台完成教学过程。
          </p>
        </div>

        <ul class="module-list">
          <li>
            <span>01</span>
            <div><strong>课程与班级</strong><small>教学班、学生名单与课程资料</small></div>
          </li>
          <li>
            <span>02</span>
            <div><strong>作业与考试</strong><small>发布、提交、批改与成绩分析</small></div>
          </li>
          <li>
            <span>03</span>
            <div><strong>题库与知识图谱</strong><small>题型、题目与章节知识点</small></div>
          </li>
          <li>
            <span>04</span>
            <div><strong>实验与在线评测</strong><small>编程实验、编译运行与测试用例</small></div>
          </li>
        </ul>

        <div class="brand-foot">
          <span>教师</span><i></i><span>学生</span><i></i><span>管理员</span>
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
  justify-content: center;
  padding: 32px 24px;
  overflow: hidden;
  color: #223246;
  background-color: #edf3f9;
  background-image:
    radial-gradient(circle at 10% 10%, rgba(188, 212, 236, 0.55), transparent 35%),
    radial-gradient(circle at 96% 95%, rgba(162, 197, 227, 0.46), transparent 38%);
}

.login-shell {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 480px;
  width: min(1120px, 100%);
  min-height: 660px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 26px;
  background: #fff;
  box-shadow: 0 30px 70px rgba(27, 58, 91, 0.18);
}

.brand-panel {
  position: relative;
  isolation: isolate;
  display: flex;
  flex-direction: column;
  min-height: 660px;
  padding: 42px 46px 34px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(155deg, #1d3657 0%, #244c75 100%);
}

.brand-panel::after {
  content: '教';
  position: absolute;
  right: -16px;
  bottom: -142px;
  z-index: -1;
  color: rgba(255, 255, 255, 0.045);
  font-family: 'Songti SC', 'STSong', SimSun, serif;
  font-size: 430px;
  font-weight: 700;
  line-height: 1;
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
  border-radius: 11px;
  color: #1e3a5f;
  background: #f2ead8;
  font-size: 21px;
}

.brand-word strong {
  display: block;
  color: #f6f9fd;
  font-size: 16.5px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.brand-word span {
  display: block;
  margin-top: 3px;
  color: rgba(217, 231, 245, 0.65);
  font-size: 10.5px;
  letter-spacing: 1.6px;
}

.brand-copy {
  margin-top: 56px;
}

.brand-overline {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 14px;
  color: #e1c583;
  font-size: 12px;
  letter-spacing: 2px;
}

.brand-overline::before {
  content: '';
  width: 24px;
  height: 1px;
  background: #e1c583;
}

.brand-copy h1 {
  margin: 0 0 20px;
  color: #f7f9fc;
  font-size: clamp(40px, 4vw, 56px);
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: 0;
}

.brand-desc {
  max-width: 470px;
  margin: 0;
  color: #bfd1e5;
  font-size: 14px;
  line-height: 1.9;
}

.module-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 28px;
  margin: 34px 0 0;
  padding: 0;
  list-style: none;
}

.module-list li {
  display: flex;
  gap: 12px;
  min-width: 0;
  padding: 13px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
}

.module-list li > span {
  flex: none;
  width: 20px;
  padding-top: 2px;
  color: #dcbd7b;
  font-family: Georgia, 'Times New Roman', serif;
  font-size: 12px;
}

.module-list strong {
  display: block;
  margin-bottom: 3px;
  color: #f1f6fc;
  font-size: 13.5px;
  font-weight: 600;
}

.module-list small {
  display: block;
  color: rgba(190, 211, 232, 0.68);
  font-size: 11.5px;
  line-height: 1.5;
}

.brand-foot {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: auto;
  padding-top: 28px;
  color: rgba(190, 210, 230, 0.72);
  font-size: 12px;
}

.brand-foot i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #dcbd7b;
}

.auth-panel {
  display: flex;
  flex-direction: column;
  padding: 40px 44px 28px;
  color: #1f2f43;
  background: #ffffff;
}

.auth-mobile-brand {
  display: none;
  align-items: center;
  gap: 10px;
  margin-bottom: 22px;
  color: #1d3657;
  font-size: 16px;
  font-weight: 600;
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
  margin-bottom: 22px;
}

.auth-heading h2 {
  margin: 0 0 7px;
  color: #1b2d42;
  font-size: 27px;
  font-weight: 700;
  letter-spacing: 0;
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
  margin: auto 0 0;
  padding-top: 22px;
  color: #8fa0b1;
  font-size: 11px;
  text-align: center;
}

@media (max-width: 1060px) {
  .login-shell {
    display: block;
    width: min(480px, 100%);
    min-height: 0;
    border-radius: 24px;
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
    border-radius: 20px;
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
