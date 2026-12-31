<template>
  <div class="page-card">
    <div class="toolbar">
      <el-select v-model="courseId" placeholder="选择课程" style="width: 220px" @change="onCourseChange">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="keyword" placeholder="搜索知识点" clearable style="width: 200px" @keyup.enter="onSearch" />
      <el-button type="primary" @click="onSearch">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <el-tabs v-model="tab">
      <el-tab-pane label="图谱视图" name="graph">
        <div class="graph-hint">
          <span><i class="graph-line chapter"></i>章节 — 知识点：归属关系</span>
          <span><i class="graph-line shared"></i>知识点 — 知识点：共同出现在同一题目 / 作业 / 实验</span>
          <span class="graph-tip">拖动或滚轮缩放，点击知识点查看关联内容</span>
        </div>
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
          <span style="color: #909399; font-size: 13px">点击知识点名称可查看其关联的题目/作业/实验</span>
        </div>
        <el-tree :data="treeData" node-key="id" default-expand-all :props="{ label: 'label', children: 'children' }"
                 :filter-node-method="filterNode" ref="treeRef" :expand-on-click-node="false" class="kp-tree">
          <template #default="{ data }">
            <div class="tree-node">
              <span class="tree-label" :class="{ 'kp-name': data.point }" @click="onNodeClick(data)">
                {{ data.label }}
              </span>
              <span v-if="data.point" class="tree-actions">
                <el-tag size="small" type="info" class="kp-count">{{ data.point.linkCount }}项关联</el-tag>
                <template v-if="canManage">
                  <el-button size="small" type="primary" link @click.stop="openPoint(data.point)">编辑</el-button>
                  <el-button size="small" type="danger" link @click.stop="removePoint(data.point)">删除</el-button>
                </template>
              </span>
              <span v-else class="tree-actions">
                <el-button v-if="canManage" size="small" type="success" link @click.stop="openPointUnder(data.chapter)">+ 知识点</el-button>
              </span>
            </div>
          </template>
        </el-tree>
        <el-empty v-if="!treeData.length" description="暂无知识点" />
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

    <!-- 知识点共现详情对话框 -->
    <el-dialog v-model="relationDialog" :title="relationTitle" width="680px">
      <div class="relation-intro">
        <div class="relation-pair">
          <span>{{ relationData.left?.name }}</span>
          <i>↔</i>
          <span>{{ relationData.right?.name }}</span>
        </div>
        <p>这两个知识点共同出现在以下题目 / 作业 / 实验中</p>
      </div>
      <el-tabs v-model="relationTab">
        <el-tab-pane name="questions" :label="`共同题目(${relationData.questions?.length || 0})`">
          <el-table :data="relationData.questions || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="题干" min-width="300">
              <template #default="{ row }"><span v-html="stripHtml(row.stem)"></span></template>
            </el-table-column>
            <el-table-column label="难度" width="80">
              <template #default="{ row }">{{ { 1: '简单', 2: '中等', 3: '困难' }[row.difficulty] }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane name="homeworks" :label="`共同作业(${relationData.homeworks?.length || 0})`">
          <el-table :data="relationData.homeworks || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="作业标题" min-width="280" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane name="experiments" :label="`共同实验(${relationData.experiments?.length || 0})`">
          <el-table :data="relationData.experiments || []" size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="title" label="实验标题" min-width="280" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const courses = ref([])
const courseId = ref(null)
const keyword = ref('')
const tab = ref('graph')
const chapters = ref([])
const points = ref([])
const graphRef = ref(null)
const treeRef = ref(null)
let chart = null
const chapterDialog = ref(false)
const pointDialog = ref(false)
const linkDialog = ref(false)
const linkData = ref({})
const relationDialog = ref(false)
const relationTab = ref('questions')
const relationData = ref({ left: null, right: null, questions: [], homeworks: [], experiments: [] })
const relationTitle = computed(() => relationData.value.left && relationData.value.right
  ? `知识点共现：${relationData.value.left.name} ↔ ${relationData.value.right.name}`
  : '知识点共现详情')
const chapterForm = reactive({ id: null, name: '', sortNo: 0, description: '' })
const pointForm = reactive({ id: null, chapterId: null, name: '', sortNo: 0, description: '' })

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

async function loadCourses() {
  courses.value = await request.get('/course/all')
  // 支持从课程详情跳转携带 courseId
  const qc = Number(route.query.courseId)
  if (qc && courses.value.some(c => c.id === qc)) {
    courseId.value = qc
  } else if (!courseId.value && courses.value.length) {
    courseId.value = courses.value[0].id
  }
  await refresh()
}

async function onCourseChange() {
  await refresh()
}

async function onSearch() {
  tab.value = 'points'
  await loadPoints()
}

function resetSearch() {
  keyword.value = ''
  loadPoints()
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
  applyTreeFilter()
}

/** 树形数据：章节 → 知识点 */
const treeData = computed(() => {
  const chapterNodes = chapters.value.map(c => ({
    id: 'c' + c.id,
    label: `${c.name}（${points.value.filter(p => p.chapterId === c.id).length}个知识点）`,
    chapter: c,
    children: points.value.filter(p => p.chapterId === c.id).map(p => ({
      id: 'p' + p.id,
      label: p.name,
      point: p,
      children: []
    }))
  }))
  const orphans = points.value.filter(p => !p.chapterId)
  if (orphans.length) {
    chapterNodes.push({
      id: 'c0',
      label: `未分章节（${orphans.length}个知识点）`,
      chapter: null,
      children: orphans.map(p => ({ id: 'p' + p.id, label: p.name, point: p, children: [] }))
    })
  }
  return chapterNodes
})

