<template>
  <div class="music-player">
    <!-- 空状态 -->
    <div v-if="playlist.length === 0" class="empty-state">
      <div class="empty-disc">
        <svg viewBox="0 0 24 24" width="48" height="48" fill="currentColor">
          <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"/>
        </svg>
      </div>
      <p class="empty-text">暂无歌曲</p>
      <p class="empty-hint">请在后台添加播放列表</p>
    </div>

    <!-- 播放器内容 -->
    <template v-else>
      <!-- 唱片区域 -->
      <div class="disc-container" :class="{ spinning: isPlaying }">
        <div class="disc">
          <div class="disc-inner">
            <img
              v-if="currentSong.cover"
              :src="currentSong.cover"
              :alt="currentSong.title"
              class="cover-image"
            />
            <div v-else class="cover-placeholder">
              <svg viewBox="0 0 24 24" width="40" height="40" fill="currentColor">
                <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"/>
              </svg>
            </div>
          </div>
        </div>
        <!-- 唱针 -->
        <div class="tonearm" :class="{ playing: isPlaying }">
          <div class="tonearm-base"></div>
          <div class="tonearm-arm"></div>
        </div>
      </div>

      <!-- 歌曲信息 -->
      <div class="song-info">
        <div class="song-title">{{ currentSong.title }}</div>
        <div class="song-artist">{{ currentSong.artist }}</div>
      </div>

      <!-- 进度条 -->
      <div class="progress-section">
        <span class="time">{{ formatTime(currentTime) }}</span>
        <div class="progress-bar" @click="seekTo">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        </div>
        <span class="time">{{ formatTime(duration) }}</span>
      </div>

      <!-- 控制按钮 -->
      <div class="controls">
        <button class="control-btn" @click="prevSong">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
            <path d="M6 6h2v12H6zm3.5 6l8.5 6V6z"/>
          </svg>
        </button>
        <button class="control-btn play-btn" @click="togglePlay">
          <svg v-if="isPlaying" viewBox="0 0 24 24" width="28" height="28" fill="currentColor">
            <path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z"/>
          </svg>
          <svg v-else viewBox="0 0 24 24" width="28" height="28" fill="currentColor">
            <path d="M8 5v14l11-7z"/>
          </svg>
        </button>
        <button class="control-btn" @click="nextSong">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
            <path d="M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z"/>
          </svg>
        </button>
      </div>

      <!-- 音量控制 -->
      <div class="volume-section">
        <button class="control-btn small" @click="toggleMute">
          <svg v-if="!isMuted" viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
            <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/>
          </svg>
          <svg v-else viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
            <path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z"/>
          </svg>
        </button>
        <div class="volume-bar" @click="setVolume">
          <div class="volume-fill" :style="{ width: (volume * 100) + '%' }"></div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  songs: {
    type: Array,
    default: () => []
  }
})

const playlist = ref([])

const currentSongIndex = ref(0)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(0.7)
const isMuted = ref(false)

let audio = null

const currentSong = computed(() => {
  return playlist.value[currentSongIndex.value] || {
    title: '暂无歌曲',
    artist: '请添加播放列表',
    url: '',
    cover: ''
  }
})

watch(() => props.songs, (newSongs) => {
  playlist.value = newSongs || []
  currentSongIndex.value = 0
  if (audio && playlist.value.length > 0) {
    loadSong(0)
  }
}, { immediate: true, deep: true })

const progressPercent = computed(() => {
  if (duration.value === 0) return 0
  return (currentTime.value / duration.value) * 100
})

const initAudio = () => {
  audio = new Audio()
  audio.volume = volume.value

  audio.addEventListener('timeupdate', () => {
    currentTime.value = audio.currentTime
  })

  audio.addEventListener('loadedmetadata', () => {
    duration.value = audio.duration
  })

  audio.addEventListener('ended', () => {
    nextSong()
  })
}

const togglePlay = () => {
  if (playlist.value.length === 0) return

  if (!audio.src) {
    loadSong(currentSongIndex.value)
  }

  if (isPlaying.value) {
    audio.pause()
    isPlaying.value = false
  } else {
    audio.play().catch(e => console.error('播放失败:', e))
    isPlaying.value = true
  }
}

