<template>
  <div class="photos-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">摄影管理</h1>
        <p class="page-subtitle">管理你的照片和相册</p>
      </div>
      <div class="page-actions">
        <button class="btn btn--secondary" @click="showAlbumModal = true">
          <el-icon><Folder /></el-icon>
          管理合集
        </button>
        <button class="btn btn--primary" @click="showUploadModal = true">
          <el-icon><Plus /></el-icon>
          上传照片
        </button>
      </div>
    </div>

    <!-- 照片网格 -->
    <div v-loading="loading" class="photo-grid">
      <div
        v-for="photo in photoStore.photos"
        :key="photo.id"
        class="photo-card"
      >
        <div class="photo-card__image">
          <img
            v-if="photo.url"
            :src="photo.url"
            class="photo-card__img"
          />
          <div v-else class="photo-card__placeholder">
            <el-icon :size="28"><Picture /></el-icon>
          </div>
          <span v-if="photo.albumName" class="photo-card__badge">
            {{ photo.albumName }}
          </span>
          <div class="photo-card__hover">
            <button class="photo-card__action photo-card__action--primary" @click="editPhoto(photo)" title="编辑">
              <el-icon :size="16"><Edit /></el-icon>
            </button>
            <button class="photo-card__action photo-card__action--default" @click="viewPhotoComments(photo)" title="评论">
              <el-icon :size="16"><Message /></el-icon>
            </button>
            <button class="photo-card__action photo-card__action--danger" @click="deletePhoto(photo.id)" title="删除">
              <el-icon :size="16"><Delete /></el-icon>
            </button>
          </div>
        </div>
        <div class="photo-card__body">
          <p class="photo-card__caption">{{ truncateText(photo.caption, 50) || '暂无配文' }}</p>
          <div v-if="getTagsArray(photo.tags).length > 0" class="photo-card__tags">
            <span
              v-for="tag in getTagsArray(photo.tags)"
              :key="tag"
              class="tag tag--blue"
            >{{ tag }}</span>
          </div>
          <span class="photo-card__date">{{ formatDate(photo.shootTime) || formatDate(photo.createTime) }}</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div
        v-if="!loading && photoStore.photos.length === 0"
        class="photo-empty"
      >
        <el-icon :size="40" class="photo-empty__icon"><Picture /></el-icon>
        <p class="photo-empty__text">暂无照片</p>
        <button class="btn btn--primary btn--sm" @click="showUploadModal = true">上传第一张</button>
      </div>
    </div>

    <!-- 上传照片弹窗 -->
    <el-dialog
      title="上传照片"
      v-model="showUploadModal"
      width="640px"
      :close-on-click-modal="false"
    >
      <div class="modal-body">
        <el-upload
          ref="uploadRef"
          :action="uploadUrl"
          :multiple="true"
          :before-upload="beforeUpload"
          :on-success="onUploadSuccess"
          :on-error="onUploadError"
          :file-list="uploadFiles"
          accept="image/*"
          list-type="picture-card"
          :auto-upload="false"
          @change="onUploadFilesChange"
        >
          <el-icon class="text-4xl text-gray-400"><Plus /></el-icon>
        </el-upload>

        <div v-if="uploadFiles.length > 0" class="upload-meta">
          <h4 class="upload-meta__title">填写照片信息</h4>
          <div
            v-for="(file, index) in uploadFiles"
            :key="file.uid"
            class="upload-item"
          >
            <div class="upload-item__preview">
              <img
                v-if="file.url || file.response?.url"
                :src="file.url || file.response.url"
                class="upload-item__thumb"
              />
              <div v-else class="upload-item__thumb upload-item__thumb--empty">
                <el-icon class="text-gray-400"><Picture /></el-icon>
              </div>
            </div>
            <div class="upload-item__form">
              <div class="form-group">
                <label class="form-label">照片描述</label>
                <el-input
                  type="textarea"
                  v-model="file.description"
                  placeholder="请输入照片描述"
                  :rows="2"
                />
              </div>
              <div class="form-row">
                <div class="form-group form-group--half">
                  <label class="form-label">标签</label>
                  <el-select
                    v-model="file.tags"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="按回车添加"
                    class="w-full"
                  />
                </div>
                <div class="form-group form-group--half">
                  <label class="form-label">分类</label>
                  <el-select
                    v-model="file.albumId"
                    placeholder="选择分类"
                    class="w-full"
                  >
                    <el-option label="不归属任何合集" :value="''" />
                    <el-option
                      v-for="item in albumList"
                      :key="item.id"
                      :label="item.name"
                      :value="item.id"
                    />
                  </el-select>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <button class="btn btn--secondary" @click="showUploadModal = false">取消</button>
        <button
          class="btn btn--primary"
          @click="submitUpload"
          :disabled="uploadFiles.length === 0"
        >确认上传</button>
      </template>
    </el-dialog>

    <!-- 编辑照片弹窗 -->
    <el-dialog
      title="编辑照片"
      v-model="showEditModal"
      width="500px"
    >
      <div v-if="editingPhoto" class="modal-body">
        <div class="edit-preview">
          <img
            :src="editingPhoto.url"
            class="edit-preview__img"
          />
        </div>
        <div class="form-group">
          <label class="form-label">配文</label>
          <input
            v-model="editingForm.caption"
            type="text"
            class="form-input"
            placeholder="输入照片配文"
          />
        </div>
        <div class="form-group">
          <label class="form-label">标签</label>
          <el-select
            v-model="editingForm.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入标签，按回车添加"
            class="w-full"
          />
        </div>
        <div class="form-group">
          <label class="form-label">拍摄时间</label>
          <el-date-picker
            v-model="editingForm.shootTime"
            type="datetime"
            placeholder="选择拍摄时间"
            class="w-full"
          />
        </div>
        <div class="form-group">
          <label class="form-label">归属合集</label>
          <el-select
            v-model="editingForm.albumId"
            placeholder="选择合集"
            class="w-full"
          >
            <el-option label="不归属任何合集" :value="''" />
            <el-option
              v-for="item in albumList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </div>
      </div>

      <template #footer>
        <button class="btn btn--secondary" @click="showEditModal = false">取消</button>
        <button class="btn btn--primary" @click="submitEdit">保存修改</button>
      </template>
    </el-dialog>

    <!-- 合集管理弹窗 -->
    <el-dialog
      title="管理合集"
      v-model="showAlbumModal"
      width="640px"
    >
      <div class="modal-body">
        <!-- 新建相册表单 -->
        <div v-if="showCreateAlbum" class="album-form">
          <h4 class="album-form__title">新建相册</h4>
          <div class="form-group">
            <label class="form-label">相册名称</label>
            <input
              v-model="newAlbum.name"
              type="text"
              class="form-input"
              placeholder="输入相册名称"
            />
          </div>
          <div class="form-group">
            <label class="form-label">封面图片</label>
            <div v-if="newAlbum.coverUrl" class="album-cover-preview">
              <img :src="newAlbum.coverUrl" class="album-cover-preview__img" />
            </div>
            <el-upload
              :action="uploadUrl"
              :before-upload="beforeAlbumCoverUpload"
              :on-success="onAlbumCoverUploadSuccess"
              :on-error="onAlbumCoverUploadError"
              :file-list="albumCoverFiles"
              accept="image/*"
              list-type="picture-card"
              :auto-upload="false"
              @change="onAlbumCoverChange"
            >
              <el-icon class="text-4xl text-gray-400"><Plus /></el-icon>
            </el-upload>
          </div>
          <div class="album-form__actions">
            <button class="btn btn--secondary btn--sm" @click="cancelCreateAlbum">取消</button>
            <button class="btn btn--primary btn--sm" @click="createAlbum">创建</button>
          </div>
        </div>

        <!-- 相册列表头部 -->
        <div class="album-list-header">
          <h4 class="album-list-header__title">相册列表</h4>
          <button
            v-if="!showCreateAlbum"
            class="btn btn--primary btn--sm"
            @click="showCreateAlbum = true"
          >
            <el-icon><Plus /></el-icon>
            新建相册
          </button>
        </div>

        <!-- 空状态 -->
        <div v-if="albumStore.albums.length === 0" class="album-empty">
          <el-icon :size="32" class="photo-empty__icon"><Folder /></el-icon>
          <p class="photo-empty__text">暂无相册</p>
        </div>

        <!-- 相册列表 -->
        <div v-else class="album-list">
          <div
            v-for="album in albumStore.albums"
            :key="album.id"
            class="album-item"
            @click="handleOpenAlbum(album.id)"
          >
            <div class="album-item__cover">
              <img
                v-if="album.coverUrl"
                :src="album.coverUrl"
                class="album-item__img"
              />
              <div v-else class="album-item__placeholder">
                <el-icon :size="20"><Folder /></el-icon>
              </div>
            </div>
            <div class="album-item__info">
              <h5 class="album-item__name">{{ album.name }}</h5>
              <p class="album-item__count">{{ album.photoCount || 0 }} 张照片</p>
            </div>
            <div class="album-item__actions" @click.stop>
              <button class="row-action row-action--primary" @click="editAlbum(album)" title="编辑">
                <el-icon :size="14"><Edit /></el-icon>
              </button>
              <button class="row-action row-action--danger" @click="deleteAlbum(album.id)" title="删除">
                <el-icon :size="14"><Delete /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <button class="btn btn--secondary" @click="showAlbumModal = false">关闭</button>
      </template>
    </el-dialog>

    <!-- 编辑相册弹窗 -->
    <el-dialog
      title="编辑相册"
      v-model="showEditAlbumModal"
      width="500px"
    >
      <div v-if="editingAlbum" class="modal-body">
        <div class="form-group">
          <label class="form-label">相册名称</label>
          <input
            v-model="editingAlbumForm.name"
            type="text"
            class="form-input"
            placeholder="输入相册名称"
          />
        </div>
        <div class="form-group">
          <label class="form-label">封面图片</label>
          <div v-if="editingAlbumForm.coverUrl" class="album-cover-preview">
            <img :src="editingAlbumForm.coverUrl" class="album-cover-preview__img" />
          </div>
          <el-upload
            :action="uploadUrl"
            :before-upload="beforeAlbumCoverUpload"
            :on-success="onEditAlbumCoverUploadSuccess"
            :on-error="onAlbumCoverUploadError"
            :file-list="editingAlbumCoverFiles"
            accept="image/*"
            list-type="picture-card"
            :auto-upload="false"
            @change="onEditAlbumCoverChange"
          >
            <el-icon class="text-4xl text-gray-400"><Plus /></el-icon>
          </el-upload>
        </div>
      </div>

      <template #footer>
        <button class="btn btn--secondary" @click="cancelEditAlbum">取消</button>
        <button class="btn btn--primary" @click="submitEditAlbum">保存修改</button>
      </template>
    </el-dialog>

    <!-- 照片评论弹窗 -->
    <el-dialog
      title="照片评论管理"
      v-model="showCommentModal"
      width="700px"
    >
      <div v-if="currentPhoto" class="modal-body">
        <div class="comment-photo-info">
          <img :src="currentPhoto.url" class="comment-photo-info__img" />
          <div>
            <h4 class="comment-photo-info__caption">{{ currentPhoto.caption || '暂无配文' }}</h4>
            <p class="comment-photo-info__count">{{ photoComments.length }} 条评论</p>
          </div>
        </div>

        <div v-if="photoComments.length > 0" class="comment-list">
          <div
            v-for="comment in photoComments"
            :key="comment.id"
            class="comment-item"
          >
            <div class="comment-item__avatar">
              {{ getAvatarInitial(comment.nickname) }}
            </div>
            <div class="comment-item__content">
              <div class="comment-item__header">
                <div class="comment-item__user">
                  <span class="comment-item__name">{{ comment.nickname }}</span>
                  <span v-if="comment.isAnonymous" class="tag tag--orange tag--sm">匿名</span>
                </div>
                <span class="comment-item__time">{{ formatDate(comment.createTime) }}</span>
              </div>
              <p class="comment-item__text">{{ comment.content }}</p>
              <div class="comment-item__footer">
                <span class="comment-item__email">{{ comment.email || '-' }}</span>
                <button
                  @click="handleDeletePhotoComment(comment)"
                  class="comment-item__delete"
                >删除</button>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="comment-empty">
          <el-icon :size="32" class="photo-empty__icon"><Message /></el-icon>
          <p class="photo-empty__text">暂无评论</p>
        </div>
      </div>

      <template #footer>
        <button class="btn btn--secondary" @click="showCommentModal = false">关闭</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Picture, Edit, Delete, Folder, Message
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { usePhotoStore } from '@/stores/photo'
import { useAlbumStore } from '@/stores/album'
import request from '@/utils/request'

