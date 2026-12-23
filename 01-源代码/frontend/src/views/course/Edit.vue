<template>
  <div class="page-card" style="max-width: 1000px">
    <h3 style="margin-bottom: 20px">{{ isEdit ? '编辑课程' : '创建课程' }}</h3>
    <el-form :model="form" label-width="100px">
      <el-form-item label="课程名称" required>
        <el-input v-model="form.name" placeholder="请输入课程名称" />
      </el-form-item>
      <el-form-item label="课程编号">
        <el-input v-model="form.code" placeholder="如 CS101" />
      </el-form-item>
      <el-form-item label="授课教师">
        <el-select v-model="form.teacherId" placeholder="选择授课教师" style="width: 300px">
          <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="关联班级">
        <el-select v-model="form.classIds" multiple placeholder="选择班级(可多选)" style="width: 100%">
          <el-option v-for="c in classes" :key="c.id" :label="`${c.grade || ''}${c.name}`" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="课程状态">
        <el-radio-group v-model="form.status">
          <el-radio label="OPEN">开课中</el-radio>
          <el-radio label="CLOSED">已结课</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="课程介绍">
        <RichEditor v-model="form.intro" />
      </el-form-item>
      <el-form-item label="课程大纲">
        <RichEditor v-model="form.outline" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../api/request'
import RichEditor from '../../components/RichEditor.vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const teachers = ref([])
const classes = ref([])
const form = reactive({ name: '', code: '', teacherId: null, classIds: [], status: 'OPEN', intro: '', outline: '' })

onMounted(async () => {
  const [ts, cs] = await Promise.all([request.get('/user/teachers'), request.get('/class/all')])
  teachers.value = ts
  classes.value = cs
  if (isEdit.value) {
    const d = await request.get(`/course/${route.params.id}`)
    Object.assign(form, {
      name: d.name,
      code: d.code,
      teacherId: d.teacherId,
      classIds: (d.classes || []).map(c => c.id),
      status: d.status,
      intro: d.intro,
      outline: d.outline
    })
  }
})

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写课程名称')
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/course/${route.params.id}`, form)
    } else {
      await request.post('/course', form)
    }
    ElMessage.success('保存成功')
    router.push('/course/list')
  } finally {
    saving.value = false
  }
}
</script>
