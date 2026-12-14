<!-- 这一页显示：生活列表，每条只有标题、日期和摘要。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchLife } from '../api'
import { zhDate } from '../format'

const posts = ref([])
const error = ref('')

onMounted(async () => {
  document.title = '生活 · 秋霁'
  try {
    posts.value = await fetchLife()
  } catch (err) {
    error.value = err.messageText
  }
})
</script>

<template>
  <div class="page-life">
    <h1>生活</h1>
    <p v-if="error" class="missing">{{ error }}</p>
    <router-link
      v-for="post in posts"
      :key="post.id"
      class="life-entry"
      :to="`/articles/${post.id}`"
    >
      <time :datetime="post.publishedOn">{{ zhDate(post.publishedOn) }}</time>
      <span>
        <i class="life-mark"></i>
        <strong>{{ post.title }}</strong>
        <span class="summary">{{ post.summary }}</span>
      </span>
    </router-link>
  </div>
</template>
