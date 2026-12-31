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

    <el-tabs v-model="tab" @tab-change="onTabChange">
      <el-tab-pane label="图谱视图" name="graph">
        <div class="kg-head">
          <div>
            <span class="kg-eyebrow">KNOWLEDGE MAP</span>
            <h3 class="kg-title">课程知识图谱</h3>
          </div>
          <div class="kg-summary">
            <div class="kg-stat"><b>{{ graphChapterCount }}</b><span>章节</span></div>
            <div class="kg-stat"><b>{{ graphPointCount }}</b><span>知识点</span></div>
            <div class="kg-stat"><b>{{ graphSharedCount }}</b><span>共现关系</span></div>
          </div>
        </div>

        <div class="kg-board">
          <div class="kg-stage">
            <div class="kg-stage-head">
              <div class="kg-legend">
                <span><i class="graph-line chapter"></i>章节归属</span>
                <span><i class="graph-line shared"></i>共同资源</span>
                <span><i class="kg-node-dot"></i>节点越大，关联资源越多</span>
              </div>
              <button
                v-if="graphData.nodes.length"
                type="button"
                class="kg-reset"
                title="重置图谱视图"
                @click="resetGraphView"
              >
                <el-icon><RefreshRight /></el-icon>
                重置视图
              </button>
            </div>
            <div v-if="graphData.nodes.length" ref="graphRef" class="kg-canvas"></div>
            <el-empty v-else description="暂无知识点，添加章节和知识点后即可生成图谱" :image-size="96" />
          </div>

          <aside class="kg-detail">
            <div class="kg-detail-head">
              <span>节点详情</span>
              <small>DETAIL</small>
            </div>

            <template v-if="selectedNode">
              <div class="kg-detail-type" :class="selectedNode.category === 0 ? 'chapter' : 'point'">
                {{ selectedNode.category === 0 ? '章节' : '知识点' }}
              </div>
              <h4>{{ selectedNode.name }}</h4>
              <p v-if="selectedDescription" class="kg-detail-desc">{{ selectedDescription }}</p>

              <template v-if="selectedNode.category === 1">
                <div class="kg-detail-stats">
                  <div><b>{{ selectedLinkCounts.questions }}</b><span>题目</span></div>
                  <div><b>{{ selectedLinkCounts.homeworks }}</b><span>作业</span></div>
                  <div><b>{{ selectedLinkCounts.experiments }}</b><span>实验</span></div>
                </div>
                <div v-if="selectedNeighbors.length" class="kg-related">
                  <div class="kg-related-title">共现知识点</div>
                  <div v-for="item in selectedNeighbors" :key="item.id" class="kg-related-item">
                    <span class="kg-related-dot"></span>
                    <span class="kg-related-name">{{ item.name }}</span>
                    <small>{{ item.weight }} 项共同资源</small>
                  </div>
                </div>
                <button type="button" class="kg-link-btn" @click="linkDialog = true">
                  查看关联内容
                  <el-icon><ArrowRight /></el-icon>
                </button>
              </template>

              <template v-else>
                <p class="kg-chapter-meta">本章节包含 {{ chapterPoints.length }} 个知识点</p>
                <ul class="kg-chapter-points">
                  <li v-for="node in chapterPoints" :key="node.id">
                    <button type="button" @click="selectGraphNode(node)">{{ node.name }}</button>
                    <small>{{ node.linkCount }} 项关联</small>
                  </li>
                </ul>
              </template>
            </template>

            <div v-else class="kg-detail-empty">
              <div class="kg-empty-art">···</div>
              <p>点击图中的知识点，查看它的资源与共现关系</p>
            </div>
          </aside>
        </div>

        <p class="kg-foot-tip">拖动空白处平移 · 滚轮缩放 · 点击节点查看详情</p>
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
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowRight, RefreshRight } from '@element-plus/icons-vue'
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
const graphData = ref({ nodes: [], links: [] })
const selectedNode = ref(null)
const treeRef = ref(null)
let chart = null
let resizeTimer = null
const chapterDialog = ref(false)
const pointDialog = ref(false)
const linkDialog = ref(false)
const linkData = ref({})
const chapterForm = reactive({ id: null, name: '', sortNo: 0, description: '' })
const pointForm = reactive({ id: null, chapterId: null, name: '', sortNo: 0, description: '' })

