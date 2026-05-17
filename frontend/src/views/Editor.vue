<template>
  <div class="editor-container">
    <div class="editor-header">
      <h1 class="editor-title">{{ isEdit ? '编辑文章' : '写文章' }}</h1>
      <div class="editor-actions">
        <span v-if="isEdit" class="save-status" :class="{ saving: isSaving }">
          {{ isSaving ? '保存中...' : (lastSaveTime ? `已保存 ${lastSaveTime}` : '') }}
        </span>
        <div class="status-selector">
          <el-radio-group v-model="form.status" size="small">
            <el-radio-button :value="1">发布</el-radio-button>
            <el-radio-button :value="0">存草稿</el-radio-button>
          </el-radio-group>
        </div>
        <button @click="handleSubmit" class="publish-btn">
          {{ form.status === 1 ? (isEdit ? '更新' : '发布') : '存草稿' }}
        </button>
        <router-link to="/admin/posts" class="back-link">
          返回列表
        </router-link>
      </div>
    </div>
    <div class="editor-content">
      <!-- 左侧：富文本编辑器 -->
      <div class="editor-left">
        <input
          v-model="form.title"
          type="text"
          class="title-input"
          placeholder="请输入文章标题"
          required
        />
        <div ref="editorRef" class="vditor-container"></div>
      </div>

      <!-- 右侧：表单区域 -->
      <div class="editor-right">
        <div class="form-panel">
          <div class="form-item">
            <label class="form-label">文章分类</label>
            <el-select
              v-model="form.categoryId"
              placeholder="请选择分类"
              class="w-full"
              clearable
            >
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </div>

          <div class="form-item">
            <label class="form-label">背景图</label>
            <div class="image-upload-container">
              <input
                type="file"
                accept="image/*"
                class="image-upload-input"
                @change="handleCoverImageUpload"
              />
              <div v-if="form.coverImage" class="image-preview">
                <img :src="form.coverImage" alt="背景图预览" />
                <button type="button" class="remove-image-btn" @click="form.coverImage = ''">
                  移除
                </button>
              </div>
              <div v-else class="image-upload-placeholder">
                点击上传背景图
              </div>
            </div>
          </div>

          <div class="form-item">
            <label class="form-label">文章标签</label>
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="请输入标签，按回车添加，或选择已有标签"
              class="w-full"
            >
              <el-option
                v-for="tag in allTags"
                :key="tag"
                :label="tag"
                :value="tag"
              />
            </el-select>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { usePostStore } from '@/stores/post'
import { ElMessage } from 'element-plus'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const postStore = usePostStore()
const editorRef = ref(null)
const vditor = ref(null)

const isEdit = ref(false)
const postId = ref(null)
const categories = ref([])
const allTags = ref([])
const isSaving = ref(false)
const lastSaveTime = ref('')
let autoSaveTimer = null

const form = ref({
  title: '',
  summary: '',
  coverImage: '',
  content: '',
  status: 1,
  tags: [],
  categoryId: null
})

async function fetchCategories() {
  try {
    const res = await request.get('/categories')
    categories.value = res.data || []
  } catch (err) {
    console.error('获取分类失败:', err)
  }
}

async function fetchTags() {
  try {
    const res = await request.get('/tags')
    allTags.value = (res.data || []).map(tag => tag.name)
  } catch (err) {
    console.error('获取标签失败:', err)
    allTags.value = []
  }
}

