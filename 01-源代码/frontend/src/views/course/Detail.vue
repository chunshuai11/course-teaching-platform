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
        <div class="page-card" style="margin: 0">
          <h3>课程大纲</h3>
          <div class="rich-html" v-html="data.outline || '暂无大纲'" style="margin-top: 10px" />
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
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(store.role))
const data = ref({})

onMounted(async () => {
  data.value = await request.get(`/course/${route.params.id}`)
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