function stripHtml(s) {
  return (s || '').replace(/<[^>]+>/g, '')
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[ch]))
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
    await loadGraph()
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

const graphChapterCount = computed(() => graphData.value.nodes.filter(n => n.category === 0).length)
const graphPointCount = computed(() => graphData.value.nodes.filter(n => n.category === 1).length)
const graphSharedCount = computed(() => graphData.value.links.filter(l => l.relation === 'shared').length)

const selectedDescription = computed(() => {
  const node = selectedNode.value
  if (!node) return ''
  if (node.category === 1) return node.description || ''
  return chapters.value.find(c => 'c' + c.id === node.id)?.description || ''
})

const chapterPoints = computed(() => {
  const node = selectedNode.value
  if (!node || node.category !== 0) return []
  const cid = Number(String(node.id).slice(1))
  return graphData.value.nodes.filter(n => n.category === 1 && n.chapterId === cid)
})

const selectedNeighbors = computed(() => {
  const node = selectedNode.value
  if (!node || node.category !== 1) return []
  const byId = new Map(graphData.value.nodes.map(n => [n.id, n]))
  return graphData.value.links
    .filter(l => l.relation === 'shared' && (l.source === node.id || l.target === node.id))
    .map(l => {
      const other = byId.get(l.source === node.id ? l.target : l.source)
      return other ? { ...other, weight: l.weight || 1 } : null
    })
    .filter(Boolean)
    .sort((a, b) => b.weight - a.weight)
})

const selectedLinkCounts = computed(() => ({
  questions: linkData.value.questions?.length || 0,
  homeworks: linkData.value.homeworks?.length || 0,
  experiments: linkData.value.experiments?.length || 0
}))

let selectionSeq = 0
let selectedGraphIndex = -1

function syncGraphSelection(node) {
  if (!chart || !node) return
  if (selectedGraphIndex >= 0) {
    chart.dispatchAction({ type: 'unselect', seriesIndex: 0, dataIndex: selectedGraphIndex })
  }
  const index = graphData.value.nodes.findIndex(n => n.id === node.id)
  if (index >= 0) {
    selectedGraphIndex = index
    chart.dispatchAction({ type: 'select', seriesIndex: 0, dataIndex: index })
  }
}

async function selectGraphNode(node) {
  if (!node) return
  const seq = ++selectionSeq
  selectedNode.value = node
  linkData.value = {}
  syncGraphSelection(node)
  if (node.category === 1) {
    try {
      const data = await request.get(`/knowledge/point/${node.pointId}/links`)
      if (seq === selectionSeq) linkData.value = data
    } catch {
      if (seq === selectionSeq) linkData.value = {}
    }
  }
}

function graphNodeWidth(name) {
  return Math.min(178, Math.max(138, [...String(name || '')].length * 12.5 + 36))
}