const loading = ref(false)
const photoStore = usePhotoStore()
const albumStore = useAlbumStore()
const router = useRouter()

const albumList = computed(() => {
  if (!albumStore.albums || !Array.isArray(albumStore.albums)) {
    return []
  }
  return albumStore.albums
    .filter(item => item && item.id && typeof item.id === 'number')
    .map(item => ({
      id: item.id,
      name: item.name || '未命名相册',
      coverUrl: item.coverUrl || ''
    }))
})

const showUploadModal = ref(false)
const showEditModal = ref(false)
const showAlbumModal = ref(false)
const showCreateAlbum = ref(false)
const showEditAlbumModal = ref(false)

const uploadRef = ref(null)
const uploadFiles = ref([])
const uploadUrl = import.meta.env.VITE_API_BASE_URL + '/photos/upload'

const editingPhoto = ref(null)
const editingForm = reactive({
  caption: '',
  tags: [],
  shootTime: null,
  albumId: null
})

const newAlbum = reactive({ name: '', coverUrl: '' })
const albumCoverFiles = ref([])

const editingAlbum = ref(null)
const editingAlbumForm = reactive({ name: '', coverUrl: '' })
const editingAlbumCoverFiles = ref([])

const album = ref(null)

const showCommentModal = ref(false)
const currentPhoto = ref(null)
const photoComments = ref([])

