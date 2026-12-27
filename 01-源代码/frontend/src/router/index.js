import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据看板' } },

      // 管理员
      { path: 'admin/users', name: 'admin-users', component: () => import('../views/admin/Users.vue'), meta: { title: '用户管理', roles: ['ADMIN'] } },
      { path: 'admin/logs', name: 'admin-logs', component: () => import('../views/admin/Logs.vue'), meta: { title: '操作日志', roles: ['ADMIN'] } },

      // 课程
      { path: 'course/list', name: 'course-list', component: () => import('../views/course/List.vue'), meta: { title: '课程管理' } },
      { path: 'course/detail/:id', name: 'course-detail', component: () => import('../views/course/Detail.vue'), meta: { title: '课程详情' } },
      { path: 'course/edit/:id?', name: 'course-edit', component: () => import('../views/course/Edit.vue'), meta: { title: '课程编辑', roles: ['TEACHER'] } },

      // 班级
      { path: 'class/list', name: 'class-list', component: () => import('../views/class/List.vue'), meta: { title: '班级管理' } },
      { path: 'class/detail/:id', name: 'class-detail', component: () => import('../views/class/Detail.vue'), meta: { title: '班级详情' } },

      // 题库
      { path: 'class/my', name: 'class-my', component: () => import('../views/student/MyClass.vue'), meta: { title: '我的班级', roles: ['STUDENT'] } },
      { path: 'question/index', name: 'question-index', component: () => import('../views/question/Index.vue'), meta: { title: '题型与题库', roles: ['ADMIN', 'TEACHER'] } },

      // 作业
      { path: 'homework/list', name: 'homework-list', component: () => import('../views/homework/List.vue'), meta: { title: '作业管理' } },
      { path: 'homework/detail/:id', name: 'homework-detail', component: () => import('../views/homework/Detail.vue'), meta: { title: '作业详情' } },
      { path: 'homework/unsubmitted/:id', name: 'homework-unsubmitted', component: () => import('../views/homework/Unsubmitted.vue'), meta: { title: '未提交名单', roles: ['ADMIN', 'TEACHER'] } },

      // 考试
      { path: 'exam/list', name: 'exam-list', component: () => import('../views/exam/List.vue'), meta: { title: '考试管理' } },
      { path: 'exam/detail/:id', name: 'exam-detail', component: () => import('../views/exam/Detail.vue'), meta: { title: '考试详情' } },
      { path: 'exam/take/:id', name: 'exam-take', component: () => import('../views/exam/Take.vue'), meta: { title: '在线考试', roles: ['STUDENT'] } },
      { path: 'exam/result/:recordId', name: 'exam-result', component: () => import('../views/exam/Result.vue'), meta: { title: '考试结果' } },

      // 知识图谱
      { path: 'knowledge/index', name: 'knowledge-index', component: () => import('../views/knowledge/Index.vue'), meta: { title: '课程知识图谱' } },

      // 实验
      { path: 'experiment/list', name: 'experiment-list', component: () => import('../views/experiment/List.vue'), meta: { title: '实验管理' } },
      { path: 'experiment/detail/:id', name: 'experiment-detail', component: () => import('../views/experiment/Detail.vue'), meta: { title: '实验详情' } },

      // AI助教
      { path: 'ai/chat', name: 'ai-chat', component: () => import('../views/ai/Chat.vue'), meta: { title: 'AI助教', roles: ['STUDENT'] } },

      // 个人中心
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('tpt_token')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  const user = JSON.parse(localStorage.getItem('tpt_user') || 'null')
  if (to.meta && to.meta.roles && user) {
    if (!to.meta.roles.includes(user.role)) {
      next('/dashboard')
      return
    }
  }
  next()
})

export default router
