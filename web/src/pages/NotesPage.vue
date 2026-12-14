<!-- 这一页显示：笔记列表，每条只有标题、日期和摘要。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchNotes } from '../api'
import { zhDate } from '../format'

const notes = ref([])
const error = ref('')

onMounted(async () => {
  document.title = '笔记 · 秋霁'
  try {
    notes.value = await fetchNotes()
  } catch (err) {
    error.value = err.messageText
  }
})
</script>

<template>
  <div class="page-notes">
    <h1>笔记</h1>
    <p v-if="error" class="missing">{{ error }}</p>
    <router-link
      v-for="note in notes"
      :key="note.id"
      class="note-entry"
      :to="`/articles/${note.id}`"
    >
      <time :datetime="note.publishedOn">{{ zhDate(note.publishedOn) }}</time>
      <strong>{{ note.title }}</strong>
      <span class="summary">{{ note.summary }}</span>
    </router-link>
  </div>
</template>