function decorateGraphNode(node) {
  if (node.category === 0) {
    return {
      ...node,
      symbol: 'roundRect',
      symbolSize: [graphNodeWidth(node.name), 40],
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 1, [
          { offset: 0, color: '#193f61' },
          { offset: 1, color: '#2c638d' }
        ]),
        borderColor: '#d3b678',
        borderWidth: 1,
        shadowBlur: 14,
        shadowColor: 'rgba(35, 74, 104, 0.2)',
        shadowOffsetY: 5
      },
      label: {
        position: 'inside',
        color: '#fcf7ec',
        fontSize: 12.5,
        fontWeight: 600,
        formatter: node.name
      }
    }
  }
  const count = node.linkCount || 0
  return {
    ...node,
    symbol: 'circle',
    symbolSize: Math.max(30, Math.min(46, 24 + Math.sqrt(count) * 6)),
    itemStyle: count ? {
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: '#78bfa0' },
        { offset: 1, color: '#3f816d' }
      ]),
      borderColor: '#2f6a57',
      borderWidth: 2,
      shadowBlur: 12,
      shadowColor: 'rgba(54, 112, 93, 0.23)',
      shadowOffsetY: 3
    } : {
      color: '#e3eee8',
      borderColor: '#b3c9bd',
      borderWidth: 2,
      shadowBlur: 4,
      shadowColor: 'rgba(80, 110, 95, 0.12)'
    },
    label: {
      position: 'bottom',
      distance: 9,
      color: count ? '#26483e' : '#6c857a',
      formatter: `${node.name}\n{meta|${count} 项关联}`
    }
  }
}

function graphTooltip(p) {
  const nodeById = new Map(graphData.value.nodes.map(n => [n.id, n]))
  if (p.dataType === 'node') {
    if (p.data.category === 0) {
      const count = graphData.value.nodes.filter(n => n.category === 1 && n.chapterId === Number(String(p.data.id).slice(1))).length
      return `<div style="font-weight:600;margin-bottom:3px">${escapeHtml(p.name)}</div><div style="color:#b9d0c5">章节 · ${count} 个知识点</div>`
    }
    const description = escapeHtml(stripHtml(p.data.description || ''))
    return `<div style="min-width:170px;max-width:260px;white-space:normal"><div style="font-weight:600;margin-bottom:4px">${escapeHtml(p.name)}</div>${description ? `<div style="color:#c8d8d0;font-size:11.5px;line-height:1.55;margin-bottom:5px">${description}</div>` : ''}<div style="color:#e4bb79">关联资源 ${p.data.linkCount || 0} 项</div></div>`
  }
  if (p.dataType === 'edge' && p.data) {
    if (p.data.relation === 'shared') {
      const source = escapeHtml(nodeById.get(p.data.source)?.name || '')
      const target = escapeHtml(nodeById.get(p.data.target)?.name || '')
      return `<div style="max-width:260px;white-space:normal;line-height:1.6">${source} <span style="color:#e4bb79">↔</span> ${target}<div style="color:#c8d8d0;margin-top:4px">共同出现在同一题目 / 作业 / 实验：${p.data.weight || 1} 项</div></div>`
    }
    return '<div style="color:#c8d8d0">章节归属关系</div>'
  }
  return ''
}

