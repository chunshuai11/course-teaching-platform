<template>
  <el-container class="app-shell" style="height: 100%">
    <el-aside width="236px" class="aside">
      <div class="brand-block">
        <img class="brand-crest" src="/noodle-dragon.jpg" alt="奶龙" />
        <div class="brand-copy">
          <strong>课程智慧教学平台</strong>
          <span>教学 · 学习 · 管理</span>
        </div>
      </div>
      <div class="nav-label">工作台</div>
      <el-menu :default-active="$route.path" router class="side-menu" background-color="transparent"
               text-color="#b3c6d8" active-text-color="#ffffff" style="border-right: none">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span style="flex: 1">{{ item.title }}</span>
          <el-badge v-if="showBadge(item)" :value="pendingBadge" :max="99" class="menu-badge" />
        </el-menu-item>
      </el-menu>
      <div class="aside-foot" aria-hidden="true">
        <span class="aside-foot-line"></span>
        ACADEMIC WORKSPACE
      </div>
    </el-aside>
    <el-container class="workspace">
      <el-header class="header">
        <div class="header-title">
          <span class="crumb">首页</span>
          <el-icon class="crumb-sep"><ArrowRight /></el-icon>
          <span class="crumb current">{{ $route.meta.title || '' }}</span>
        </div>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <el-avatar :size="36" class="user-avatar">{{ avatarText }}</el-avatar>
            <span class="user-text">
              <strong>{{ user.realName || user.username }}</strong>
              <em>{{ roleName }}</em>
            </span>
            <el-icon class="user-caret"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const user = computed(() => store.user || {})
const pendingBadge = ref(0)

const roleName = computed(() => {
  const map = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
  return map[store.role] || store.role
})

const avatarText = computed(() => (user.value.realName || user.value.username || '?').slice(0, 1))

function showBadge(item) {
  return store.role === 'STUDENT' && item.path === '/homework/list' && pendingBadge.value > 0
}

onMounted(async () => {
  if (store.role === 'STUDENT') {
    try {
      const d = await request.get('/stats/dashboard')
      pendingBadge.value = d.homeworkPending || 0
    } catch (e) {
      // 忽略角标加载失败
    }
  }
})

const menuDefs = {
  ADMIN: [
    { path: '/dashboard', title: '数据看板', icon: 'DataLine' },
    { path: '/admin/users', title: '用户管理', icon: 'User' },
    { path: '/admin/logs', title: '操作日志', icon: 'Tickets' },
    { path: '/course/list', title: '课程管理', icon: 'Notebook' },
    { path: '/class/list', title: '班级管理', icon: 'School' },
    { path: '/profile', title: '个人中心', icon: 'Setting' }
  ],
  TEACHER: [
    { path: '/dashboard', title: '数据看板', icon: 'DataLine' },
    { path: '/course/list', title: '课程管理', icon: 'Notebook' },
    { path: '/class/list', title: '班级管理', icon: 'School' },
    { path: '/question/index', title: '题型与题库', icon: 'Files' },
    { path: '/homework/list', title: '作业管理', icon: 'EditPen' },
    { path: '/exam/list', title: '考试管理', icon: 'DocumentChecked' },
    { path: '/knowledge/index', title: '知识图谱', icon: 'Share' },
    { path: '/experiment/list', title: '实验管理', icon: 'Monitor' },
    { path: '/profile', title: '个人中心', icon: 'Setting' }
  ],
  STUDENT: [
    { path: '/dashboard', title: '学习看板', icon: 'DataLine' },
    { path: '/course/list', title: '我的课程', icon: 'Notebook' },
    { path: '/class/my', title: '我的班级', icon: 'School' },
    { path: '/homework/list', title: '我的作业', icon: 'EditPen' },
    { path: '/exam/list', title: '我的考试', icon: 'DocumentChecked' },
    { path: '/ai/chat', title: 'AI助教', icon: 'MagicStick' },
    { path: '/knowledge/index', title: '知识图谱', icon: 'Share' },
    { path: '/experiment/list', title: '实验练习', icon: 'Monitor' },
    { path: '/profile', title: '个人中心', icon: 'Setting' }
  ]
}

const menus = computed(() => menuDefs[store.role] || [])