onMounted(() => {
  fetchPhotos()
  fetchAlbums()
})

async function fetchPhotos() {
  loading.value = true
  try {
    await photoStore.fetchPhotos()
  } finally {
    loading.value = false
  }
}

async function fetchAlbums() {
  try {
    await albumStore.fetchAlbums()
  } catch (error) {
    console.error('获取相册列表失败:', error)
  }
}

function handleOpenAlbum(albumId) {
  if (albumId) {
    router.push(`/photos?albumId=${albumId}`)
  }
}

function getTagsArray(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) {
    return tags.filter(t => t && t.trim())
  } else if (typeof tags === 'string') {
    return tags.split(',').filter(t => t.trim())
  }
  return []
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function truncateText(text, maxLength) {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size / 1024 / 1024 >= 20) {
    ElMessage.error('图片大小不能超过 20MB')
    return false
  }
  return true
}

function onUploadFilesChange(file, fileList) {
  uploadFiles.value = fileList
    .filter(f => f && f.uid)
    .map(f => ({
      ...f,
      description: f.description || '',
      tags: f.tags || [],
      albumId: f.albumId || ''
    }))
}

function onUploadSuccess(response, file, fileList) {
  const index = uploadFiles.value.findIndex(f => f.uid === file.uid)
  if (index !== -1 && response.data && response.data.url) {
    uploadFiles.value[index].url = response.data.url
  }
}

