<!-- 这一页显示：昵称秋霁、一句短介绍、薄荷雾的正面、两件并列的作品、最近的笔记。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchHome, fetchNotes, fetchSkin, fetchWorks } from '../api'
import { zhDate } from '../format'

const home = ref(null)
const homeError = ref('')
const skin = ref(null)
const skinError = ref('')
const works = ref([])
const worksError = ref('')
const notes = ref([])
const notesError = ref('')

onMounted(async () => {
  document.title = '秋霁'
  try {
    home.value = await fetchHome()
  } catch (error) {
    homeError.value = error.messageText
  }
  try {
    skin.value = await fetchSkin()
  } catch (error) {
    skinError.value = error.messageText
  }
  try {
    works.value = await fetchWorks()
  } catch (error) {
    worksError.value = error.messageText
  }
  try {
    notes.value = await fetchNotes()
  } catch (error) {
    notesError.value = error.messageText
  }
})
</script>

<template>
  <div class="page-home">
    <section class="hero">
      <div class="hero-copy">
        <p v-if="homeError" class="missing">{{ homeError }}</p>
        <template v-else-if="home">
          <h1>{{ home.nickname }}</h1>
          <p class="intro">{{ home.intro }}</p>
        </template>
      </div>
      <div class="figure">
        <div class="back"></div>
        <div class="block"></div>
        <p v-if="skinError" class="missing">{{ skinError }}</p>
        <template v-else-if="skin">
          <img :src="skin.imagePath" :alt="skin.title + '正面'" />
          <p class="caption">{{ skin.title }}</p>
        </template>
      </div>
    </section>

    <section class="home-works">
      <h2>作品</h2>
      <p v-if="worksError" class="missing">{{ worksError }}</p>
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
    </section>

    <section class="notes-band">
      <h2>最近的笔记</h2>
      <div class="notes-sheet">
        <p v-if="notesError" class="missing">{{ notesError }}</p>
        <router-link
          v-for="note in notes"
          :key="note.id"
          class="note-row"
          :to="`/articles/${note.id}`"
        >
          <time :datetime="note.publishedOn">{{ zhDate(note.publishedOn) }}</time>
          <span>
            <strong>{{ note.title }}</strong>
            <span class="summary">{{ note.summary }}</span>
          </span>
        </router-link>
      </div>
    </section>
  </div>
</template>