const loadSong = (index) => {
  if (index < 0 || index >= playlist.value.length) return
  currentSongIndex.value = index
  const song = playlist.value[index]
  if (audio) {
    audio.src = song.url
    audio.load()
  }
}

const prevSong = () => {
  let newIndex = currentSongIndex.value - 1
  if (newIndex < 0) newIndex = playlist.value.length - 1
  loadSong(newIndex)
  if (isPlaying.value) audio.play()
}

const nextSong = () => {
  let newIndex = currentSongIndex.value + 1
  if (newIndex >= playlist.value.length) newIndex = 0
  loadSong(newIndex)
  if (isPlaying.value) audio.play()
}

const seekTo = (event) => {
  const bar = event.currentTarget
  const rect = bar.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  if (audio && duration.value) {
    audio.currentTime = percent * duration.value
  }
}

const setVolume = (event) => {
  const bar = event.currentTarget
  const rect = bar.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  volume.value = Math.max(0, Math.min(1, percent))
  if (audio) audio.volume = volume.value
  isMuted.value = volume.value === 0
}

const toggleMute = () => {
  if (isMuted.value) {
    audio.volume = volume.value || 0.7
    isMuted.value = false
  } else {
    audio.volume = 0
    isMuted.value = true
  }
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

onMounted(() => initAudio())

onUnmounted(() => {
  if (audio) {
    audio.pause()
    audio = null
  }
})
</script>

<style scoped>
.music-player {
  width: 100%;
  height: 100%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

/* 唱片容器 */
.disc-container {
  position: relative;
  width: 140px;
  height: 140px;
  margin-bottom: 12px;
}

.disc {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: radial-gradient(circle at center, #1a1a1a 0%, #0d0d0d 50%, #1a1a1a 100%);
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5),
              inset 0 0 30px rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: none;
}

.disc-container.spinning .disc {
  animation: spin 8s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.disc-inner {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid rgba(255, 255, 255, 0.1);
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #333, #1a1a1a);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.3);
}

/* 唱针 */
.tonearm {
  position: absolute;
  top: -10px;
  right: -30px;
  width: 60px;
  height: 80px;
  transform-origin: top right;
  transition: transform 0.5s ease;
  transform: rotate(-25deg);
}

.tonearm.playing {
  transform: rotate(0deg);
}

.tonearm-base {
  position: absolute;
  top: 0;
  right: 0;
  width: 12px;
  height: 12px;
  background: #666;
  border-radius: 50%;
  z-index: 2;
}

.tonearm-arm {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 4px;
  height: 60px;
  background: linear-gradient(to bottom, #888, #666);
  border-radius: 2px;
  transform-origin: top center;
  transform: rotate(30deg);
}

.tonearm-arm::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: -3px;
  width: 10px;
  height: 10px;
  background: #555;
  border-radius: 50%;
}

/* 歌曲信息 */
.song-info {
  text-align: center;
  margin-bottom: 8px;
}

.song-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
}

.song-artist {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

/* 进度条 */
.progress-section {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  margin-bottom: 12px;
}

.time {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  min-width: 35px;
}

.progress-bar {
  flex: 1;
  height: 3px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  cursor: pointer;
  position: relative;
}

.progress-bar:hover {
  height: 5px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 2px;
}

/* 控制按钮 */
.controls {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
}

.control-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.control-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.control-btn.small {
  padding: 4px;
}

.play-btn {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.play-btn:hover {
  transform: scale(1.05);
  background: linear-gradient(135deg, #5a6fd6, #6a4192);
}

/* 音量控制 */
.volume-section {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  max-width: 120px;
}

.volume-bar {
  flex: 1;
  height: 3px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  cursor: pointer;
}

.volume-bar:hover {
  height: 5px;
}

.volume-fill {
  height: 100%;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 2px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
  text-align: center;
}

.empty-disc {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: radial-gradient(circle at center, #1a1a1a 0%, #0d0d0d 50%, #1a1a1a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.2);
  margin-bottom: 12px;
}

.empty-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 4px 0;
}

.empty-hint {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.3);
  margin: 0;
}
</style>
