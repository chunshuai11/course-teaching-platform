<template>
  <div v-if="data.id">
    <BackButton fallback="/class/list" />
    <div class="page-card">
      <div class="head">
        <div>
          <h2>{{ data.name }}</h2>
          <p class="sub">{{ data.grade || '-' }} ｜ {{ data.major || '-' }} ｜ 班主任：{{ data.headTeacherName || '-' }}
            ｜ 成立时间：{{ (data.createdAt || '').slice(0, 10) }}</p>
        </div>
        <div v-if="canManage">
          <el-button @click="openEdit">编辑班级</el-button>
          <el-button type="primary" @click="importVisible = true">批量导入学生</el-button>
          <el-button @click="addVisible = true">手动添加学生</el-button>
          <el-button type="danger" plain @click="remove">删除班级</el-button>
        </div>
      </div>
    </div>

    <el-row :gutter="16" style="margin: 0 16px">
      <el-col :span="14">
        <div class="page-card" style="margin: 0">
          <h3>学生名单（{{ (data.students || []).length }}人）</h3>
          <el-table :data="data.students || []" stripe style="margin-top: 10px">
            <el-table-column prop="studentNo" label="学号" width="130" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column prop="username" label="用户名" width="130" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="canManage" label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="danger" @click="removeStudent(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="page-card" style="margin: 0">
          <h3>关联课程</h3>
          <el-table :data="data.courses || []" size="small" style="margin-top: 10px">
            <el-table-column prop="name" label="课程名称" />
            <el-table-column prop="teacherName" label="授课教师" width="110" />
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- 编辑班级 -->
    <el-dialog v-model="editVisible" title="编辑班级" width="460px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="年级" required>
          <el-select v-model="editForm.grade" placeholder="选择年级" style="width: 100%">
            <el-option v-for="g in gradeOptions" :key="g" :label="g" :value="g" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业"><el-input v-model="editForm.major" /></el-form-item>
        <el-form-item label="班级名称" required><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="editForm.headTeacherId" placeholder="选择教师" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 手动添加 -->
    <el-dialog v-model="addVisible" title="手动添加学生" width="420px">
      <el-alert type="info" :closable="false" title="输入已存在的学生账号学号，关联到本班级" style="margin-bottom: 12px" />
      <el-input v-model="studentNo" placeholder="请输入学号" />
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="addStudent">添加</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入 -->
    <el-dialog v-model="importVisible" title="批量导入学生名单" width="600px">
      <el-alert type="info" :closable="false" style="margin-bottom: 12px">
        <p>每行一条学生信息，格式：<b>学号,姓名</b>（逗号分隔），未建立账号的学生将自动创建，默认密码 123456。</p>
        <p>示例：</p>
        <p style="font-family: monospace">2024010101,张伟<br>2024010102,李娜</p>
      </el-alert>
      <el-input v-model="importText" type="textarea" :rows="8" placeholder="学号,姓名" />
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :loading="importing" @click="doImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
// 班级管理服务教师角色，管理员只读查看
const canManage = computed(() => ['TEACHER'].includes(store.role))
const data = ref({})
const addVisible = ref(false)
const importVisible = ref(false)
const importing = ref(false)
const studentNo = ref('')
const importText = ref('')
const editVisible = ref(false)
const teachers = ref([])
const editForm = reactive({ grade: '', major: '', name: '', headTeacherId: null })

const nowYear = new Date().getFullYear()
const gradeOptions = []
for (let i = 0; i < 5; i++) {
  gradeOptions.push(`${nowYear - i}级`)
}

async function load() {
  data.value = await request.get(`/class/${route.params.id}`)
}

function openEdit() {
  Object.assign(editForm, {
    grade: data.value.grade || '',
    major: data.value.major || '',
    name: data.value.name,
    headTeacherId: data.value.headTeacherId
  })
  editVisible.value = true
}

async function saveEdit() {
  if (!editForm.name || !editForm.grade) {
    ElMessage.warning('请填写年级和班级名称')
    return
  }
  await request.put(`/class/${route.params.id}`, editForm)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function addStudent() {
  if (!studentNo.value) {
    ElMessage.warning('请输入学号')
    return
  }
  await request.post(`/class/${route.params.id}/addStudent`, { studentNo: studentNo.value })
  ElMessage.success('添加成功')
  addVisible.value = false
  studentNo.value = ''
  load()
}

async function removeStudent(row) {
  await ElMessageBox.confirm(`将学生「${row.realName}」移出班级？`, '提示', { type: 'warning' })
  await request.delete(`/class/${route.params.id}/student/${row.id}`)
  ElMessage.success('已移除')
  load()
}

async function doImport() {
  const rows = importText.value.split('\n').map(l => l.trim()).filter(Boolean).map(line => {
    const parts = line.split(/[,，\t]/).map(s => s.trim())
    return { studentNo: parts[0] || '', name: parts[1] || '' }
  })
  if (!rows.length) {
    ElMessage.warning('请输入学生名单')
    return
  }
  importing.value = true
  try {
    const res = await request.post(`/class/${route.params.id}/importStudents`, { rows })
    if (res.failed && res.failed.length) {
      const lines = res.failed.map(f => `· ${f.studentNo}（${f.name}）：${f.reason}`).join('\n')
      await ElMessageBox.alert(
        `成功导入：新建账号 ${res.created} 个，加入班级 ${res.added} 人。\n\n以下 ${res.failed.length} 条未导入：\n\n${lines}`,
        '导入结果', { confirmButtonText: '知道了' })
    } else {
      ElMessage.success(`导入完成：新建账号 ${res.created} 个，加入班级 ${res.added} 人`)
    }
    importVisible.value = false
    importText.value = ''
    load()
  } finally {
    importing.value = false
  }
}

async function remove() {
  await ElMessageBox.confirm('删除班级将同时删除班级学生关系及其作业数据，确认删除？', '警告', { type: 'warning' })
  await request.delete(`/class/${route.params.id}`)
  ElMessage.success('删除成功')
  router.push('/class/list')
}

onMounted(async () => {
  load()
  teachers.value = await request.get('/user/teachers')
})
</script>

<style scoped>
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sub {
  color: #909399;
  margin-top: 8px;
}
</style>
