<!-- 这一页显示：两件作品的名字和链接。爱聊官网，日程管理。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchWorks } from '../api'

const works = ref([])
const error = ref('')

onMounted(async () => {
  document.title = '作品 · 秋霁'
  try {
    works.value = await fetchWorks()
  } catch (err) {
    error.value = err.messageText
  }
})
</script>

<template>
  <div class="page-works">
    <h1>作品</h1>
    <p v-if="error" class="missing">{{ error }}</p>
    <a
      v-for="work in works"
      :key="work.id"
      class="work-slab"
      :href="work.url"
      target="_blank"
      rel="noopener noreferrer"
    >
      <strong>{{ work.title }}</strong>
      <span class="summary">{{ work.summary }}</span>
      <span class="url">{{ work.url }}</span>
    </a>
  </div>
</template>