function onUploadError(error, file, fileList) {
  ElMessage.error('上传失败: ' + error.message)
}

async function submitUpload() {
  if (!uploadRef.value || uploadFiles.value.length === 0) return

  loading.value = true
  try {
    let successCount = 0

    for (const file of uploadFiles.value) {
      const formData = new FormData()
      formData.append('file', file.raw)

      try {
        const uploadRes = await request.post('/photos/upload', formData)

        if (uploadRes.data && uploadRes.data.url) {
          const albumId = file.albumId === '' || file.albumId === null || file.albumId === undefined
            ? null
            : Number(file.albumId)
          const tags = file.tags && file.tags.length > 0 ? file.tags : null

          await photoStore.createPhoto({
            name: file.name,
            url: uploadRes.data.url,
            caption: file.description || '',
            tags: tags,
            albumId: albumId
          })
          successCount++
        }
      } catch (uploadError) {
        console.error(`上传文件 ${file.name} 失败:`, uploadError)
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功上传 ${successCount} 张照片`)
      showUploadModal.value = false
      uploadFiles.value = []
      await fetchPhotos()
      await fetchAlbums()
    } else {
      ElMessage.error('所有照片上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

function editPhoto(photo) {
  editingPhoto.value = photo
  editingForm.caption = photo.caption || ''
  editingForm.tags = getTagsArray(photo.tags)
  editingForm.shootTime = photo.shootTime ? new Date(photo.shootTime) : null
  editingForm.albumId = photo.albumId || null
  showEditModal.value = true
}

async function submitEdit() {
  if (!editingPhoto.value) return

  loading.value = true
  try {
    const albumId = editingForm.albumId === '' ? null : editingForm.albumId
    const tags = editingForm.tags && editingForm.tags.length > 0 ? editingForm.tags.join(',') : null
    await photoStore.updatePhoto(editingPhoto.value.id, {
      caption: editingForm.caption,
      tags: tags,
      shootTime: editingForm.shootTime,
      albumId: albumId
    })
    ElMessage.success('修改成功')
    showEditModal.value = false
    editingPhoto.value = null
    await fetchPhotos()
  } catch (error) {
    ElMessage.error('修改失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

async function deletePhoto(id) {
  try {
    await ElMessageBox.confirm('确定要删除这张照片吗？', '提示', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    loading.value = true
    await photoStore.deletePhoto(id)
    ElMessage.success('删除成功')
    await fetchPhotos()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

function onAlbumCoverChange(file, fileList) {
  albumCoverFiles.value = fileList
}

function beforeAlbumCoverUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size / 1024 / 1024 >= 5) {
    ElMessage.error('封面图片大小不能超过 5MB')
    return false
  }
  return true
}

function onAlbumCoverUploadSuccess(response, file, fileList) {
  if (response.data && response.data.url) {
    newAlbum.coverUrl = response.data.url
  }
}

function onAlbumCoverUploadError(error) {
  ElMessage.error('封面上传失败: ' + error.message)
}

function cancelCreateAlbum() {
  showCreateAlbum.value = false
  newAlbum.name = ''
  newAlbum.coverUrl = ''
  albumCoverFiles.value = []
}

async function createAlbum() {
  if (!newAlbum.name.trim()) {
    ElMessage.warning('请输入相册名称')
    return
  }

  loading.value = true
  try {
    if (albumCoverFiles.value.length > 0 && albumCoverFiles.value[0].raw) {
      const formData = new FormData()
      formData.append('file', albumCoverFiles.value[0].raw)
      const uploadRes = await request.post('/photos/upload', formData)
      if (uploadRes.data && uploadRes.data.url) {
        newAlbum.coverUrl = uploadRes.data.url
      }
    }

    await albumStore.createAlbum({
      name: newAlbum.name,
      coverUrl: newAlbum.coverUrl || null
    })
    ElMessage.success('相册创建成功')
    cancelCreateAlbum()
  } catch (error) {
    ElMessage.error('创建失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

function editAlbum(album) {
  editingAlbum.value = album
  editingAlbumForm.name = album.name || ''
  editingAlbumForm.coverUrl = album.coverUrl || ''
  editingAlbumCoverFiles.value = []
  showEditAlbumModal.value = true
}

function onEditAlbumCoverChange(file, fileList) {
  editingAlbumCoverFiles.value = fileList
}

function onEditAlbumCoverUploadSuccess(response) {
  if (response.data && response.data.url) {
    editingAlbumForm.coverUrl = response.data.url
  }
}

function cancelEditAlbum() {
  showEditAlbumModal.value = false
  editingAlbum.value = null
  editingAlbumForm.name = ''
  editingAlbumForm.coverUrl = ''
  editingAlbumCoverFiles.value = []
}

async function submitEditAlbum() {
  if (!editingAlbum.value || !editingAlbumForm.name.trim()) {
    ElMessage.warning('请输入相册名称')
    return
  }

  loading.value = true
  try {
    if (editingAlbumCoverFiles.value.length > 0 && editingAlbumCoverFiles.value[0].raw) {
      const formData = new FormData()
      formData.append('file', editingAlbumCoverFiles.value[0].raw)
      const uploadRes = await request.post('/photos/upload', formData)
      if (uploadRes.data && uploadRes.data.url) {
        editingAlbumForm.coverUrl = uploadRes.data.url
      }
    }

    await albumStore.updateAlbum(editingAlbum.value.id, {
      name: editingAlbumForm.name,
      coverUrl: editingAlbumForm.coverUrl || null
    })
    ElMessage.success('相册更新成功')
    cancelEditAlbum()
    await fetchAlbums()
  } catch (error) {
    ElMessage.error('更新失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

async function deleteAlbum(id) {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个相册吗？删除后照片将不再关联到此相册，但不会被删除。',
      '提示',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
    loading.value = true
    await albumStore.deleteAlbum(id)
    ElMessage.success('删除成功')
    await fetchPhotos()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

async function viewPhotoComments(photo) {
  currentPhoto.value = photo
  showCommentModal.value = true
  await fetchPhotoComments(photo.id)
}

async function fetchPhotoComments(photoId) {
  try {
    const res = await request.get(`/comments/photo/${photoId}`)
    if (res.data) {
      photoComments.value = res.data.records || res.data
    }
  } catch (error) {
    ElMessage.error('获取评论列表失败')
    console.error('获取照片评论失败:', error)
  }
}

async function handleDeletePhotoComment(comment) {
  try {
    await ElMessageBox.confirm(
      `确定要删除这条评论吗？\n\n评论者：${comment.nickname}\n内容：${comment.content.substring(0, 50)}${comment.content.length > 50 ? '...' : ''}`,
      '删除评论',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await request.delete(`/comments/${comment.id}`)
    ElMessage.success('评论删除成功')
    await fetchPhotoComments(currentPhoto.value.id)
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('评论删除失败')
    }
  }
}

function getAvatarInitial(nickname) {
  if (!nickname) return '?'
  return nickname.charAt(0).toUpperCase()
}
</script>

<style scoped>
/* 页面结构 */
.photos-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
  letter-spacing: -0.025em;
}

.page-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin-top: 2px;
}

.page-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* 按钮 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
  white-space: nowrap;
}

.btn--primary {
  background: #111827;
  color: #ffffff;
}

.btn--primary:hover {
  background: #374151;
}

.btn--secondary {
  background: #ffffff;
  color: #374151;
  border: 1px solid #e5e7eb;
}

.btn--secondary:hover {
  background: #f9fafb;
  border-color: #d1d5db;
}

.btn--sm {
  padding: 5px 12px;
  font-size: 12px;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 照片网格 */
.photo-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.photo-card {
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
  transition: all 0.2s ease;
}

.photo-card:hover {
  border-color: #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.photo-card__image {
  position: relative;
  height: 200px;
  background: #f3f4f6;
}

.photo-card__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.photo-card__placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #d1d5db;
}

.photo-card__badge {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 3px 8px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  color: #ffffff;
  font-size: 11px;
  border-radius: 4px;
}

.photo-card__hover {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  opacity: 0;
  transition: opacity 0.2s;
}

.photo-card:hover .photo-card__hover {
  opacity: 1;
}

.photo-card__action {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}

.photo-card__action--primary {
  background: rgba(255, 255, 255, 0.95);
  color: #3b82f6;
}

.photo-card__action--primary:hover {
  background: #ffffff;
}

.photo-card__action--default {
  background: rgba(255, 255, 255, 0.95);
  color: #6b7280;
}

.photo-card__action--default:hover {
  background: #ffffff;
}

.photo-card__action--danger {
  background: rgba(255, 255, 255, 0.95);
  color: #dc2626;
}

.photo-card__action--danger:hover {
  background: #ffffff;
}

.photo-card__body {
  padding: 12px 14px;
}

.photo-card__caption {
  font-size: 13px;
  color: #374151;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.photo-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 8px;
}

.photo-card__date {
  display: block;
  font-size: 12px;
  color: #9ca3af;
  margin-top: 8px;
}

/* 标签 */
.tag {
  display: inline-flex;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.tag--blue {
  background: #eff6ff;
  color: #3b82f6;
}

.tag--orange {
  background: #fff7ed;
  color: #ea580c;
}

.tag--sm {
  padding: 1px 6px;
  font-size: 10px;
}

/* 空状态 */
.photo-empty {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 64px 24px;
}

.photo-empty__icon {
  color: #d1d5db;
  margin-bottom: 12px;
}

.photo-empty__text {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 16px;
}

/* 弹窗内容 */
.modal-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 表单 */
.form-group {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

.form-input {
  width: 100%;
  padding: 9px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  color: #111827;
  background: #ffffff;
  outline: none;
  transition: border-color 0.15s, box-shadow 0.15s;
}

.form-input::placeholder {
  color: #9ca3af;
}

.form-input:focus {
  border-color: #111827;
  box-shadow: 0 0 0 3px rgba(17, 24, 39, 0.06);
}

.form-row {
  display: flex;
  gap: 12px;
}

.form-group--half {
  flex: 1;
}

.w-full {
  width: 100%;
}

/* 上传元数据 */
.upload-meta {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.upload-meta__title {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}

.upload-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.upload-item__preview {
  flex-shrink: 0;
}

.upload-item__thumb {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  object-fit: cover;
}

.upload-item__thumb--empty {
  width: 72px;
  height: 72px;
  background: #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-item__form {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 编辑预览 */
.edit-preview {
  text-align: center;
}

.edit-preview__img {
  width: 160px;
  height: 160px;
  object-fit: cover;
  border-radius: 8px;
}

/* 行操作按钮 */
.row-action {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.row-action--primary {
  background: #eff6ff;
  color: #3b82f6;
}

.row-action--primary:hover {
  background: #dbeafe;
}

.row-action--danger {
  background: #fef2f2;
  color: #dc2626;
}

.row-action--danger:hover {
  background: #fee2e2;
}

/* 相册管理 */
.album-form {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.album-form__title {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 12px;
}

.album-form__actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  margin-top: 4px;
}

.album-cover-preview {
  margin-bottom: 12px;
}

.album-cover-preview__img {
  width: 96px;
  height: 96px;
  object-fit: cover;
  border-radius: 8px;
}

.album-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.album-list-header__title {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
}

.album-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.album-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
}

.album-item:hover {
  background: #f9fafb;
}

.album-item__cover {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  background: #f3f4f6;
}

.album-item__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.album-item__placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #d1d5db;
}

.album-item__info {
  flex: 1;
  min-width: 0;
}

.album-item__name {
  font-size: 14px;
  font-weight: 500;
  color: #111827;
}

.album-item__count {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 1px;
}

.album-item__actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.album-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 0;
}

/* 评论管理 */
.comment-photo-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.comment-photo-info__img {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 8px;
}

.comment-photo-info__caption {
  font-size: 14px;
  font-weight: 500;
  color: #111827;
}

.comment-photo-info__count {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 2px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 384px;
  overflow-y: auto;
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  transition: background 0.1s;
}

.comment-item:hover {
  background: #fafafa;
}

.comment-item__avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.comment-item__content {
  flex: 1;
  min-width: 0;
}

.comment-item__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.comment-item__user {
  display: flex;
  align-items: center;
  gap: 6px;
}

.comment-item__name {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
}

.comment-item__time {
  font-size: 12px;
  color: #9ca3af;
  flex-shrink: 0;
}

.comment-item__text {
  font-size: 13px;
  color: #374151;
  line-height: 1.6;
  margin-top: 6px;
}

.comment-item__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.comment-item__email {
  font-size: 12px;
  color: #9ca3af;
}

.comment-item__delete {
  font-size: 12px;
  color: #dc2626;
  background: none;
  border: none;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 4px;
  transition: background 0.15s;
}

.comment-item__delete:hover {
  background: #fef2f2;
}

.comment-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 0;
}

/* 移动端适配 */
@media (max-width: 1023px) {
  .photo-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
  }

  .page-actions {
    width: 100%;
  }

  .page-actions .btn {
    flex: 1;
    justify-content: center;
  }

  .photo-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .photo-card__image {
    height: 140px;
  }

  .photo-card__body {
    padding: 10px;
  }

  .upload-item {
    flex-direction: column;
  }

  .form-row {
    flex-direction: column;
    gap: 0;
  }
}

@media (max-width: 480px) {
  .photo-grid {
    grid-template-columns: 1fr;
  }

  .photo-card__image {
    height: 200px;
  }

  .page-actions {
    flex-direction: column;
  }

  .page-actions .btn {
    width: 100%;
  }
}
</style>
