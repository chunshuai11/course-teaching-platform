<template>
  <div v-if="data.id">
    <div class="page-card">
      <div class="head">
        <div>
          <h2>{{ data.name }} <el-tag :type="data.status === 'OPEN' ? 'success' : 'info'" style="vertical-align: middle">
            {{ data.status === 'OPEN' ? '开课中' : '已结课' }}</el-tag></h2>
          <p class="sub">课程编号：{{ data.code || '-' }} ｜ 授课教师：{{ data.teacherName || '-' }}</p>
        </div>
        <el-button v-if="canManage" @click="$router.push('/course/edit/' + data.id)">编辑课程</el-button>
      </div>
    </div>

    <el-row :gutter="16" style="margin: 0 16px">
      <el-col :span="16">
        <div class="page-card" style="margin: 0 0 16px 0">
          <h3>课程介绍</h3>
          <div class="rich-html" v-html="data.intro || '暂无介绍'" style="margin-top: 10px" />
        </div>
        <div class="page-card" style="margin: 0 0 16px 0">
          <h3>课程大纲</h3>
          <div class="rich-html" v-html="data.outline || '暂无大纲'" style="margin-top: 10px" />
        </div>
        <div class="page-card" style="margin: 0 0 16px 0">
          <h3>历史作业记录</h3>
          <el-table :data="homeworks" size="small" style="margin-top: 10px" empty-text="暂无作业">
            <el-table-column prop="title" label="作业名称" min-width="180" />
            <el-table-column prop="deadline" label="截止时间" width="160" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="hwStatusType(row.status)">{{ hwStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="isStudent" label="我的成绩" width="90">
              <template #default="{ row }">
                <template v-if="row.mySubmitted">
                  <span v-if="row.myScore != null" style="color: #67c23a; font-weight: 600">{{ row.myScore }}</span>
                  <span v-else style="color: #e6a23c">待批改</span>
                </template>
                <span v-else style="color: #c0c4cc">未提交</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="$router.push('/homework/detail/' + row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="page-card" style="margin: 0">
          <h3>历史考试记录</h3>
          <el-table :data="exams" size="small" style="margin-top: 10px" empty-text="暂无考试">
            <el-table-column prop="title" label="考试名称" min-width="160" />
            <el-table-column prop="startTime" label="开始时间" width="160" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="examStatusType(row.status)">{{ examStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="isStudent" label="我的成绩" width="90">
              <template #default="{ row }">
                <span v-if="row.myRecord && row.myRecord.finalScore != null" style="color: #67c23a; font-weight: 600">{{ row.myRecord.finalScore }}</span>
                <span v-else-if="row.myRecord" style="color: #e6a23c">待批改</span>
                <span v-else style="color: #c0c4cc">未参加</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template #default="{ row }">
                <el-button v-if="canManage" size="small" type="primary" link @click="$router.push('/exam/detail/' + row.id)">管理</el-button>
                <el-button v-else-if="row.myRecord" size="small" type="primary" link
                           @click="$router.push('/exam/result/' + row.myRecord.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="page-card" style="margin: 0 0 16px 0">
          <h3>关联班级</h3>
          <el-table :data="data.classes || []" size="small" style="margin-top: 10px">
            <el-table-column prop="name" label="班级" />
            <el-table-column prop="studentCount" label="人数" width="70" />
          </el-table>
        </div>
        <div class="page-card" style="margin: 0">
          <h3>资源统计</h3>
          <el-descriptions :column="2" style="margin-top: 10px">
            <el-descriptions-item label="章节">{{ data.stats?.chapterCount }}</el-descriptions-item>
            <el-descriptions-item label="知识点">{{ data.stats?.pointCount }}</el-descriptions-item>
            <el-descriptions-item label="题目">{{ data.stats?.questionCount }}</el-descriptions-item>
            <el-descriptions-item label="作业">{{ data.stats?.homeworkCount }}</el-descriptions-item>
            <el-descriptions-item label="考试">{{ data.stats?.examCount }}</el-descriptions-item>
            <el-descriptions-item label="实验">{{ data.stats?.experimentCount }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import request from '../../api/request'
import { useUserStore } from '../../store/user'

const route = useRoute()
const store = useUserStore()
// 课程管理服务教师角色，管理员只读查看
const canManage = computed(() => ['TEACHER'].includes(store.role))
const isStudent = computed(() => store.role === 'STUDENT')
const data = ref({})
const homeworks = ref([])
const exams = ref([])

const hwStatusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已截止' }[s] || s)
const hwStatusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')
const examStatusName = s => ({ NOT_STARTED: '未开始', IN_PROGRESS: '进行中', ENDED: '已结束' }[s] || s)
const examStatusType = s => ({ NOT_STARTED: 'info', IN_PROGRESS: 'success', ENDED: 'warning' }[s] || 'info')

onMounted(async () => {
  const courseId = route.params.id
  const [detail, hw, ex] = await Promise.all([
    request.get(`/course/${courseId}`),
    request.get('/homework/list', { params: { courseId, page: 1, size: 50 } }),
    request.get('/exam/list', { params: { courseId, page: 1, size: 50 } })
  ])
  data.value = detail
  homeworks.value = hw.list
  exams.value = ex.list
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