function buildGraphOption(data, width, height) {
  const allNodes = data.nodes.map(decorateGraphNode)
  const chapterNodes = allNodes.filter(n => n.category === 0)
  const pointNodes = allNodes.filter(n => n.category === 1)
  const chapterIds = new Set(chapterNodes.map(n => Number(String(n.id).slice(1))))
  const childrenByChapter = new Map(chapterNodes.map(n => [n.id, pointNodes.filter(p => p.chapterId === Number(String(n.id).slice(1)))]))
  const canColumnLayout = chapterNodes.length > 0
    && pointNodes.length > 0
    && chapterNodes.length <= 4
    && pointNodes.length <= 16
    && pointNodes.every(n => chapterIds.has(n.chapterId))
    && [...childrenByChapter.values()].every(list => list.length <= 3)
    && width >= 760
  const layout = canColumnLayout ? 'none' : 'force'

  if (canColumnLayout) {
    const marginX = Math.min(152, Math.max(124, width * 0.14))
    const usable = Math.max(0, width - marginX * 2)
    const chapterY = 58
    const startY = Math.max(166, height * 0.35)
    const endY = height - 84
    chapterNodes.forEach((chapter, i) => {
      chapter.x = chapterNodes.length === 1 ? width / 2 : marginX + usable * i / (chapterNodes.length - 1)
      chapter.y = chapterY
      const children = childrenByChapter.get(chapter.id)
      const offsets = children.length === 1 ? [0] : children.length === 2 ? [-50, 50] : [-52, 52, -52]
      children.forEach((point, j) => {
        point.x = chapter.x + offsets[j]
        point.y = children.length === 1 ? (startY + endY) / 2 : startY + (endY - startY) * j / (children.length - 1)
      })
    })
  }

  const nodeById = new Map(allNodes.map(n => [n.id, n]))
  const links = (data.links || []).map(l => {
    const source = nodeById.get(l.source)
    const target = nodeById.get(l.target)
    const sameChapter = source && target && source.category === 1 && target.category === 1
      && source.chapterId === target.chapterId
    if (l.relation === 'shared') {
      return {
        ...l,
        lineStyle: {
          color: '#cf9241',
          width: l.weight >= 2 ? 2.4 : 1.9,
          type: 'dashed',
          opacity: 0.9,
          curveness: sameChapter ? 0.2 : 0.14
        }
      }
    }
    return {
      ...l,
      lineStyle: { color: '#b9ccd9', width: 1.15, opacity: 0.9, curveness: 0.05 }
    }
  })

  return {
    animationDuration: 500,
    animationDurationUpdate: 300,
    animationEasingUpdate: 'cubicOut',
    tooltip: {
      trigger: 'item',
      confine: true,
      backgroundColor: 'rgba(17, 39, 39, 0.94)',
      borderWidth: 0,
      padding: [10, 13],
      textStyle: { color: '#f7f3e9', fontSize: 12 },
      extraCssText: 'border-radius:10px;box-shadow:0 12px 28px rgba(12,34,34,.22);line-height:1.6;',
      formatter: graphTooltip
    },
    series: [{
      type: 'graph',
      layout,
      roam: true,
      draggable: true,
      scaleLimit: { min: 0.65, max: 2.2 },
      categories: [{ name: '章节' }, { name: '知识点' }],
      data: allNodes,
      links,
      label: {
        show: true,
        position: 'bottom',
        distance: 9,
        color: '#28483e',
        fontSize: 12,
        fontWeight: 600,
        lineHeight: 16,
        rich: {
          meta: { color: '#8ca397', fontSize: 10.5, lineHeight: 16, fontWeight: 400 }
        }
      },
      force: { repulsion: 420, edgeLength: [100, 190], gravity: 0.06 },
      lineStyle: { color: '#b9ccd9', width: 1.15, opacity: 0.9, curveness: 0.08 },
      emphasis: {
        focus: 'adjacency',
        itemStyle: { borderColor: '#d29a49', borderWidth: 2.4, shadowBlur: 18, shadowColor: 'rgba(210,154,73,.3)' },
        lineStyle: { opacity: 1, width: 2.4 },
        label: { fontWeight: 700 }
      },
      blur: {
        itemStyle: { opacity: 0.22 },
        lineStyle: { opacity: 0.12 },
        label: { opacity: 0.3 }
      },
      selectedMode: 'single',
      select: { itemStyle: { borderColor: '#d29a49', borderWidth: 2.4 } }
    }]
  }
}

async function loadGraph() {
  const data = await request.get('/knowledge/graph', { params: { courseId: courseId.value } })
  if (chart) {
    chart.dispose()
    chart = null
  }
  selectionSeq += 1
  selectedGraphIndex = -1
  graphData.value = { nodes: data.nodes || [], links: data.links || [] }
  await nextTick()
  if (!graphData.value.nodes.length) {
    selectedNode.value = null
    linkData.value = {}
    return
  }
  chart = echarts.init(graphRef.value)
  chart.setOption(buildGraphOption(graphData.value, chart.getWidth(), chart.getHeight()))
  chart.on('click', async p => {
    if (p.dataType === 'node') await selectGraphNode(p.data)
  })
  const defaultNode = [...graphData.value.nodes]
    .filter(n => n.category === 1)
    .sort((a, b) => (b.linkCount || 0) - (a.linkCount || 0))[0] || graphData.value.nodes[0]
  await selectGraphNode(defaultNode)
}