onMounted(async () => {
  await fetchCategories()
  await fetchTags()

  // 确保 editorRef 已经挂载
  if (!editorRef.value) {
    console.error('【Vditor】editorRef 未初始化')
    return
  }

  console.log('【Vditor】开始初始化，容器:', editorRef.value)

  try {
    console.log('【Vditor】开始初始化')
    vditor.value = new Vditor(editorRef.value, {
      mode: 'ir',
    height: 'calc(100vh - 280px)',
    cache: { enable: false },
    toolbarConfig: {
      pin: true
    },
    toolbar: [
      { name: 'emoji', tip: 'emoji' },
      { name: 'headings', tip: '标题' },
      { name: 'bold', tip: '粗体' },
      { name: 'italic', tip: '斜体' },
      { name: 'strike', tip: '删除线' },
      { name: 'link', tip: '链接' },
      { name: 'list', tip: '无序列表' },
      { name: 'ordered-list', tip: '有序列表' },
      { name: 'check', tip: '任务列表' },
      { name: 'outdent', tip: '减少缩进' },
      { name: 'indent', tip: '增加缩进' },
      { name: 'quote', tip: '引用' },
      { name: 'line', tip: '分割线' },
      { name: 'code', tip: '代码块' },
      { name: 'inline-code', tip: '行内代码' },
      { name: 'table', tip: '表格' },
      { name: 'upload', tip: '上传' },
      { name: 'record', tip: '录音' },
      { name: 'edit-mode', tip: '编辑模式' },
      { name: 'both', tip: '分屏模式' },
      { name: 'fullscreen', tip: '全屏' },
      { name: 'preview', tip: '预览' },
      { name: 'export', tip: '导出' }
    ],
    // 禁用 Vditor 内置上传，使用自定义粘贴处理
    upload: false,
    // 禁用预览功能
    preview: {
      markdown: {
        toc: false,
      },
      mode: 'editor',
      actions: [],
    },
    // 禁用图片相关功能
    image: {
      lazyLoad: false,
      isPreview: false,
      preview: false,
    },
    // 禁用链接预览
    link: {
      isPreview: false,
    },
    // 禁用 HTML 预览
    html: {
      preview: false,
    },
    after: () => {
      console.log('【Vditor】初始化完成')

      // 绑定自定义粘贴和拖拽处理
      bindCustomPasteHandler()

      // 移除 Vditor 的图片点击处理器，防止显示 base64
      removeVditorImageHandlers()

      const id = route.query.id
      if (id) {
        isEdit.value = true
        postId.value = parseInt(id, 10)
        loadPostData(postId.value)
        // 启动自动保存
        autoSaveTimer = setInterval(() => {
          if (isEdit.value && postId.value && vditor.value) {
            saveDraft()
          }
        }, 30000)
      }
    }
  })
} catch (error) {
  console.error('【Vditor】初始化失败:', error)
  alert('编辑器初始化失败: ' + error.message)
}
})

