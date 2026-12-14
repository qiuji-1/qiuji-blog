<!-- 这一页显示：秋霁和短介绍、装框的书桌照片、风带、两件一样大的作品、最近的笔记。 -->
<script setup>
import { onMounted, ref } from 'vue'
import { fetchHome, fetchNotes, fetchWorks } from '../api'
import WindBand from '../components/WindBand.vue'

const home = ref(null)
const homeError = ref('')
const works = ref([])
const worksError = ref('')
const notes = ref([])
const notesError = ref('')

function noteDate(iso) {
  if (!iso) return ''
  const [year, month, day] = iso.split('-')
  return `${year} · ${Number(month)} · ${Number(day)}`
}

function host(url) {
  return url.replace(/^https?:\/\//, '')
}

onMounted(async () => {
  document.title = '秋霁'
  try {
    home.value = await fetchHome()
  } catch (error) {
    homeError.value = error.messageText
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
    <div class="wrap">
      <section class="hero">
        <div class="hero-copy">
          <p v-if="homeError" class="missing">{{ homeError }}</p>
          <template v-else-if="home">
            <h1>{{ home.nickname }}</h1>
            <p class="hero-lead">{{ home.intro }}</p>
          </template>
          <div class="hero-meta">
            <span class="chip">文章</span>
            <span class="chip">作品</span>
            <span class="chip">生活</span>
            <span class="chip">游戏视频</span>
          </div>
        </div>
        <div class="hero-figure">
          <figure class="hung-photo">
            <span class="hook" aria-hidden="true"></span>
            <div class="frame">
              <div class="mat">
                <img
                  src="/hero/hero-banner-clean.png"
                  alt="像素风书桌：蓝发的薄荷雾坐在电脑前，胸前有一把镐"
                />
              </div>
            </div>
            <figcaption class="figure-tag">薄荷雾</figcaption>
          </figure>
        </div>
      </section>
    </div>

    <WindBand />

    <div class="wrap">
      <section class="section">
        <div class="section-head">
          <h2>作品</h2>
          <router-link class="more" to="/works">全部作品</router-link>
        </div>
        <p v-if="worksError" class="missing">{{ worksError }}</p>
        <div v-else class="works">
          <a
            v-for="work in works"
            :key="work.id"
            class="work"
            :href="work.url"
            target="_blank"
            rel="noopener noreferrer"
          >
            <h3>{{ work.title }}</h3>
            <p>{{ work.summary }}</p>
            <span class="work-url">{{ host(work.url) }}</span>
          </a>
        </div>
      </section>

      <section class="section">
        <div class="section-head">
          <h2>最近的笔记</h2>
          <router-link class="more" to="/notes">全部笔记</router-link>
        </div>
        <p v-if="notesError" class="missing">{{ notesError }}</p>
        <ul v-else class="notes">
          <li v-for="note in notes" :key="note.id" class="note">
            <router-link :to="`/articles/${note.id}`">
              <time :datetime="note.publishedOn">{{ noteDate(note.publishedOn) }}</time>
              <div>
                <h3>{{ note.title }}</h3>
                <p>{{ note.summary }}</p>
              </div>
              <span class="arrow" aria-hidden="true">→</span>
            </router-link>
          </li>
        </ul>
      </section>

      <footer class="foot">
        <p class="foot-sign">秋霁</p>
      </footer>
    </div>
  </div>
</template>