async function onTabChange(name) {
  if (name === 'graph') {
    await nextTick()
    await loadGraph()
  }
}

function resetGraphView() {
  loadGraph()
}

function onWindowResize() {
  if (tab.value !== 'graph') return
  clearTimeout(resizeTimer)
  resizeTimer = setTimeout(() => {
    if (tab.value === 'graph') loadGraph()
  }, 180)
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

onMounted(() => {
  loadCourses()
  window.addEventListener('resize', onWindowResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onWindowResize)
  clearTimeout(resizeTimer)
  if (chart) {
    chart.dispose()
    chart = null
  }
})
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
.kg-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  padding: 4px 2px 15px;
  border-bottom: 1px solid #e5edf3;
}

.kg-eyebrow {
  color: #819aaf;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 2.4px;
}

.kg-title {
  margin: 5px 0 0;
  color: #173b58;
  font-family: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;
  font-size: 25px;
  font-weight: 700;
  letter-spacing: 1px;
  line-height: 1.3;
}

.kg-summary {
  display: flex;
  align-items: stretch;
  padding: 8px 4px;
  border: 1px solid #dde9f1;
  border-radius: 12px;
  background: #f5f9fc;
}

.kg-stat {
  min-width: 72px;
  padding: 0 14px;
  border-left: 1px solid #d9e6ef;
  text-align: center;
}

.kg-stat:first-child {
  border-left: 0;
}

.kg-stat b {
  display: block;
  color: #193e5b;
  font-size: 19px;
  line-height: 1.25;
  font-variant-numeric: tabular-nums;
}

.kg-stat span {
  display: block;
  margin-top: 1px;
  color: #7e95a8;
  font-size: 11px;
}

.kg-board {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 16px;
  margin-top: 16px;
}

.kg-stage {
  position: relative;
  min-width: 0;
  overflow: hidden;
  border: 1px solid #dfeaf2;
  border-radius: 16px;
  background-color: #f8fbfd;
  background-image: radial-gradient(#dce7ef 0.75px, transparent 0.75px);
  background-size: 21px 21px;
  box-shadow: inset 0 1px 0 #ffffff;
}

.kg-stage-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px 0;
}

.kg-legend {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 16px;
  color: #5f788c;
  font-size: 11px;
}

.kg-legend span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.graph-line {
  display: inline-block;
  width: 22px;
  height: 0;
}

.graph-line.chapter {
  border-top: 1.5px solid #aec4d4;
}

.graph-line.shared {
  border-top: 1.8px dashed #cf9241;
}

.kg-node-dot {
  display: inline-block;
  width: 9px;
  height: 9px;
  border: 1px solid #3f7f6b;
  border-radius: 50%;
  background: #6caf93;
}

.kg-reset {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  flex: none;
  padding: 4px 8px;
  border: 1px solid #d9e5ee;
  border-radius: 7px;
  color: #56758d;
  background: rgba(255, 255, 255, 0.8);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
  transition: border-color 0.2s ease, color 0.2s ease, background 0.2s ease;
}

.kg-reset:hover {
  border-color: #aac4d8;
  color: #245372;
  background: #ffffff;
}

.kg-canvas {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 520px;
}

.kg-stage :deep(.el-empty) {
  padding: 112px 0 130px;
}

.kg-detail {
  min-width: 0;
  min-height: 557px;
  display: flex;
  flex-direction: column;
  padding: 19px 19px 17px;
  border: 1px solid #e1eaf1;
  border-radius: 16px;
  background: linear-gradient(180deg, #f8fbfd 0%, #f2f8fb 100%);
}

.kg-detail-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;
  color: #607c93;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.kg-detail-head small {
  color: #a1b4c4;
  font-size: 9px;
  font-weight: 400;
  letter-spacing: 1.6px;
}