function onCommand(cmd) {
  if (cmd === 'logout') {
    store.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.app-shell {
  background: var(--tpt-paper);
}

.aside {
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #091f36;
  background-image:
    radial-gradient(120% 42% at 6% 0%, rgba(91, 148, 199, 0.22), transparent 63%),
    linear-gradient(180deg, #0b243d 0%, #0a2138 52%, #06182b 100%);
  box-shadow: 10px 0 32px rgba(6, 24, 41, 0.18);
}

.aside::after {
  content: '学';
  position: absolute;
  right: -38px;
  bottom: -64px;
  color: rgba(184, 213, 239, 0.045);
  font-family: var(--tpt-serif);
  font-size: 230px;
  line-height: 1;
  pointer-events: none;
  user-select: none;
}

.brand-block {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 78px;
  padding: 0 22px;
  border-bottom: 1px solid rgba(175, 205, 232, 0.14);
}

.brand-crest {
  display: block;
  flex: none;
  width: 44px;
  height: 44px;
  border: 1px solid rgba(176, 205, 232, 0.65);
  border-radius: 11px;
  object-fit: cover;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.24);
}

.brand-copy strong {
  display: block;
  color: #f4f9ff;
  font-family: var(--tpt-serif);
  font-size: 15.5px;
  font-weight: 600;
  letter-spacing: 1.4px;
  line-height: 1.4;
  white-space: nowrap;
}

.brand-copy span {
  display: block;
  margin-top: 3px;
  color: #8ca9c2;
  font-size: 9.5px;
  letter-spacing: 2px;
}

.nav-label {
  position: relative;
  z-index: 1;
  padding: 22px 24px 8px;
  color: #7594ae;
  font-size: 10.5px;
  letter-spacing: 2px;
}

.side-menu {
  position: relative;
  z-index: 1;
  flex: 1;
  padding: 0 12px;
  background: transparent !important;
}

.side-menu :deep(.el-menu-item) {
  position: relative;
  height: 44px;
  margin: 3px 0;
  padding-left: 16px !important;
  border-radius: 10px;
  color: #b3c6d8;
  font-size: 13.5px;
  letter-spacing: 0.2px;
  transition: color 0.2s ease, background 0.2s ease;
}

.side-menu :deep(.el-menu-item .el-icon) {
  margin-right: 10px;
  color: #7f9cb7;
  font-size: 17px;
  transition: color 0.2s ease;
}

.side-menu :deep(.el-menu-item:hover) {
  color: #f5f9ff;
  background: rgba(193, 220, 246, 0.075);
}

.side-menu :deep(.el-menu-item:hover .el-icon) {
  color: #b6d5ef;
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: linear-gradient(90deg, rgba(196, 222, 247, 0.16), rgba(196, 222, 247, 0.06));
  box-shadow: inset 0 0 0 1px rgba(190, 220, 246, 0.1);
}

.side-menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  top: 11px;
  bottom: 11px;
  left: 0;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: #66b1ff;
}

.side-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #b9d9f5;
}

.side-menu :deep(.menu-badge .el-badge__content) {
  border: 0;
  background: #e86f63;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.aside-foot {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 17px 24px 22px;
  color: #6889a5;
  font-size: 9px;
  letter-spacing: 1.8px;
}

.aside-foot-line {
  width: 20px;
  height: 1px;
  background: #79a4ca;
}

.workspace {
  min-width: 0;
  background-color: var(--tpt-paper);
  background-image:
    radial-gradient(ellipse 680px 400px at 94% 0%, rgba(149, 192, 232, 0.18), transparent 68%),
    radial-gradient(ellipse 620px 480px at 0% 100%, rgba(130, 164, 201, 0.1), transparent 70%);
}

.header {
  height: 76px;
  padding: 0 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  background: rgba(255, 255, 255, 0.9);
  border-bottom: 1px solid rgba(212, 225, 237, 0.85);
  box-shadow: 0 4px 24px rgba(20, 52, 82, 0.04);
  -webkit-backdrop-filter: blur(12px);
  backdrop-filter: blur(12px);
  position: relative;
  z-index: 5;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.crumb {
  color: #8395a8;
  font-size: 12.5px;
  letter-spacing: 0.3px;
}

.crumb.current {
  color: #173451;
  font-family: var(--tpt-serif);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.6px;
}

.crumb-sep {
  color: #aab8c7;
  font-size: 11px;
}

.menu-badge {
  margin-left: 4px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 5px 12px 5px 6px;
  border: 1px solid rgba(213, 225, 236, 0.95);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 4px 14px rgba(20, 52, 82, 0.04);
  cursor: pointer;
  outline: none;
  transition: border-color 0.2s ease, background 0.2s ease, box-shadow 0.2s ease;
}

.user-info:hover {
  border-color: #a9bfd3;
  background: #ffffff;
  box-shadow: 0 6px 16px rgba(20, 52, 82, 0.07);
}

.user-avatar {
  flex: none;
  color: #f7fbff;
  background: linear-gradient(145deg, #4a86c2, #1d4c78);
  font-family: var(--tpt-serif);
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(24, 74, 119, 0.22);
}

.user-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.25;
}

.user-text strong {
  color: #243d54;
  font-size: 13px;
  font-weight: 600;
}

.user-text em {
  color: #8699ac;
  font-size: 10px;
  font-style: normal;
  letter-spacing: 0.4px;
}

.user-caret {
  margin-left: 1px;
  color: #92a6b9;
  font-size: 12px;
}

.main {
  padding: 0;
  overflow: auto;
}
</style>
