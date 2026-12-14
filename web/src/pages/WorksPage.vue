<!-- 这一页显示两件并列的作品。每件都是名字、一句话、链接，两件一样大。 -->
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
    <div class="works-lead">
      <h1>作品</h1>
    </div>
    <div class="works-stage">
      <p v-if="error" class="missing">{{ error }}</p>
      <div v-else class="work-grid">
        <a
          v-for="work in works"
          :key="work.id"
          class="work-piece"
          :href="work.url"
          target="_blank"
          rel="noopener noreferrer"
        >
          <strong>{{ work.title }}</strong>
          <span class="summary">{{ work.summary }}</span>
          <span class="url">{{ work.url }}</span>
        </a>
      </div>
    </div>
  </div>
</template>
