<template>
  <div class="editor-shell">
    <el-input v-model="model" type="textarea" :rows="14" placeholder="请输入 Markdown 内容" />
    <div class="hint">预览</div>
    <MarkdownPreview :content="model" />
  </div>
</template>

<script setup lang="ts">
import MarkdownPreview from './MarkdownPreview.vue';

const model = defineModel<string>({ default: '' });
</script>

<style scoped>
.editor-shell { display: grid; gap: 14px; }
.hint { font-weight: 700; color: #334155; }
</style>
