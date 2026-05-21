<template>
  <div class="music-player" :class="{ 'is-playing': isPlaying, 'expanded': isExpanded }">
    <!-- 播放器主体 -->
    <div class="player-container" @click="toggleExpand">
      <!-- 左侧：专辑封面和信息 -->
      <div class="song-info">
        <div class="album-cover">
          <img
            v-if="currentSong.cover"
            :src="currentSong.cover"
            :alt="currentSong.title"
            class="cover-image"
          />
          <div v-else class="cover-placeholder">
            <el-icon><Headset /></el-icon>
          </div>
        </div>
        <div class="song-details">
          <div class="song-title">{{ currentSong.title }}</div>
          <div class="song-artist">{{ currentSong.artist }}</div>
        </div>
      </div>

      <!-- 中间：进度条（展开时显示） -->
      <div class="progress-control" v-if="isExpanded">
        <div class="time-display">
          <span>{{ formatTime(currentTime) }}</span>
        </div>
        <div class="progress-bar" @click.stop="seekTo">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        </div>
        <div class="time-display">
          <span>{{ formatTime(duration) }}</span>
        </div>
      </div>

      <!-- 右侧：控制按钮 -->
      <div class="control-buttons" @click.stop>
        <!-- 音量控制（展开时显示） -->
        <div class="volume-control" v-if="isExpanded">
          <el-button circle size="small" @click="toggleMute" class="control-btn">
            <el-icon v-if="!isMuted"><Unlock /></el-icon>
            <el-icon v-else><Mute /></el-icon>
          </el-button>
        </div>

        <!-- 播放控制 -->
        <div class="play-controls">
          <el-button circle size="small" @click="prevSong" class="control-btn">
            <el-icon><VideoPlay /></el-icon>
          </el-button>
          <el-button
            circle
            size="default"
            @click="togglePlay"
            class="control-btn play-btn"
          >
            <el-icon v-if="isPlaying"><VideoPause /></el-icon>
            <el-icon v-else><VideoPlay /></el-icon>
          </el-button>
          <el-button circle size="small" @click="nextSong" class="control-btn">
            <el-icon><VideoPlay /></el-icon>
          </el-button>
        </div>

        <!-- 播放模式（展开时显示） -->
        <div class="mode-controls" v-if="isExpanded">
          <el-button
            circle
            size="small"
            @click="togglePlayMode"
            class="control-btn"
            :class="{ active: playMode !== 'sequence' }"
          >
            <el-icon v-if="playMode === 'shuffle'"><RefreshRight /></el-icon>
            <el-icon v-else-if="playMode === 'repeat-one'"><RefreshLeft /></el-icon>
            <el-icon v-else><Sort /></el-icon>
          </el-button>
        </div>

        <!-- 展开/收起按钮 -->
        <el-button circle size="small" @click="toggleExpand" class="control-btn expand-btn">
          <el-icon :class="{ 'rotated': isExpanded }"><ArrowUp /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 播放列表面板（展开时显示） -->
    <div class="playlist-panel" v-if="isExpanded && showPlaylist">
      <div class="playlist-header">
        <span>播放列表 ({{ playlist.length }})</span>
        <el-button text @click="showPlaylist = false">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
      <div class="playlist-items">
        <div
          v-for="(song, index) in playlist"
          :key="song.id"
          class="playlist-item"
          :class="{ active: index === currentSongIndex }"
          @click="playSong(index)"
        >
          <div class="item-index">{{ index + 1 }}</div>
          <div class="item-info">
            <div class="item-title">{{ song.title }}</div>
            <div class="item-artist">{{ song.artist }}</div>
          </div>
          <div class="item-duration">{{ song.duration || '--:--' }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import {
  VideoPlay,
  VideoPause,
  RefreshRight,
  RefreshLeft,
  Sort,
  Close,
  Headset,
  ArrowUp,
  Mute,
  Unlock
} from '@element-plus/icons-vue'

// 播放列表数据
const playlist = ref([
  {
    id: 1,
    title: '夜空中最亮的星',
    artist: '逃跑计划',
    url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3',
    cover: '',
    duration: '4:12'
  },
  {
    id: 2,
    title: '平凡之路',
    artist: '朴树',
    url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3',
    cover: '',
    duration: '4:35'
  },
  {
    id: 3,
    title: '海阔天空',
    artist: 'Beyond',
    url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3',
    cover: '',
    duration: '5:23'
  },
  {
    id: 4,
    title: '光年之外',
    artist: '邓紫棋',
    url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3',
    cover: '',
    duration: '3:55'
  },
  {
    id: 5,
    title: '起风了',
    artist: '买辣椒也用券',
    url: 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3',
    cover: '',
    duration: '5:12'
  }
])

// 播放器状态
const currentSongIndex = ref(0)
const isPlaying = ref(false)
const isExpanded = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(0.7)
const isMuted = ref(false)
const playMode = ref('sequence') // sequence, shuffle, repeat-one
const showPlaylist = ref(false)

// 音频对象
let audio = null

// 当前歌曲
const currentSong = computed(() => {
  return playlist.value[currentSongIndex.value] || {
    title: '选择一首歌曲',
    artist: '未知歌手',
    url: '',
    cover: ''
  }
})

// 进度百分比
const progressPercent = computed(() => {
  if (duration.value === 0) return 0
  return (currentTime.value / duration.value) * 100
})

// 初始化音频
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
    handleSongEnd()
  })

  audio.addEventListener('error', (e) => {
    console.error('音频加载失败:', e)
  })
}