function filterNode(value, data) {
  if (!value) return true
  return (data.label || '').includes(value)
}

function applyTreeFilter() {
  if (treeRef.value) {
    treeRef.value.filter(keyword.value || '')
  }
}

function onNodeClick(data) {
  if (data.point) {
    request.get(`/knowledge/point/${data.point.id}/links`).then(res => {
      linkData.value = res
      linkDialog.value = true
    })
  }
}

function openPointUnder(chapter) {
  Object.assign(pointForm, { id: null, chapterId: chapter ? chapter.id : null, name: '', sortNo: 0, description: '' })
  pointDialog.value = true
}

function commonById(a, b) {
  const ids = new Set((b || []).map(item => item.id))
  return (a || []).filter(item => ids.has(item.id))
}

async function openRelationDialog(link) {
  const leftId = link?.sourcePointId
  const rightId = link?.targetPointId
  if (!leftId || !rightId) return
  const [left, right] = await Promise.all([
    request.get(`/knowledge/point/${leftId}/links`),
    request.get(`/knowledge/point/${rightId}/links`)
  ])
  const data = {
    left: left.point || { id: leftId, name: link.sourceName || '' },
    right: right.point || { id: rightId, name: link.targetName || '' },
    questions: commonById(left.questions, right.questions),
    homeworks: commonById(left.homeworks, right.homeworks),
    experiments: commonById(left.experiments, right.experiments)
  }
  relationData.value = data
  if (!data.questions.length && !data.homeworks.length && !data.experiments.length) {
    ElMessage.info('这两个知识点当前没有共同资源')
    return
  }
  relationTab.value = data.questions.length ? 'questions' : (data.homeworks.length ? 'homeworks' : 'experiments')
  relationDialog.value = true
}

async function loadGraph() {
  const data = await request.get('/knowledge/graph', { params: { courseId: courseId.value } })
  if (chart) chart.dispose()
  chart = echarts.init(graphRef.value)
  const nodeById = new Map((data.nodes || []).map(node => [node.id, node]))
  chart.setOption({
    title: { text: '课程知识图谱', left: 'center' },
    tooltip: {
      formatter: p => {
        if (p.dataType === 'node') {
          return `${p.name}${p.data.linkCount != null ? '<br/>关联资源：' + p.data.linkCount + ' 项' : ''}`
        }
        if (p.dataType === 'edge') {
          if (p.data && p.data.relation === 'shared') {
            return '知识点之间有关联<br/>共同出现在同一题目 / 作业 / 实验：' + (p.data.weight || 1) + ' 项'
          }
          return '章节归属关系'
        }
        return ''
      }
    },
    legend: [{ data: ['章节', '知识点'], left: 'left' }],
    series: [{
      type: 'graph',
      layout: 'force',
      roam: true,
      categories: [{ name: '章节' }, { name: '知识点' }],
      data: data.nodes,
      links: (data.links || []).map(l => {
        const source = nodeById.get(l.source)
        const target = nodeById.get(l.target)
        return {
          ...l,
          sourcePointId: source?.pointId || null,
          targetPointId: target?.pointId || null,
          sourceName: source?.name || '',
          targetName: target?.name || '',
          lineStyle: l.relation === 'shared'
            ? { color: '#e6a23c', type: 'dashed', width: 1.4, opacity: 0.8 }
            : { color: '#c5cfdb', width: 1, opacity: 0.9 }
        }
      }),
      label: { show: true, position: 'right', fontSize: 11 },
      force: { repulsion: 260, edgeLength: [60, 180] },
      lineStyle: { color: 'source', curveness: 0.1 },
      emphasis: { focus: 'adjacency', lineStyle: { width: 2.5, opacity: 1 } }
    }]
  })
  chart.off('click')
  chart.on('click', async p => {
    if (p.dataType === 'node' && p.data.pointId) {
      linkData.value = await request.get(`/knowledge/point/${p.data.pointId}/links`)
      linkDialog.value = true
    } else if (p.dataType === 'edge' && p.data.relation === 'shared') {
      await openRelationDialog(p.data)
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

<style scoped>
.kp-tree {
  margin-top: 6px;
  background: transparent;
}
.kp-tree :deep(.el-tree-node__content) {
  height: 34px;
  border-radius: 6px;
}
.kp-tree :deep(.el-tree-node__content:hover) {
  background: #f0f5ff;
}
.tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-width: 0;
}
.tree-label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
}
.kp-name {
  cursor: pointer;
  color: #409EFF;
}
.kp-name:hover {
  text-decoration: underline;
}
.tree-actions {
  flex-shrink: 0;
  margin-left: 10px;
  display: inline-flex;
  align-items: center;
}
.kp-count {
  margin-right: 4px;
}
.graph-hint {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 22px;
  margin: 4px 0 8px;
  color: #606266;
  font-size: 12px;
}
.graph-hint span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.graph-line {
  display: inline-block;
  width: 24px;
  height: 0;
}
.graph-line.chapter {
  border-top: 1px solid #c5cfdb;
}
.graph-line.shared {
  border-top: 1.5px dashed #e6a23c;
}
.graph-tip {
  margin-left: auto;
  color: #909399;
}
.relation-intro {
  margin-bottom: 8px;
  padding: 14px 16px;
  border: 1px solid #e4edf5;
  border-radius: 8px;
  background: #f6f9fc;
}
.relation-pair {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  color: #30506a;
  font-size: 14px;
  font-weight: 600;
}
.relation-pair i {
  color: #e6a23c;
  font-style: normal;
  font-weight: 700;
}
.relation-intro p {
  margin: 7px 0 0;
  color: #909399;
  font-size: 12px;
}
</style>
