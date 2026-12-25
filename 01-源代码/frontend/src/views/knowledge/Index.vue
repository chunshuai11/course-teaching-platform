<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="courseId" placeholder="选择课程" style="width: 220px" @change="onCourseChange">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索知识点" clearable style="width: 200px" @keyup.enter="loadPoints" />
      <el-button type="primary" @click="onSearch">搜索</el-button>
    </div>

    <el-tabs v-model="tab">
      <el-tab-pane label="图谱视图" name="graph">
        <div ref="graphRef" style="width: 100%; height: 560px" />
      </el-tab-pane>
      <el-tab-pane label="章节管理" name="chapters">
        <div class="toolbar">
          <el-button v-if="canManage" type="success" @click="openChapter(null)">新增章节</el-button>
        </div>
        <el-table :data="chapters" stripe>
          <el-table-column prop="sortNo" label="序号" width="70" />
          <el-table-column prop="name" label="章节名称" min-width="200" />
          <el-table-column prop="description" label="章节说明" min-width="260" />
          <el-table-column prop="pointCount" label="知识点数" width="100" />
          <el-table-column v-if="canManage" label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="openChapter(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="removeChapter(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="知识点管理" name="points">
        <div class="toolbar">
          <el-button v-if="canManage" type="success" @click="openPoint(null)">新增知识点</el-button>
        </div>
        <el-table :data="points" stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="知识点名称" min-width="180" />
          <el-table-column prop="chapterName" label="所属章节" width="160" />
          <el-table-column prop="description" label="说明" min-width="240" />
          <el-table-column prop="linkCount" label="关联资源" width="90" />
          <el-table-column v-if="canManage" label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="openPoint(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="removePoint(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 章节对话框 -->
    <el-dialog v-model="chapterDialog" :title="chapterForm.id ? '编辑章节' : '新增章节'" width="480px">
      <el-form label-width="90px">
        <el-form-item label="章节名称" required><el-input v-model="chapterForm.name" /></el-form-item>
        <el-form-item label="排序号"><el-input-number v-model="chapterForm.sortNo" :min="0" /></el-form-item>
        <el-form-item label="章节说明"><el-input v-model="chapterForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chapterDialog = false">取消</el-button>
        <el-button type="primary" @click="saveChapter">保存</el-button>
      </template>
    </el-dialog>

    <!-- 知识点对话框 -->
    <el-dialog v-model="pointDialog" :title="pointForm.id ? '编辑知识点' : '新增知识点'" width="480px">
      <el-form label-width="90px">
        <el-form-item label="所属章节">
          <el-select v-model="pointForm.chapterId" placeholder="选择章节" clearable style="width: 100%">
            <el-option v-for="c in chapters" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称" required><el-input v-model="pointForm.name" /></el-form-item>
        <el-form-item label="排序号"><el-input-number v-model="pointForm.sortNo" :min="0" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="pointForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointDialog = false">取消</el-button>
        <el-button type="primary" @click="savePoint">保存</el-button>
      </template>
    </el-dialog>

    <!-- 知识点资源对话框 -->
    <el-dialog v-model="linkDialog" :title="`知识点详情：${linkData.point?.name || ''}`" width="600px">
      <el-alert v-if="linkData.point?.description" type="info" :closable="false" style="margin-bottom: 12px"
                :title="linkData.point.description" />
      <el-tabs>
        <el-tab-pane :label="`相关题目(${linkData.questions?.length || 0})`">
          <el-table :data="linkData.questions || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="题干" min-width="260">
              <template #default="{ row }"><span v-html="stripHtml(row.stem)"></span></template>
            </el-table-column>
            <el-table-column label="难度" width="80">
              <template #default="{ row }">{{ { 1: '简单', 2: '中等', 3: '困难' }[row.difficulty] }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane :label="`相关作业(${linkData.homeworks?.length || 0})`">
          <el-table :data="linkData.homeworks || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="作业标题" min-width="240" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane :label="`相关实验(${linkData.experiments?.length || 0})`">
          <el-table :data="linkData.experiments || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="实验标题" min-width="240" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const courses = ref([])
const courseId = ref(null)
const keyword = ref('')
const tab = ref('graph')
const chapters = ref([])
const points = ref([])
const graphRef = ref(null)
let chart = null
const chapterDialog = ref(false)
const pointDialog = ref(false)
const linkDialog = ref(false)
const linkData = ref({})
const chapterForm = reactive({ id: null, name: '', sortNo: 0, description: '' })
const pointForm = reactive({ id: null, chapterId: null, name: '', sortNo: 0, description: '' })

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

async function loadCourses() {
  courses.value = await request.get('/course/all')
  if (!courseId.value && courses.value.length) {
    courseId.value = courses.value[0].id
    await refresh()
  }
}

async function onCourseChange() {
  await refresh()
}

async function onSearch() {
  tab.value = 'points'
  await loadPoints()
}

async function refresh() {
  await Promise.all([loadChapters(), loadPoints()])
  if (tab.value === 'graph') {
    await nextTick()
    loadGraph()
  }
}

async function loadChapters() {
  if (!courseId.value) return
  chapters.value = await request.get('/knowledge/chapter/list', { params: { courseId: courseId.value } })
}

async function loadPoints() {
  if (!courseId.value) return
  points.value = await request.get('/knowledge/point/list', {
    params: { courseId: courseId.value, keyword: keyword.value || null }
  })
}

async function loadGraph() {
  const data = await request.get('/knowledge/graph', { params: { courseId: courseId.value } })
  if (chart) chart.dispose()
  chart = echarts.init(graphRef.value)
  chart.setOption({
    title: { text: '课程知识图谱', left: 'center' },
    tooltip: {
      formatter: p => p.dataType === 'node'
        ? `${p.name}${p.data.linkCount != null ? '<br/>关联资源：' + p.data.linkCount : ''}`
        : ''
    },
    legend: [{ data: ['章节', '知识点'], left: 'left' }],
    series: [{
      type: 'graph',
      layout: 'force',
      roam: true,
      categories: [{ name: '章节' }, { name: '知识点' }],
      data: data.nodes,
      links: data.links,
      label: { show: true, position: 'right', fontSize: 11 },
      force: { repulsion: 260, edgeLength: [60, 180] },
      lineStyle: { color: 'source', curveness: 0.1 },
      emphasis: { focus: 'adjacency' }
    }]
  })
  chart.off('click')
  chart.on('click', async p => {
    if (p.dataType === 'node' && p.data.pointId) {
      linkData.value = await request.get(`/knowledge/point/${p.data.pointId}/links`)
      linkDialog.value = true
    }
  })
}

function openChapter(row) {
  Object.assign(chapterForm, row ? { id: row.id, name: row.name, sortNo: row.sortNo, description: row.description || '' }
    : { id: null, name: '', sortNo: 0, description: '' })
  chapterDialog.value = true
}

async function saveChapter() {
  if (!chapterForm.name) {
    ElMessage.warning('请填写章节名称')
    return
  }
  const body = { courseId: courseId.value, ...chapterForm }
  if (chapterForm.id) {
    await request.put(`/knowledge/chapter/${chapterForm.id}`, body)
  } else {
    await request.post('/knowledge/chapter', body)
  }
  ElMessage.success('保存成功')
  chapterDialog.value = false
  refresh()
}

async function removeChapter(row) {
  await ElMessageBox.confirm(`删除章节「${row.name}」及其下所有知识点？`, '警告', { type: 'warning' })
  await request.delete(`/knowledge/chapter/${row.id}`)
  ElMessage.success('删除成功')
  refresh()
}

function openPoint(row) {
  Object.assign(pointForm, row ? { id: row.id, chapterId: row.chapterId, name: row.name, sortNo: row.sortNo, description: row.description || '' }
    : { id: null, chapterId: null, name: '', sortNo: 0, description: '' })
  pointDialog.value = true
}

async function savePoint() {
  if (!pointForm.name) {
    ElMessage.warning('请填写知识点名称')
    return
  }
  const body = { courseId: courseId.value, ...pointForm }
  if (pointForm.id) {
    await request.put(`/knowledge/point/${pointForm.id}`, body)
  } else {
    await request.post('/knowledge/point', body)
  }
  ElMessage.success('保存成功')
  pointDialog.value = false
  refresh()
}

async function removePoint(row) {
  await ElMessageBox.confirm(`删除知识点「${row.name}」？`, '提示', { type: 'warning' })
  await request.delete(`/knowledge/point/${row.id}`)
  ElMessage.success('删除成功')
  refresh()
}

onMounted(loadCourses)
</script>
