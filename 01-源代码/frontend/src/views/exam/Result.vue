<template>
  <div v-if="data.id">
    <BackButton fallback="/exam/list" />
    <div class="page-card result-head">
      <h2>考试结果：{{ data.examTitle }}</h2>
      <p class="sub">{{ data.studentName }}（{{ data.studentNo }}）｜ 提交时间：{{ data.submitTime }}</p>
      <div style="margin-top: 16px">
        <el-tag v-if="data.finalScore != null" type="success" size="large" style="font-size: 18px; padding: 12px 20px">
          总分：{{ data.finalScore }}
        </el-tag>
        <el-tag v-else type="warning" size="large">客观题 {{ data.objectiveScore }} 分，主观题待批改</el-tag>
      </div>
    </div>

    <div v-for="(q, i) in data.questions" :key="q.questionId" class="page-card">
      <h3>
        {{ i + 1 }}. <span v-html="q.stem"></span>
        <el-tag size="small" style="margin-left: 8px">{{ q.typeName }}</el-tag>
      </h3>
      <div class="answer-rows">
        <div class="row">
          <span class="label">你的答案：</span>
          <span v-if="q.myAnswer == null || q.myAnswer === ''" style="color: #c0c4cc">未作答</span>
          <span v-else :style="q.correct === false ? 'color:#f56c6c' : 'color:#67c23a'">{{ q.myAnswer }}</span>
        </div>
        <div class="row" v-if="q.answer != null">
          <span class="label">参考答案：</span><span>{{ q.answer }}</span>
        </div>
        <div class="row">
          <span class="label">本题得分：</span>
          <el-tag v-if="q.myScore != null" :type="q.correct === false ? 'danger' : 'success'" size="small">{{ q.myScore }}</el-tag>
          <span v-else style="color: #c0c4cc">待批改</span>
          <span style="margin-left: 12px; color: #909399">（满分 {{ q.score }} 分）</span>
        </div>
        <div class="row" v-if="q.analysis">
          <span class="label">题目解析：</span><span>{{ q.analysis }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import request from '../../api/request'
import BackButton from '../../components/BackButton.vue'

const route = useRoute()
const data = ref({})

onMounted(async () => {
  data.value = await request.get(`/exam/record/${route.params.recordId}`)
})
</script>

<style scoped>
.result-head h2 {
  margin-bottom: 6px;
}
.sub {
  color: #909399;
}
.answer-rows {
  margin-top: 10px;
}
.row {
  margin: 6px 0;
  line-height: 1.8;
}
.label {
  color: #909399;
  margin-right: 4px;
}
</style>
