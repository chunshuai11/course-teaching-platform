<template>
  <div v-if="data.id">
    <BackButton fallback="/class/list" />
    <div class="banner">
      <div class="banner-left">
        <h2 class="banner-title">
          {{ data.name }}
          <el-tag effect="dark" size="small" style="vertical-align: 3px">{{ data.grade || '未分年级' }}</el-tag>
        </h2>
        <div class="banner-meta">
          <span class="meta-item"><el-icon><School /></el-icon>专业：{{ data.major || '-' }}</span>
          <span class="meta-item"><el-icon><User /></el-icon>班主任：{{ data.headTeacherName || '-' }}</span>
          <span class="meta-item"><el-icon><Avatar /></el-icon>人数：{{ data.studentCount }} 人</span>
          <span class="meta-item"><el-icon><Calendar /></el-icon>成立：{{ (data.createdAt || '').slice(0, 10) }}</span>
        </div>
      </div>
      <div v-if="canManage" class="banner-actions">
        <el-button plain @click="openEdit">编辑班级</el-button>
        <el-button plain @click="importVisible = true">批量导入学生</el-button>
        <el-button plain @click="addVisible = true">手动添加学生</el-button>
        <el-button plain type="danger" @click="remove">删除班级</el-button>
      </div>
    </div>

    <div class="page-card" style="margin: 16px 16px 0">
      <el-tabs v-model="tab">
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="3" border style="margin-top: 8px">
            <el-descriptions-item label="班级名称">{{ data.name }}</el-descriptions-item>
            <el-descriptions-item label="年级">{{ data.grade || '-' }}</el-descriptions-item>
            <el-descriptions-item label="专业">{{ data.major || '-' }}</el-descriptions-item>
            <el-descriptions-item label="班主任">{{ data.headTeacherName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="学生人数">{{ data.studentCount }} 人</el-descriptions-item>
            <el-descriptions-item label="成立时间">{{ (data.createdAt || '').slice(0, 10) || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane :label="`学生名单（${(data.students || []).length}）`" name="students">
          <el-table :data="data.students || []" stripe empty-text="暂无学生">
            <el-table-column type="index" label="#" width="60" align="center" />
            <el-table-column prop="studentNo" label="学号" width="150" />
            <el-table-column prop="realName" label="姓名" width="130" />
            <el-table-column prop="username" label="用户名" width="140" />
            <el-table-column prop="email" label="邮箱" min-width="180" />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="canManage" label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button size="small" type="danger" link @click="removeStudent(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane :label="`关联课程（${(data.courses || []).length}）`" name="courses">
          <el-table :data="data.courses || []" size="small" empty-text="暂未关联课程">
            <el-table-column prop="name" label="课程名称" min-width="180" />
            <el-table-column prop="teacherName" label="授课教师" width="130" />
            <el-table-column label="操作" width="90" align="center">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="$router.push('/course/detail/' + row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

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
// 班级管理服务教师角色，且只有班主任可以管理自己的班级
const canManage = computed(() => store.role === 'TEACHER'
  && data.value.headTeacherId === store.user?.id)
const data = ref({})
const tab = ref('info')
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
.banner {
  margin: 16px 16px 0;
  padding: 22px 28px;
  border-radius: 10px;
  background: linear-gradient(100deg, #3b7fe0 0%, #4a9eff 55%, #36cfc9 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}
.banner-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 10px;
}
.banner-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 26px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.92);
}
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}
.banner-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}
</style>