// 初始化时的辅助处理
function bindCustomPasteHandler() {
  if (!vditor.value) {
    console.warn('Vditor 实例不存在')
    return
  }

  // 在文档级别拦截粘贴事件，仅处理图片，文本粘贴交给 Vditor
  document.addEventListener('paste', async (event) => {
    const clipboardData = event.clipboardData || window.clipboardData
    if (!clipboardData) return

    // 检查剪贴板中是否有图片
    const items = clipboardData.items
    let hasImage = false
    for (let i = 0; i < items.length; i++) {
      if (items[i].type.indexOf('image') !== -1) {
        hasImage = true
        break
      }
    }

    if (!hasImage) return // 没有图片，让 Vditor 处理文本粘贴

    // 有图片，阻止 Vditor 处理
    event.preventDefault()
    event.stopPropagation()

    for (let i = 0; i < items.length; i++) {
      const item = items[i]
      if (item.type.indexOf('image') !== -1) {
        const file = item.getAsFile()
        if (file) {
          console.log('【粘贴】检测到图片，开始上传:', file.name || 'clipboard-image')
          try {
            const formData = new FormData()
            formData.append('file', file)
            const token = localStorage.getItem('token') || ''
            const res = await fetch('/api/admin/upload', {
              method: 'POST',
              headers: { 'Authorization': `Bearer ${token}` },
              body: formData
            })
            if (!res.ok) throw new Error(`HTTP ${res.status}`)
            const data = await res.json()
            const url = data.succMap?.[file.name] || Object.values(data.succMap || {})[0] || ''
            if (url) {
              console.log('【粘贴】上传成功:', url)
              vditor.value.insertValue(`![${file.name || 'image'}](${url})`)
            }
          } catch (err) {
            console.error('【粘贴】上传失败:', err)
            alert('图片上传失败: ' + err.message)
          }
          break
        }
      }
    }
  }, true) // 捕获阶段，优先于 Vditor

  // 拖拽上传处理
  const editableDiv = editorRef.value.querySelector('.vditor-ir') || editorRef.value.querySelector('[contenteditable="true"]')
  if (editableDiv) {
    editableDiv.addEventListener('dragover', (e) => { e.preventDefault(); e.dataTransfer.dropEffect = 'copy' })
    editableDiv.addEventListener('drop', async (e) => {
      e.preventDefault()
      const files = e.dataTransfer?.files
      if (!files) return
      for (const file of files) {
        if (!file.type.startsWith('image/')) continue
        console.log('【拖拽】检测到图片，开始上传:', file.name)
        try {
          const formData = new FormData()
          formData.append('file', file)
          const token = localStorage.getItem('token') || ''
          const res = await fetch('/api/admin/upload', {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${token}` },
            body: formData
          })
          if (!res.ok) throw new Error(`HTTP ${res.status}`)
          const data = await res.json()
          const url = data.succMap?.[file.name] || Object.values(data.succMap || {})[0] || ''
          if (url) {
            console.log('【拖拽】上传成功:', url)
            vditor.value.insertValue(`![${file.name}](${url})`)
          }
        } catch (err) {
          console.error('【拖拽】上传失败:', err)
          alert('图片上传失败: ' + err.message)
        }
        break
      }
    })
  }

  console.log('【Vditor】自定义粘贴/拖拽处理器已绑定')
}

// 初始化辅助：隐藏图片工具栏，阻止点击显示 URL
function removeVditorImageHandlers() {
  if (!editorRef.value) return

  // 隐藏图片工具栏弹窗
  const style = document.createElement('style')
  style.textContent = `
    .vditor-ir .vditor-image__drag,
    .vditor-ir .vditor-image__resize,
    .vditor-ir [data-type="image"] > .vditor-ir-toolbar,
    .vditor-ir img + .vditor-ir-ctrl {
      display: none !important;
    }
  `
  editorRef.value.appendChild(style)

  // 阻止图片点击显示 URL
  const editableDiv = editorRef.value.querySelector('.vditor-ir')
  if (editableDiv) {
    editableDiv.addEventListener('click', (e) => {
      if (e.target.tagName === 'IMG') {
        e.stopPropagation()
      }
    }, true)
  }
}

onUnmounted(() => {
  if (autoSaveTimer) {
    clearInterval(autoSaveTimer)
  }
  if (vditor.value) {
    vditor.value.destroy()
  }
})

async function saveDraft() {
  if (!isEdit.value || !postId.value || !vditor.value || isSaving.value) return
  isSaving.value = true
  try {
    const content = vditor.value.getValue()
    await request.post(`/posts/${postId.value}/draft`, { content })
    const now = new Date()
    lastSaveTime.value = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
  } catch (e) {
    console.error('自动保存失败:', e)
  } finally {
    isSaving.value = false
  }
}

async function loadPostData(id) {
  try {
    const res = await postStore.fetchPostById(id)
    if (!res.data) {
      console.error('文章数据为空')
      ElMessage.error('文章不存在')
      return
    }
    const post = res.data
    form.value.title = post.title || ''
    form.value.content = post.content || ''
    form.value.summary = post.summary || ''
    form.value.coverImage = post.coverImage || ''
    form.value.status = post.status || 1
    form.value.tags = post.tags || []
    form.value.categoryId = post.categoryId || null
    if (vditor.value) {
      vditor.value.setValue(post.content || '')
    }
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('文章加载失败')
  }
}

async function handleCoverImageUpload(event) {
  const file = event.target.files[0]
  if (!file) return

  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB')
    return
  }

  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await request.post('/admin/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': `Bearer ${localStorage.getItem('token') || ''}`
      }
    })
    form.value.coverImage = response.data
  } catch (error) {
    console.error('上传背景图失败:', error)
    ElMessage.error('上传背景图失败')
  }
}

async function handleSubmit() {
  try {
    form.value.content = vditor.value.getValue()

    if (isEdit.value && postId.value) {
      await postStore.updatePost(postId.value, form.value)
      alert('更新成功')
    } else {
      await postStore.createPost(form.value)
      alert('发布成功')
    }
    
    await fetchTags()
    router.push('/admin/posts')
  } catch (error) {
    alert('操作失败: ' + error.message)
  }
}
</script>

<style scoped>
/* 隐藏 base64 相关的弹窗和提示，但不影响正常编辑 */
:deep(.vditor-tip),
:deep(.vditor-panel) {
  display: none !important;
  visibility: hidden !important;
  opacity: 0 !important;
}

/* 确保图片可以正常显示、点击和删除 */
:deep(.vditor-ir img) {
  pointer-events: auto !important;
  display: inline-block !important;
  visibility: visible !important;
  opacity: 1 !important;
}

/* 允许图片被选中和删除 */
:deep(.vditor-ir img selected) {
  outline: 2px solid #409eff !important;
}

.editor-container {
  min-height: 100vh;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
}

.editor-header {
  background-color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
}

.editor-title {
  font-size: 20px;
  font-weight: bold;
  color: #333333;
  margin: 0;
}

.editor-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.save-status {
  font-size: 12px;
  color: #67c23a;
}

.save-status.saving {
  color: #e6a23c;
}

.publish-btn {
  background-color: #409eff;
  color: #ffffff;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: background-color 0.3s;
}

.publish-btn:hover {
  background-color: #66b1ff;
}

.back-link {
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.back-link:hover {
  color: #409eff;
}

.editor-content {
  flex: 1;
  display: flex;
  gap: 24px;
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

/* 左侧：编辑器区域 */
.editor-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.title-input {
  font-size: 24px;
  font-weight: bold;
  padding: 12px 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin-bottom: 20px;
  outline: none;
  background-color: #ffffff;
  color: #333333;
  width: 100%;
  box-sizing: border-box;
}

.title-input::placeholder {
  color: #909399;
  font-weight: normal;
}

/* 右侧：表单区域 */
.editor-right {
  width: 320px;
  flex-shrink: 0;
}

.form-panel {
  background-color: #ffffff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.form-item {
  margin-bottom: 20px;
}

.form-item:last-child {
  margin-bottom: 0;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.image-upload-container {
  position: relative;
  width: 100%;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  background-color: #fafafa;
  cursor: pointer;
  transition: all 0.3s;
}

.image-upload-container:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.image-upload-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
  z-index: 1;
}

.image-upload-placeholder {
  color: #909399;
  font-size: 14px;
}

.image-preview {
  position: relative;
  display: inline-block;
  max-width: 100%;
}

.image-preview img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
}

.remove-image-btn {
  position: absolute;
  top: -10px;
  right: -10px;
  background-color: #ff4d4f;
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  font-size: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.remove-image-btn:hover {
  background-color: #ff7875;
}

.vditor-container {
  flex: 1;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  background-color: #ffffff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

:deep(.el-select) {
  width: 100%;
}

:deep(.el-radio-button__inner) {
  background-color: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8);
}

:deep(.el-radio-button__orig-radio:checked + .el-radio-button__inner) {
  background-color: #409eff;
  border-color: #409eff;
  color: #ffffff;
}

:deep(.vditor-ir) {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  line-height: 1.6;
  font-size: 16px;
  color: #333333;
}

:deep(.vditor-ir h1),
:deep(.vditor-ir h2),
:deep(.vditor-ir h3),
:deep(.vditor-ir h4),
:deep(.vditor-ir h5),
:deep(.vditor-ir h6) {
  margin-top: 1.5em;
  margin-bottom: 0.8em;
  font-weight: 600;
  line-height: 1.4;
}

:deep(.vditor-ir p) {
  margin: 0 0 1em 0;
}

:deep(.vditor-ir code) {
  background-color: #f5f7fa;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 0.9em;
  color: #e96900;
}

:deep(.vditor-ir pre) {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 1em 0;
}

:deep(.vditor-ir pre code) {
  background-color: transparent;
  padding: 0;
  color: inherit;
}

:deep(.vditor-ir blockquote) {
  border-left: 4px solid #dfe2e5;
  padding-left: 16px;
  margin: 1em 0;
  color: #606266;
}

:deep(.vditor-ir ul),
:deep(.vditor-ir ol) {
  margin: 1em 0;
  padding-left: 2em;
}

:deep(.vditor-ir li) {
  margin: 0.5em 0;
}

:deep(.vditor-ir table) {
  border-collapse: collapse;
  margin: 1em 0;
  width: 100%;
}

:deep(.vditor-ir th),
:deep(.vditor-ir td) {
  border: 1px solid #e4e7ed;
  padding: 8px 12px;
  text-align: left;
}

:deep(.vditor-ir th) {
  background-color: #f5f7fa;
  font-weight: 600;
}

@media (max-width: 768px) {
  .editor-header {
    padding: 12px 16px;
  }

  .editor-content {
    flex-direction: column;
    padding: 16px;
  }

  .editor-left {
    width: 100%;
  }

  .editor-right {
    width: 100%;
  }

  .title-input {
    font-size: 20px;
  }

  .vditor-container {
    height: calc(100vh - 380px) !important;
  }
}

/* 确保编辑器内的图片可以被选中并调整大小 */
:deep(.vditor-ir img) {
  cursor: pointer; /* 鼠标移上去变成手型 */
  max-width: 100%;
  height: auto;
  /* 如果图片周围有奇怪的边框或阴影，可以在这里重置 */
  outline: none;
  box-shadow: none;
  display: inline-block;
}

/* 图片调整大小的手柄 */
:deep(.vditor-ir__node--selected) {
  position: relative;
}

:deep(.vditor-ir__node--selected::after) {
  content: '';
  position: absolute;
  bottom: 0;
  right: 0;
  width: 10px;
  height: 10px;
  background: #409eff;
  cursor: nwse-resize;
  border-radius: 2px;
}

/* 图片选中时的边框 */
:deep(.vditor-ir__node--active) {
  outline: 2px solid #409eff !important;
  outline-offset: 2px;
}

/* 确保图片可以拖拽调整大小 */
:deep(.vditor-ir img) {
  resize: both;
  overflow: auto;
  min-width: 50px;
  min-height: 50px;
  border: 2px solid transparent;
  transition: border-color 0.2s;
}

/* 图片悬停时显示调整边框 */
:deep(.vditor-ir img:hover) {
  border-color: #409eff;
}

/* 图片调整大小时的视觉反馈 */
:deep(.vditor-ir img:active) {
  border-color: #66b1ff;
}

/* 确保粘贴的图片正确显示 */
:deep(.vditor-ir p img) {
  display: inline-block;
  margin: 8px 0;
}

/* 图片工具栏提示 */
:deep(.vditor-image__img) {
  cursor: nwse-resize;
}

/* 修复 Vditor 选中图片时的样式 */
:deep(.vditor-ir__node--active) {
  outline: 2px solid #409eff !important; /* 选中时的蓝色边框 */
}

/* 确保 Vditor 工具栏 tooltip 正常显示 */
:deep(.vditor-tooltip) {
  display: block !important;
  opacity: 1 !important;
  visibility: visible !important;
  pointer-events: auto !important;
}

:deep(.vditor-toolbar button) {
  position: relative;
}

:deep(.vditor-toolbar button:hover) {
  cursor: pointer;
}
</style>
