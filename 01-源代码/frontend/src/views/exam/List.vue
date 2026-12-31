<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="filters.courseId" placeholder="全部课程" clearable style="width: 180px">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="filters.status" placeholder="考试状态" clearable style="width: 140px">
        <el-option label="未开始" value="NOT_STARTED" />
        <el-option label="进行中" value="IN_PROGRESS" />
        <el-option label="已结束" value="ENDED" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-if="canManage" type="success" style="margin-left: auto" @click="openCreate">创建考试</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="title" label="考试名称" min-width="180" />
      <el-table-column prop="courseName" label="课程" width="130" />
      <el-table-column prop="duration" label="时长(分)" width="90" />
      <el-table-column prop="startTime" label="开始时间" width="170" />
      <el-table-column prop="endTime" label="结束时间" width="170" />
      <el-table-column label="关联班级" min-width="140">
        <template #default="{ row }">
          <el-tag v-for="n in row.classNames" :key="n" size="small" style="margin-right: 4px">{{ n }}</el-tag>
          <span v-if="!row.classNames.length" style="color: #c0c4cc">课程全体</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusName(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="!canManage" label="我的成绩" width="100">
        <template #default="{ row }">
          <template v-if="row.myRecord">
            <el-tag v-if="row.myRecord.finalScore != null" type="success">{{ row.myRecord.finalScore }}</el-tag>
            <el-tag v-else-if="row.myRecord.status === 'SUBMITTED'" type="warning">待批改</el-tag>
            <el-tag v-else type="info">未交卷</el-tag>
          </template>
          <span v-else style="color: #c0c4cc">未参加</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <template v-if="canManage">
            <template v-if="row.mine">
              <el-button size="small" type="primary" @click="$router.push('/exam/detail/' + row.id)">管理</el-button>
              <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
            </template>
            <el-tag v-else type="warning" size="small" effect="dark">非本人课程</el-tag>
          </template>
          <template v-else>
            <el-button v-if="row.myRecord && row.myRecord.finalScore != null" size="small" type="primary"
                       @click="$router.push('/exam/result/' + row.myRecord.id)">查看成绩</el-button>
            <el-button v-else-if="row.status === 'IN_PROGRESS'" size="small" type="success"
                       @click="$router.push('/exam/take/' + row.id)">
              {{ row.myRecord ? '继续答题' : '开始考试' }}</el-button>
            <el-button v-else-if="row.myRecord" size="small" type="primary"
                       @click="$router.push('/exam/result/' + row.myRecord.id)">查看答卷</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                   :page-size="query.size" :current-page="query.page" @current-change="p => { query.page = p; load() }" />

    <el-dialog v-model="createVisible" title="创建考试" width="520px">
      <el-form label-width="90px">
        <el-form-item label="考试名称" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="课程" required>
          <el-select v-model="form.courseId" style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="时长(分钟)" required>
          <el-input-number v-model="form.duration" :min="1" :max="300" />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关联班级">
          <el-select v-model="form.classIds" multiple placeholder="不选则为课程全体学生" style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="create">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
const router = useRouter()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const list = ref([])
const total = ref(0)
const loading = ref(false)
const courses = ref([])
const classes = ref([])
const query = reactive({ page: 1, size: 10, courseId: null, status: '' })
const filters = reactive({ courseId: null, status: '' })
const createVisible = ref(false)
const form = reactive({ title: '', courseId: null, duration: 60, startTime: null, endTime: null, classIds: [] })

const statusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已结束' }[s] || s)
const statusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')

function reset() {
  filters.courseId = null
  filters.status = ''
  search()
}

function search() {
  query.courseId = filters.courseId || null
  query.status = filters.status || ''
  query.page = 1
  load()
}

async function load() {
  loading.value = true
  try {
    const data = await request.get('/exam/list', { params: query })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { title: '', courseId: null, duration: 60, startTime: null, endTime: null, classIds: [] })
  createVisible.value = true
}

async function create() {
  if (!form.title || !form.courseId || !form.startTime || !form.endTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  const id = await request.post('/exam', form)
  ElMessage.success('创建成功，请添加题目')
  createVisible.value = false
  router.push('/exam/detail/' + id)
}

async function remove(row) {
  await ElMessageBox.confirm(`删除考试「${row.title}」？`, '警告', { type: 'warning' })
  await request.delete(`/exam/${row.id}`)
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
