<template>
  <div class="page-card">
    <div class="toolbar">
      <h3>班级列表</h3>
      <el-button v-if="canManage" type="success" style="margin-left: auto" @click="openCreate">创建班级</el-button>
    </div>

    <div v-for="g in groups" :key="g.grade" style="margin-bottom: 24px">
      <h4 style="margin-bottom: 12px; color: #409EFF">{{ g.grade }}</h4>
      <el-row :gutter="16">
        <el-col v-for="c in g.classes" :key="c.id" :span="8">
          <div class="class-card" :style="{ borderTop: '3px solid ' + cardColor(c.name) }" @click="$router.push('/class/detail/' + c.id)">
            <div class="class-name"><el-icon :color="cardColor(c.name)"><School /></el-icon>{{ c.name }}</div>
            <div class="class-info">
              <span>专业：{{ c.major || '-' }}</span>
              <span>班主任：{{ c.headTeacherName || '-' }}</span>
              <span>学生人数：{{ c.studentCount }}</span>
              <span>成立时间：{{ (c.createdAt || '').slice(0, 10) }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    <el-empty v-if="!groups.length" description="暂无班级" />

    <el-dialog v-model="createVisible" title="创建班级" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="年级" required>
          <el-select v-model="form.grade" placeholder="选择年级" style="width: 100%">
            <el-option v-for="g in gradeOptions" :key="g" :label="g" :value="g" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业"><el-input v-model="form.major" /></el-form-item>
        <el-form-item label="班级名称" required><el-input v-model="form.name" placeholder="如：计算机1班" /></el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="form.headTeacherId" placeholder="选择教师" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="create">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const store = useUserStore()
// 班级管理服务教师角色，管理员只读查看
const canManage = computed(() => ['TEACHER'].includes(store.role))
const groups = ref([])
const teachers = ref([])
const createVisible = ref(false)
const form = reactive({ grade: '', major: '', name: '', headTeacherId: null })

const nowYear = new Date().getFullYear()
const gradeOptions = []
for (let i = 0; i < 5; i++) {
  gradeOptions.push(`${nowYear - i}级`)
}

const CARD_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0', '#00BCD4']

function cardColor(name) {
  const s = name || ''
  let h = 0
  for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) % 997
  return CARD_COLORS[h % CARD_COLORS.length]
}

async function load() {
  groups.value = await request.get('/class/list')
}

function openCreate() {
  Object.assign(form, { grade: '', major: '', name: '', headTeacherId: null })
  createVisible.value = true
}

async function create() {
  if (!form.name || !form.grade) {
    ElMessage.warning('请填写年级和班级名称')
    return
  }
  await request.post('/class', form)
  ElMessage.success('创建成功')
  createVisible.value = false
  load()
}

onMounted(async () => {
  load()
  teachers.value = await request.get('/user/teachers')
})
</script>

<style scoped>
.class-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 12px;
  background: #fff;
}
.class-card:hover {
  box-shadow: 0 6px 18px rgba(64, 158, 255, 0.16);
  transform: translateY(-2px);
}
.class-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.class-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}
</style>
