<template>
  <div class="page-card">
    <el-row :gutter="16">
      <!-- 左侧：题型 -->
      <el-col :span="6">
        <div class="type-panel">
          <div class="type-head">
            <span class="type-title">题型列表</span>
            <el-button size="small" type="primary" @click="openTypeDialog(null)">新增题型</el-button>
          </div>
          <el-select v-model="courseId" placeholder="选择课程" style="width: 100%; margin: 10px 0 4px" @change="onCourseChange">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-menu :default-active="String(activeTypeId)" @select="onTypeSelect" class="type-menu">
            <el-menu-item v-for="t in types" :key="t.id" :index="String(t.id)" class="type-item">
              <span class="type-name">{{ t.name }}</span>
              <el-tag size="small" type="info" class="type-count">{{ t.questionCount }}</el-tag>
              <el-icon class="type-del" title="删除题型" @click.stop="removeType(t)"><Delete /></el-icon>
            </el-menu-item>
          </el-menu>
          <el-empty v-if="courseId && !types.length" description="暂无题型" :image-size="60" />
        </div>
      </el-col>

      <!-- 右侧：题目 -->
      <el-col :span="18">
        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索题干" clearable style="width: 220px" @keyup.enter="load" />
          <el-select v-model="difficulty" placeholder="难度" clearable style="width: 120px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <div style="flex: 1" />
          <el-button type="success" @click="openQuestionDialog(null)">添加题目</el-button>
          <el-button type="warning" plain :disabled="!selection.length" @click="openBatchDialog">批量操作({{ selection.length }})</el-button>
          <el-button type="danger" plain :disabled="!selection.length" @click="batchDelete">批量删除({{ selection.length }})</el-button>
        </div>
        <el-table :data="list" stripe v-loading="loading" @selection-change="s => selection = s">
          <el-table-column type="selection" width="45" />
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column label="题干" min-width="240">
            <template #default="{ row }"><span v-html="stripHtml(row.stem).slice(0, 60)"></span></template>
          </el-table-column>
          <el-table-column prop="typeName" label="题型" width="90" />
          <el-table-column label="难度" width="80">
            <template #default="{ row }">
              <el-tag :type="['', 'success', 'warning', 'danger'][row.difficulty]">{{ diffName(row.difficulty) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openQuestionDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" link @click="del(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination style="margin-top: 16px" background layout="total, prev, pager, next" :total="total"
                       :page-size="10" :current-page="page" @current-change="p => { page = p; load() }" />
      </el-col>
    </el-row>

    <!-- 题型对话框 -->
    <el-dialog v-model="typeDialog" :title="editingType.id ? '编辑题型' : '新增题型'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="题型名称" required><el-input v-model="editingType.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="editingType.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialog = false">取消</el-button>
        <el-button type="primary" @click="saveType">保存</el-button>
      </template>
    </el-dialog>

    <!-- 题目对话框 -->
    <el-dialog v-model="questionDialog" :title="editingQuestion.id ? '编辑题目' : '添加题目'" width="720px" top="5vh">
      <el-form label-width="90px">
        <el-form-item label="所属题型" required>
          <el-select v-model="editingQuestion.typeId" placeholder="选择题型" style="width: 220px">
            <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题干" required>
          <el-input v-model="editingQuestion.stem" type="textarea" :rows="3" />
        </el-form-item>
        <!-- 单选题选项 -->
        <template v-if="typeNameOf(editingQuestion.typeId) === '单选题' || typeNameOf(editingQuestion.typeId) === '选择题'">
          <el-form-item v-for="(opt, i) in optionLetters" :key="i" :label="`选项${opt}`">
            <el-input v-model="editingQuestion.optionTexts[i]" placeholder="选项内容" />
          </el-form-item>
        </template>
        <el-form-item label="答案" required>
          <template v-if="typeNameOf(editingQuestion.typeId) === '判断题'">
            <el-radio-group v-model="editingQuestion.answer">
              <el-radio label="正确">正确</el-radio>
              <el-radio label="错误">错误</el-radio>
            </el-radio-group>
          </template>
          <template v-else-if="typeNameOf(editingQuestion.typeId) === '单选题' || typeNameOf(editingQuestion.typeId) === '选择题'">
            <el-select v-model="editingQuestion.answer" placeholder="正确选项" style="width: 120px">
              <el-option v-for="l in optionLetters" :key="l" :label="l" :value="l" />
            </el-select>
          </template>
          <template v-else>
            <el-input v-model="editingQuestion.answer" type="textarea" :rows="2"
                      :placeholder="typeNameOf(editingQuestion.typeId) === '填空题' ? '多个空用 | 分隔，如：class|interface' : '参考答案'" />
          </template>
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="editingQuestion.analysis" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="难度">
          <el-radio-group v-model="editingQuestion.difficulty">
            <el-radio :label="1">简单</el-radio>
            <el-radio :label="2">中等</el-radio>
            <el-radio :label="3">困难</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="关联知识点">
          <el-select v-model="editingQuestion.kpIds" multiple filterable placeholder="选择知识点(可多选)" style="width: 100%">
            <el-option v-for="kp in points" :key="kp.id" :label="kp.name" :value="kp.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="questionDialog = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion">保存</el-button>
      </template>
    </el-dialog>

    <!-- 批量操作对话框 -->
    <el-dialog v-model="batchDialog" title="题目批量操作" width="480px">
      <el-alert type="info" :closable="false" style="margin-bottom: 12px"
                :title="`已选 ${selection.length} 道题；未选择的属性保持不变`" />
      <el-form label-width="100px">
        <el-form-item label="批量改难度">
          <el-select v-model="batchForm.difficulty" clearable placeholder="不修改" style="width: 220px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="批量改题型">
          <el-select v-model="batchForm.typeId" clearable placeholder="不修改" style="width: 220px">
            <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialog = false">取消</el-button>
        <el-button type="primary" @click="applyBatchUpdate">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()

const courses = ref([])
const types = ref([])
const points = ref([])
const courseId = ref(null)
const activeTypeId = ref(null)
const list = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const keyword = ref('')
const difficulty = ref(null)
const selection = ref([])
const batchDialog = ref(false)
const batchForm = reactive({ difficulty: null, typeId: null })
const typeDialog = ref(false)
const questionDialog = ref(false)
const editingType = reactive({ id: null, name: '', description: '' })
const editingQuestion = reactive({ id: null, typeId: null, stem: '', answer: '', analysis: '', difficulty: 1, kpIds: [], optionTexts: ['', '', '', ''] })
const optionLetters = ['A', 'B', 'C', 'D']

const diffName = d => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '-')

function typeNameOf(typeId) {
  const t = types.value.find(x => x.id === typeId)
  return t ? t.name : ''
}

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

async function loadCourses() {
  const all = await request.get('/course/all')
  // 教师只能管理自己授课的课程
  courses.value = store.role === 'TEACHER'
    ? all.filter(c => c.teacherId === store.user?.id)
    : all
  // 支持从课程详情跳转携带 courseId
  const qc = Number(route.query.courseId)
  if (qc && courses.value.some(c => c.id === qc)) {
    courseId.value = qc
  } else if (!courseId.value && courses.value.length) {
    courseId.value = courses.value[0].id
  }
  await loadTypes()
}

async function loadTypes() {
  if (!courseId.value) return
  types.value = await request.get('/question/type/list', { params: { courseId: courseId.value } })
  points.value = await request.get('/knowledge/point/list', { params: { courseId: courseId.value } })
  if (types.value.length) {
    if (!activeTypeId.value || !types.value.some(t => t.id === activeTypeId.value)) {
      activeTypeId.value = types.value[0].id
    }
  } else {
    activeTypeId.value = null
    list.value = []
    total.value = 0
  }
  if (activeTypeId.value) {
    await load()
  }
}

async function onCourseChange() {
  await loadTypes()
}

function onTypeSelect(index) {
  activeTypeId.value = Number(index)
  page.value = 1
  load()
}

async function load() {
  if (!courseId.value || !activeTypeId.value) return
  loading.value = true
  try {
    const data = await request.get('/question/list', {
      params: { courseId: courseId.value, typeId: activeTypeId.value, keyword: keyword.value, difficulty: difficulty.value, page: page.value, size: 10 }
    })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  keyword.value = ''
  difficulty.value = null
  page.value = 1
  load()
}

function openTypeDialog(t) {
  Object.assign(editingType, t ? { id: t.id, name: t.name, description: t.description } : { id: null, name: '', description: '' })
  typeDialog.value = true
}

async function saveType() {
  if (!editingType.name) {
    ElMessage.warning('请填写题型名称')
    return
  }
  if (!courseId.value) {
    ElMessage.warning('请先选择课程')
    return
  }
  const body = { courseId: courseId.value, name: editingType.name, description: editingType.description }
  if (editingType.id) {
    await request.put(`/question/type/${editingType.id}`, body)
  } else {
    await request.post('/question/type', body)
  }
  ElMessage.success('保存成功')
  typeDialog.value = false
  await loadTypes()
}

async function removeType(t) {
  await ElMessageBox.confirm(`删除题型「${t.name}」？`, '提示', { type: 'warning' })
  await request.delete(`/question/type/${t.id}`)
  await loadTypes()
}

async function openQuestionDialog(q) {
  if (!activeTypeId.value) {
    ElMessage.warning('请先创建题型')
    return
  }
  if (q) {
    const detail = await request.get(`/question/${q.id}`)
    let optionTexts = ['', '', '', '']
    if (detail.options) {
      const opts = JSON.parse(detail.options)
      opts.forEach((o, i) => { optionTexts[i] = o.replace(/^[A-D][.、]\s*/, '') })
    }
    Object.assign(editingQuestion, {
      id: detail.id, typeId: detail.typeId, stem: detail.stem, answer: detail.answer,
      analysis: detail.analysis || '', difficulty: detail.difficulty, kpIds: detail.kpIds || [], optionTexts
    })
  } else {
    Object.assign(editingQuestion, {
      id: null, typeId: activeTypeId.value, stem: '', answer: '', analysis: '',
      difficulty: 1, kpIds: [], optionTexts: ['', '', '', '']
    })
  }
  questionDialog.value = true
}

async function saveQuestion() {
  if (!editingQuestion.stem) {
    ElMessage.warning('请填写题干')
    return
  }
  const typeName = typeNameOf(editingQuestion.typeId)
  let options = null
  if (typeName === '单选题' || typeName === '选择题') {
    options = JSON.stringify(editingQuestion.optionTexts.filter(t => t.trim()).map((t, i) => optionLetters[i] + '. ' + t.trim()))
  }
  const body = {
    courseId: courseId.value,
    typeId: editingQuestion.typeId,
    stem: editingQuestion.stem,
    options,
    answer: editingQuestion.answer,
    analysis: editingQuestion.analysis,
    difficulty: editingQuestion.difficulty,
    kpIds: editingQuestion.kpIds
  }
  if (editingQuestion.id) {
    await request.put(`/question/${editingQuestion.id}`, body)
  } else {
    await request.post('/question', body)
  }
  ElMessage.success('保存成功')
  questionDialog.value = false
  await load()
  await loadTypes()
}

async function del(row) {
  await ElMessageBox.confirm('删除该题目？', '提示', { type: 'warning' })
  await request.delete(`/question/${row.id}`)
  ElMessage.success('删除成功')
  await load()
  await loadTypes()
}

async function batchDelete() {
  await ElMessageBox.confirm(`删除选中的 ${selection.value.length} 道题目？`, '警告', { type: 'warning' })
  await request.post('/question/batchDelete', { ids: selection.value.map(s => s.id) })
  ElMessage.success('删除成功')
  await load()
  await loadTypes()
}

function openBatchDialog() {
  Object.assign(batchForm, { difficulty: null, typeId: null })
  batchDialog.value = true
}

async function applyBatchUpdate() {
  if (batchForm.difficulty == null && batchForm.typeId == null) {
    ElMessage.warning('请选择要批量修改的难度或题型')
    return
  }
  await request.post('/question/batchUpdate', {
    ids: selection.value.map(s => s.id),
    difficulty: batchForm.difficulty,
    typeId: batchForm.typeId
  })
  ElMessage.success('批量修改成功')
  batchDialog.value = false
  await loadTypes()
  selection.value = []
}

onMounted(loadCourses)
</script>

<style scoped>
.type-panel {
  background: #fff;
  border-radius: 8px;
  padding: 14px;
  min-height: 480px;
}
.type-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.type-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.type-menu {
  border-right: none;
}
.type-item {
  display: flex;
  align-items: center;
}
.type-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 6px;
}
.type-count {
  flex-shrink: 0;
  margin-right: 6px;
}
.type-del {
  flex-shrink: 0;
  color: #909399;
}
</style>
