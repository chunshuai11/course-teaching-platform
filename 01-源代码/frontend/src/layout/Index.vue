<template>
  <el-container style="height: 100%">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon :size="26" color="#409EFF"><School /></el-icon>
        <span>课程智慧教学平台</span>
      </div>
      <el-menu :default-active="$route.path" router background-color="#001529" text-color="#c0c4cc"
               active-text-color="#409EFF" style="border-right: none">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title || '' }}</div>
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
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const user = computed(() => store.user || {})

const roleName = computed(() => {
  const map = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
  return map[store.role] || store.role
})

const avatarText = computed(() => (user.value.realName || user.value.username || '?').slice(0, 1))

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
  background: #001529;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-title {
  font-size: 16px;
  font-weight: 600;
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
