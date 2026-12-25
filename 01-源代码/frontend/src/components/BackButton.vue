<template>
  <div class="back-bar">
    <el-button link :icon="ArrowLeft" @click="goBack">{{ label }}</el-button>
  </div>
</template>

<script setup>
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  label: { type: String, default: '返回' },
  fallback: { type: String, default: '' }
})
const router = useRouter()

function goBack() {
  if (window.history.state && window.history.state.back) {
    router.back()
  } else if (props.fallback) {
    router.push(props.fallback)
  } else {
    router.back()
  }
}
</script>

<style scoped>
.back-bar {
  margin: 12px 16px 0;
}
</style>
