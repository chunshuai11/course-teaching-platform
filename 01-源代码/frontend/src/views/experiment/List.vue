<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="filters.courseId" placeholder="全部课程" clearable style="width: 200px">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-if="canManage" type="success" style="margin-left: auto" @click="openEdit(null)">创建实验</el-button>
    </div>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="实验名称" min-width="200" />
      <el-table-column prop="courseName" label="课程" width="140" />
      <el-table-column prop="language" label="语言" width="90" />
      <el-table-column prop="timeLimitMs" label="时限(ms)" width="100" />
      <el-table-column v-if="canManage" prop="submitCount" label="提交次数" width="100" />
      <el-table-column v-else label="我的最好成绩" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.myBestScore != null" :type="row.myBestStatus === 'PASS' ? 'success' : 'warning'">
            {{ row.myBestScore }}</el-tag>
          <span v-else style="color: #c0c4cc">未提交</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="$router.push('/experiment/detail/' + row.id)">
            {{ isStudent ? '开始实验' : '查看' }}</el-button>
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

    <el-dialog v-model="editVisible" :title="editing.id ? '编辑实验' : '创建实验'" width="760px" top="5vh">
      <el-form label-width="100px">
        <el-form-item label="实验名称" required><el-input v-model="editing.title" /></el-form-item>
        <el-form-item label="所属课程" required>
          <el-select v-model="editing.courseId" style="width: 240px" @change="onCourseChange">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="实验要求">
          <RichEditor v-model="editing.description" />
        </el-form-item>
        <el-form-item label="起始模板代码">
          <el-input v-model="editing.starterCode" type="textarea" :rows="6" class="code-input" placeholder="public class Main { ... }" />
        </el-form-item>
        <el-form-item label="测试用例">
          <el-input v-model="editing.testCases" type="textarea" :rows="4" class="code-input"
                    placeholder='[{"input": "1 2", "expected": "3"}]' />
        </el-form-item>
        <el-form-item label="运行时限(ms)">
          <el-input-number v-model="editing.timeLimitMs" :min="1000" :max="60000" :step="1000" />
        </el-form-item>
        <el-form-item label="关联知识点">
          <el-select v-model="editing.kpIds" multiple filterable placeholder="选择知识点" style="width: 100%">
            <el-option v-for="kp in points" :key="kp.id" :label="kp.name" :value="kp.id" />
          </el-select>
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
const isStudent = computed(() => store.role === 'STUDENT')
const list = ref([])
const total = ref(0)
const loading = ref(false)
const courses = ref([])
const points = ref([])
const query = reactive({ page: 1, size: 10, courseId: null })
const filters = reactive({ courseId: null })
const editVisible = ref(false)
const editing = reactive({ id: null, title: '', courseId: null, description: '', starterCode: '', testCases: '', timeLimitMs: 5000, kpIds: [] })

async function load() {
  loading.value = true
  try {
    const data = await request.get('/experiment/list', { params: query })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function reset() {
  filters.courseId = null
  search()
}

function search() {
  query.courseId = filters.courseId || null
  query.page = 1
  load()
}

async function onCourseChange() {
  if (editing.courseId) {
    points.value = await request.get('/knowledge/point/list', { params: { courseId: editing.courseId } })
  }
}

async function openEdit(row) {
  if (row) {
    const d = await request.get(`/experiment/${row.id}`)
    Object.assign(editing, {
      id: d.id, title: d.title, courseId: d.courseId, description: d.description || '',
      starterCode: d.starterCode || '', testCases: d.testCases || '', timeLimitMs: d.timeLimitMs,
      kpIds: (d.knowledgePoints || []).map(k => k.id)
    })
    await onCourseChange()
  } else {
    Object.assign(editing, { id: null, title: '', courseId: null, description: '', starterCode: '', testCases: '', timeLimitMs: 5000, kpIds: [] })
  }
  editVisible.value = true
}

async function save() {
  if (!editing.title || !editing.courseId) {
    ElMessage.warning('请填写实验名称和课程')
    return
  }
  if (editing.id) {
    await request.put(`/experiment/${editing.id}`, editing)
  } else {
    await request.post('/experiment', editing)
  }
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`删除实验「${row.title}」？`, '警告', { type: 'warning' })
  await request.delete(`/experiment/${row.id}`)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const qc = Number(route.query.courseId)
  if (qc) filters.courseId = qc
  search()
  const cs = await request.get('/course/all')
  courses.value = store.role === 'TEACHER'
    ? cs.filter(c => c.teacherId === store.user?.id)
    : cs
})
</script>

<style scoped>
.code-input :deep(textarea) {
  font-family: 'Consolas', 'Courier New', monospace;
}
</style>