.kg-detail-type {
  display: inline-flex;
  align-items: center;
  width: max-content;
  padding: 3px 8px;
  border: 1px solid transparent;
  border-radius: 999px;
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.4px;
}

.kg-detail-type.point {
  border-color: #c7e2d4;
  color: #2e6a57;
  background: #e7f3ec;
}

.kg-detail-type.chapter {
  border-color: #cfe0ed;
  color: #2a587b;
  background: #e6f0f8;
}

.kg-detail h4 {
  margin: 10px 0 8px;
  color: #173a49;
  font-size: 20px;
  font-weight: 700;
  line-height: 1.4;
}

.kg-detail-desc {
  margin: 0 0 17px;
  color: #647b8e;
  font-size: 12.5px;
  line-height: 1.65;
}

.kg-detail-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin: 2px 0 18px;
}

.kg-detail-stats > div {
  padding: 9px 4px 8px;
  border: 1px solid #dfe9f0;
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.72);
  text-align: center;
}

.kg-detail-stats b {
  display: block;
  color: #1f4e56;
  font-size: 18px;
  line-height: 1.2;
  font-variant-numeric: tabular-nums;
}

.kg-detail-stats span {
  display: block;
  margin-top: 2px;
  color: #7d94a5;
  font-size: 10.5px;
}

.kg-related-title {
  margin-bottom: 2px;
  color: #8198a9;
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.8px;
}

.kg-related-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 0;
  border-bottom: 1px dashed #d7e4ec;
  color: #355466;
  font-size: 12px;
}

.kg-related-dot {
  flex: none;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #d59a45;
}

.kg-related-name {
  flex: 1;
  min-width: 0;
}

.kg-related-item small {
  flex: none;
  color: #93a6b5;
  font-size: 10px;
  white-space: nowrap;
}

.kg-link-btn {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  width: 100%;
  margin-top: auto;
  padding: 10px 13px;
  border: 0;
  border-radius: 9px;
  color: #fff9ef;
  background: #1e4760;
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s ease, box-shadow 0.2s ease;
}

.kg-link-btn:hover {
  background: #173c53;
  box-shadow: 0 7px 16px rgba(25, 63, 87, 0.2);
}

.kg-link-btn .el-icon {
  font-size: 13px;
}

.kg-chapter-meta {
  margin: 0 0 10px;
  color: #70899b;
  font-size: 12px;
}

.kg-chapter-points {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.kg-chapter-points li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px dashed #d7e4ec;
}

.kg-chapter-points button {
  padding: 0;
  border: 0;
  color: #2d5a72;
  background: transparent;
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 600;
  text-align: left;
  cursor: pointer;
}

.kg-chapter-points button:hover {
  color: #1a4159;
  text-decoration: underline;
}

.kg-chapter-points small {
  flex: none;
  color: #92a6b6;
  font-size: 10.5px;
  white-space: nowrap;
}

.kg-detail-empty {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #8ba1b2;
  font-size: 12.5px;
  line-height: 1.75;
  text-align: center;
}

.kg-empty-art {
  margin-bottom: 9px;
  color: #afc3d1;
  font-size: 27px;
  letter-spacing: 4px;
}

.kg-foot-tip {
  margin: 11px 2px 0;
  color: #91a6b6;
  font-size: 11px;
  letter-spacing: 0.4px;
  text-align: right;
}

@media (max-width: 1120px) {
  .kg-board {
    grid-template-columns: 1fr;
  }

  .kg-detail {
    min-height: auto;
  }

  .kg-related {
    margin-bottom: 14px;
  }
}

@media (max-width: 760px) {
  .kg-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .kg-summary {
    align-self: stretch;
    justify-content: space-around;
  }

  .kg-title {
    font-size: 22px;
  }

  .kg-canvas {
    height: 430px;
  }

  .kg-foot-tip {
    text-align: left;
  }
}
</style>