// 播放/暂停
const togglePlay = () => {
  if (!audio.src) {
    loadSong(currentSongIndex.value)
  }

  if (isPlaying.value) {
    audio.pause()
    isPlaying.value = false
  } else {
    audio.play().catch(e => {
      console.error('播放失败:', e)
    })
    isPlaying.value = true
  }
}

// 加载歌曲
const loadSong = (index) => {
  if (index < 0 || index >= playlist.value.length) return

  currentSongIndex.value = index
  const song = playlist.value[index]

  if (audio) {
    audio.src = song.url
    audio.load()

    if (isPlaying.value) {
      audio.play().catch(e => {
        console.error('播放失败:', e)
      })
    }
  }
}

// 播放指定歌曲
const playSong = (index) => {
  loadSong(index)
  isPlaying.value = true
  audio.play().catch(e => {
    console.error('播放失败:', e)
  })
}

// 上一首
const prevSong = () => {
  let newIndex = currentSongIndex.value - 1
  if (newIndex < 0) {
    newIndex = playlist.value.length - 1
  }
  loadSong(newIndex)
  if (isPlaying.value) {
    audio.play()
  }
}

// 下一首
const nextSong = () => {
  let newIndex = currentSongIndex.value + 1
  if (newIndex >= playlist.value.length) {
    newIndex = 0
  }
  loadSong(newIndex)
  if (isPlaying.value) {
    audio.play()
  }
}

// 歌曲结束处理
const handleSongEnd = () => {
  if (playMode.value === 'repeat-one') {
    audio.currentTime = 0
    audio.play()
  } else if (playMode.value === 'shuffle') {
    const randomIndex = Math.floor(Math.random() * playlist.value.length)
    loadSong(randomIndex)
    audio.play()
  } else {
    nextSong()
  }
}

// 跳转到指定位置
const seekTo = (event) => {
  const bar = event.currentTarget
  const rect = bar.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  if (audio && duration.value) {
    audio.currentTime = percent * duration.value
  }
}

// 更新音量
const updateVolume = (value) => {
  if (audio) {
    audio.volume = value
    isMuted.value = value === 0
  }
}

// 静音切换
const toggleMute = () => {
  if (isMuted.value) {
    audio.volume = volume.value || 0.7
    isMuted.value = false
  } else {
    audio.volume = 0
    isMuted.value = true
  }
}

