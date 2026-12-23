<template>
  <div style="border: 1px solid #dcdfe6; border-radius: 4px; background: #fff">
    <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" mode="default"
             style="border-bottom: 1px solid #dcdfe6" />
    <Editor v-model="valueHtml" :defaultConfig="editorConfig" mode="default"
            style="height: 280px; overflow-y: hidden" @onCreated="handleCreated" />
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { onBeforeUnmount, ref, shallowRef, watch } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const editorRef = shallowRef()
const valueHtml = ref(props.modelValue)
const toolbarConfig = {
  excludeKeys: ['group-video', 'fullScreen']
}
const editorConfig = {
  placeholder: '请输入内容...'
}

watch(() => props.modelValue, v => {
  if (valueHtml.value !== v) {
    valueHtml.value = v
  }
})
watch(valueHtml, v => emit('update:modelValue', v))

function handleCreated(editor) {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
  }
})
</script>
