<!-- 这一页显示：关于页的完整介绍。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchAbout } from '../api'

const about = ref(null)
const error = ref('')

onMounted(async () => {
  document.title = '关于 · 秋霁'
  try {
    about.value = await fetchAbout()
  } catch (err) {
    error.value = err.messageText
  }
})
</script>

<template>
  <div class="page-about">
    <h1>关于</h1>
    <p v-if="error" class="missing">{{ error }}</p>
    <p v-else-if="about" class="about-copy">{{ about.intro }}</p>
  </div>
</template>
