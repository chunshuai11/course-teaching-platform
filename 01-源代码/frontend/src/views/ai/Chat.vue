<template>
  <div style="display: flex; height: calc(100vh - 60px)">
    <!-- 会话列表 -->
    <div class="side">
      <el-button type="primary" style="width: 100%; margin-bottom: 12px" @click="newSession">＋ 新建会话</el-button>
      <div class="side-scroll">
        <div v-for="s in sessions" :key="s.id" class="session-item" :class="{ active: s.id === currentId }"
             @click="openSession(s)">
          <div class="s-title">{{ s.title }}</div>
          <div class="s-time">{{ (s.updatedAt || '').slice(5, 16) }} · {{ s.messageCount }}条</div>
        </div>
        <el-empty v-if="!sessions.length" description="暂无会话" :image-size="50" />
      </div>
      <el-divider style="margin: 8px 0" />
      <div class="hw-title">作业AI解析菜单</div>
      <div class="side-scroll" style="flex: 1">
        <div v-for="h in homeworks" :key="h.id" class="session-item" @click="analyzeHomework(h)">
          <div class="s-title">📝 {{ h.title }}</div>
          <div class="s-time">{{ h.courseName }} · 截止 {{ (h.deadline || '').slice(5, 16) }}</div>
        </div>
        <el-empty v-if="!homeworks.length" description="暂无作业" :image-size="50" />
      </div>
    </div>

    <!-- 聊天区 -->
    <div class="chat">
      <div class="chat-head">
        {{ currentSession?.title || 'AI助教' }}
      </div>
      <div class="chat-body" ref="bodyRef">
        <div v-if="!messages.length" class="welcome">
          <h3>你好！我是课程AI助教 🤖</h3>
          <p>我可以帮你解析作业、讲解知识点、查找练习题。</p>
          <p>点击左侧「作业AI解析菜单」可一键解析作业；或直接输入问题。</p>
        </div>
        <div v-for="(m, i) in messages" :key="i" class="msg-row" :class="m.role === 'user' ? 'from-user' : 'from-ai'">
          <div class="avatar" :class="m.role === 'user' ? 'avatar-user' : 'avatar-ai'">
            {{ m.role === 'user' ? '我' : 'AI' }}
          </div>
          <div class="bubble" :class="m.role === 'user' ? 'bubble-user' : 'bubble-ai'">{{ m.content }}</div>
        </div>
        <div v-if="typing" class="msg-row from-ai">
          <div class="avatar avatar-ai">AI</div>
          <div class="bubble bubble-ai">正在思考...</div>
        </div>
      </div>
      <div class="chat-input">
        <el-input v-model="input" type="textarea" :rows="2" resize="none" placeholder="输入你的问题，Ctrl+Enter 发送"
                  @keydown.ctrl.enter.prevent="send" />
        <el-button type="primary" style="margin-left: 8px; height: 54px" :loading="typing" @click="send">发送</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../api/request'

const route = useRoute()
const sessions = ref([])
const homeworks = ref([])
const currentId = ref(null)
const currentSession = ref(null)
const messages = ref([])
const input = ref('')
const typing = ref(false)
const bodyRef = ref(null)

async function loadSessions() {
  sessions.value = await request.get('/ai/session/list')
}

async function loadHomeworks() {
  const data = await request.get('/homework/list', { params: { page: 1, size: 50 } })
  homeworks.value = data.list
}

function scrollToBottom() {
  nextTick(() => {
    if (bodyRef.value) {
      bodyRef.value.scrollTop = bodyRef.value.scrollHeight
    }
  })
}

async function openSession(s) {
  currentId.value = s.id
  currentSession.value = s
  messages.value = await request.get(`/ai/session/${s.id}/messages`)
  scrollToBottom()
}

async function newSession() {
  const s = await request.post('/ai/session', { title: '新会话' })
  await loadSessions()
  await openSession(s)
}

async function send() {
  const text = input.value.trim()
  if (!text) return
  if (!currentId.value) {
    await newSession()
  }
  input.value = ''
  messages.value.push({ role: 'user', content: text })
  typing.value = true
  scrollToBottom()
  try {
    const res = await request.post('/ai/chat', { sessionId: currentId.value, message: text })
    messages.value.push(res.message)
    currentSession.value.title = currentSession.value.title
    await loadSessions()
  } finally {
    typing.value = false
    scrollToBottom()
  }
}

async function analyzeHomework(h) {
  try {
    const res = await request.post('/ai/analyze', { homeworkId: h.id })
    ElMessage.success('已生成AI解析')
    await loadSessions()
    await openSession(res.session)
  } catch (e) {
    // 已提示
  }
}

onMounted(async () => {
  await Promise.all([loadSessions(), loadHomeworks()])
  if (sessions.value.length) {
    await openSession(sessions.value[0])
  }
  if (route.query.analyze) {
    const hw = homeworks.value.find(h => String(h.id) === String(route.query.analyze))
    if (hw) {
      analyzeHomework(hw)
    }
  }
})
</script>

<style scoped>
.side {
  width: 280px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  padding: 16px;
  display: flex;
  flex-direction: column;
}
.side-scroll {
  overflow: auto;
}
.session-item {
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
  margin-bottom: 6px;
}
.session-item:hover {
  background: #f0f5ff;
}
.session-item.active {
  background: #e6f0ff;
}
.s-title {
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.s-time {
  font-size: 11px;
  color: #b0b3b8;
  margin-top: 4px;
}
.hw-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}
.chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #f5f6f8;
}
.chat-head {
  height: 48px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-weight: 600;
}
.chat-body {
  flex: 1;
  overflow: auto;
  padding: 20px;
}
.welcome {
  text-align: center;
  color: #909399;
  margin-top: 120px;
  line-height: 2.2;
}
.msg-row {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
}
.from-user {
  flex-direction: row-reverse;
}
.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 13px;
  flex-shrink: 0;
}
.avatar-ai {
  background: linear-gradient(135deg, #409EFF, #36cfc9);
}
.avatar-user {
  background: #a0cfff;
}
.bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
.bubble-ai {
  background: #fff;
  margin-left: 10px;
  border-top-left-radius: 2px;
}
.bubble-user {
  background: #409EFF;
  color: #fff;
  margin-right: 10px;
  border-top-right-radius: 2px;
}
.chat-input {
  display: flex;
  align-items: flex-end;
  padding: 14px 20px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}
</style>
