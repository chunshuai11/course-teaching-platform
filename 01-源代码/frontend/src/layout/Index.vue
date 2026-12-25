<template>
  <el-container style="height: 100%">
    <el-aside width="224px" class="aside">
      <div class="logo">
        <svg viewBox="0 0 48 48" width="30" height="30" xmlns="http://www.w3.org/2000/svg">
          <path d="M4 20 L24 10 L44 20 L24 30 Z" fill="#ffd666" />
          <path d="M4 20 L24 30 L44 20" fill="none" stroke="#e6a23c" stroke-width="1.5" />
          <path d="M24 30 L24 40" stroke="#e6a23c" stroke-width="2.5" stroke-linecap="round" />
          <circle cx="24" cy="42" r="3" fill="#ffd666" stroke="#e6a23c" stroke-width="1.5" />
          <path d="M44 20 L44 33" stroke="#409EFF" stroke-width="2.5" stroke-linecap="round" />
        </svg>
        <span>课程智慧教学平台</span>
      </div>
      <el-menu :default-active="$route.path" router background-color="transparent" text-color="#c0c4cc"
               active-text-color="#409EFF" style="border-right: none">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span style="flex: 1">{{ item.title }}</span>
          <el-badge v-if="showBadge(item)" :value="pendingBadge" :max="99" class="menu-badge" />
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">
          <span class="crumb">首页</span>
          <el-icon class="crumb-sep"><ArrowRight /></el-icon>
          <span class="crumb current">{{ $route.meta.title || '' }}</span>
        </div>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <el-avatar :size="32" style="background: #409EFF">{{ avatarText }}</el-avatar>
            <span style="margin-left: 8px">{{ user.realName || user.username }}</span>
            <el-tag size="small" style="margin-left: 8px">{{ roleName }}</el-tag>
            <el-icon style="margin-left: 4px"><ArrowDown /></el-icon>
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
.aside {
  background: linear-gradient(180deg, #001529 0%, #002140 60%, #001529 100%);
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  letter-spacing: 1px;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}
.crumb {
  font-size: 15px;
  color: #909399;
}
.crumb.current {
  font-weight: 600;
  color: #303133;
}
.crumb-sep {
  color: #c0c4cc;
  font-size: 12px;
}
.menu-badge {
  margin-left: 4px;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  outline: none;
}
.main {
  padding: 0;
  overflow: auto;
}
</style>
