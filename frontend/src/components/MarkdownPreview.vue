<template>
  <div class="md-preview" v-html="rendered"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import MarkdownIt from 'markdown-it';

const props = defineProps<{ content: string }>();

const md = new MarkdownIt({ html: false, linkify: true, breaks: true });
const rendered = computed(() => md.render(props.content || ''));
</script>

<style scoped>
.md-preview {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 20px;
  min-height: 320px;
  line-height: 1.8;
}
</style>