// 切换播放模式
const togglePlayMode = () => {
  const modes = ['sequence', 'shuffle', 'repeat-one']
  const currentIndex = modes.indexOf(playMode.value)
  playMode.value = modes[(currentIndex + 1) % modes.length]
}

// 切换展开/收起
const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

// 格式化时间
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 生命周期
onMounted(() => {
  initAudio()
})

onUnmounted(() => {
  if (audio) {
    audio.pause()
    audio = null
  }
})
</script>

<style scoped>
.music-player {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
  cursor: pointer;
  overflow: hidden;
}

.music-player.expanded {
  bottom: 0;
  right: 0;
  left: 0;
  border-radius: 0;
  cursor: default;
}

.player-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 15px;
  gap: 12px;
  min-width: 280px;
}

/* 紧凑模式 */
.music-player:not(.expanded) .player-container {
  padding: 8px 12px;
  min-width: 200px;
}

/* 左侧歌曲信息 */
.song-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.album-cover {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  flex-shrink: 0;
  transition: all 0.3s ease;
}

.music-player.expanded .album-cover {
  width: 56px;
  height: 56px;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 20px;
}

.song-details {
  overflow: hidden;
  min-width: 0;
}

.song-title {
  color: #333;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  color: #666;
  font-size: 12px;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 中间进度控制 */
.progress-control {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  max-width: 400px;
}

.time-display {
  color: #666;
  font-size: 11px;
  min-width: 36px;
  text-align: center;
}

.progress-bar {
  flex: 1;
  height: 4px;
  background: #e0e0e0;
  border-radius: 2px;
  cursor: pointer;
  position: relative;
  transition: height 0.2s;
}

.progress-bar:hover {
  height: 6px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  transition: width 0.1s;
}

/* 右侧控制按钮 */
.control-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.control-btn {
  background: transparent;
  border: none;
  color: #666;
  transition: all 0.2s;
}

.control-btn:hover {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.control-btn.active {
  color: #667eea;
}

.play-btn {
  background: #667eea;
  color: #fff;
  font-size: 18px;
}

.play-btn:hover {
  background: #5a6fd6;
  color: #fff;
}

.expand-btn {
  margin-left: 4px;
}

.expand-btn .el-icon {
  transition: transform 0.3s;
}

.expand-btn .el-icon.rotated {
  transform: rotate(180deg);
}

/* 播放列表面板 */
.playlist-panel {
  position: absolute;
  bottom: 100%;
  right: 0;
  width: 320px;
  max-height: 300px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 12px 12px 0 0;
  overflow: hidden;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.1);
}

.playlist-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
  color: #333;
  font-size: 14px;
  font-weight: 600;
}

.playlist-items {
  max-height: 260px;
  overflow-y: auto;
}

.playlist-item {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.playlist-item:hover {
  background: rgba(102, 126, 234, 0.05);
}

.playlist-item.active {
  background: rgba(102, 126, 234, 0.1);
}

.item-index {
  width: 24px;
  color: #999;
  font-size: 12px;
}

.item-info {
  flex: 1;
  overflow: hidden;
}

.item-title {
  color: #333;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-artist {
  color: #999;
  font-size: 11px;
  margin-top: 2px;
}

.item-duration {
  color: #999;
  font-size: 12px;
  margin-left: 12px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .music-player {
    bottom: 10px;
    right: 10px;
    left: 10px;
  }

  .music-player.expanded {
    bottom: 0;
    right: 0;
    left: 0;
  }

  .player-container {
    padding: 6px 10px;
    gap: 8px;
    min-width: auto;
  }

  .album-cover {
    width: 36px;
    height: 36px;
  }

  .music-player.expanded .album-cover {
    width: 44px;
    height: 44px;
  }

  .song-title {
    font-size: 13px;
  }

  .song-artist {
    font-size: 11px;
  }

  .control-buttons {
    gap: 4px;
  }

  .control-btn {
    font-size: 14px;
  }

  .play-btn {
    font-size: 16px;
  }

  .playlist-panel {
    width: calc(100% - 20px);
    right: 10px;
  }
}
</style>
