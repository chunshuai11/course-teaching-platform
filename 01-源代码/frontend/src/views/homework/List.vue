<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="filters.courseId" placeholder="全部课程" clearable style="width: 180px">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="filters.classId" placeholder="全部班级" clearable style="width: 180px">
        <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="filters.status" placeholder="提交状态" clearable style="width: 140px">
        <el-option label="未开始" value="NOT_STARTED" />
        <el-option label="进行中" value="IN_PROGRESS" />
        <el-option label="已截止" value="ENDED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-if="canManage" type="success" style="margin-left: auto" @click="openEdit(null)">布置作业</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="title" label="作业名称" min-width="200" />
      <el-table-column prop="courseName" label="课程" width="140" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="deadline" label="截止时间" width="170" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="canManage" label="提交进度" width="180">
        <template #default="{ row }">
          <el-progress :percentage="percent(row)" :format="() => row.submittedCount + '/' + row.totalCount" />
        </template>
      </el-table-column>
      <el-table-column v-else label="我的成绩" width="100">
        <template #default="{ row }">
          <template v-if="row.mySubmitted">
            <el-tag v-if="row.myScore != null" type="success">{{ row.myScore }}</el-tag>
            <el-tag v-else type="warning">待批改</el-tag>
          </template>
          <span v-else style="color: #c0c4cc">未提交</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="$router.push('/homework/detail/' + row.id)">
            {{ canManage ? '查看/批改' : '查看/提交' }}</el-button>
          <template v-if="canManage">
            <template v-if="row.mine">
              <el-button size="small" @click="openEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
            </template>
            <el-tag v-else type="warning" size="small" effect="dark">非本人课程</el-tag>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.page" @current-change="p => { query.page = p; load() }" />

    <el-dialog v-model="editVisible" :title="editing.id ? '编辑作业' : '布置作业'" width="760px" top="5vh">
      <el-form label-width="90px">
        <el-form-item label="作业名称" required><el-input v-model="editing.title" /></el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="课程" required>
              <el-select v-model="editing.courseId" style="width: 220px" @change="onCourseChange">
                <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" required>
              <el-select v-model="editing.classId" style="width: 220px">
                <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-date-picker v-model="editing.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 220px" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止时间" required>
              <el-date-picker v-model="editing.deadline" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 220px" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="关联知识点">
          <el-select v-model="editing.kpIds" multiple filterable placeholder="选择知识点" style="width: 100%">
            <el-option v-for="kp in points" :key="kp.id" :label="kp.name" :value="kp.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="作业要求">
          <RichEditor v-model="editing.content" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import RichEditor from '../../components/RichEditor.vue'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const list = ref([])
const total = ref(0)
const loading = ref(false)
const courses = ref([])
const classes = ref([])
const points = ref([])
const query = reactive({ page: 1, size: 10, courseId: null, classId: null, status: '' })
const filters = reactive({ courseId: null, classId: null, status: '' })
const editVisible = ref(false)
const editing = reactive({ id: null, title: '', courseId: null, classId: null, startTime: null, deadline: null, content: '', kpIds: [] })

const statusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已截止' }[s] || s)
const statusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')

function percent(row) {
  if (!row.totalCount) return 0
  return Math.round((row.submittedCount / row.totalCount) * 100)
}

function reset() {
  filters.courseId = null
  filters.classId = null
  filters.status = ''
  search()
}

function search() {
  query.courseId = filters.courseId || null
  query.classId = filters.classId || null
  query.status = filters.status || ''
  query.page = 1
  load()
}

async function load() {
  loading.value = true
  try {
    const data = await request.get('/homework/list', { params: query })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

async function openEdit(row) {
  if (row) {
    const d = await request.get(`/homework/${row.id}`)
    Object.assign(editing, {
      id: d.id, title: d.title, courseId: d.courseId, classId: d.classId,
      startTime: d.startTime, deadline: d.deadline, content: d.content || '',
      kpIds: (d.knowledgePoints || []).map(k => k.id)
    })
    await onCourseChange()
  } else {
    Object.assign(editing, {
      id: null, title: '', courseId: null, classId: null,
      startTime: null, deadline: null, content: '', kpIds: []
    })
  }
  editVisible.value = true
}

async function onCourseChange() {
  if (editing.courseId) {
    points.value = await request.get('/knowledge/point/list', { params: { courseId: editing.courseId } })
  }
}

async function save() {
  if (!editing.title || !editing.courseId || !editing.classId || !editing.deadline) {
    ElMessage.warning('请填写完整信息(作业名称/课程/班级/截止时间)')
    return
  }
  if (editing.id) {
    await request.put(`/homework/${editing.id}`, editing)
  } else {
    await request.post('/homework', editing)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`删除作业「${row.title}」及其提交记录？`, '警告', { type: 'warning' })
  await request.delete(`/homework/${row.id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const qc = Number(route.query.courseId)
  if (qc) filters.courseId = qc
  search()
  const [cs, cl] = await Promise.all([request.get('/course/all'), request.get('/class/all')])
  courses.value = store.role === 'TEACHER'
    ? cs.filter(c => c.teacherId === store.user?.id)
    : cs
  classes.value = store.role === 'TEACHER'
    ? cl.filter(c => c.headTeacherId === store.user?.id)
    : cl
})
</script>
