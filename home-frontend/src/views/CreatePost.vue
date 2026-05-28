<template>
  <div class="create-post-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑帖子' : '发布帖子' }}</h2>
    </div>
    
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
      <el-form-item label="板块" prop="sectionId">
        <el-select v-model="formData.sectionId" placeholder="请选择板块">
          <el-option 
            v-for="section in sections" 
            :key="section.id" 
            :label="section.sectionName" 
            :value="section.id" 
          />
        </el-select>
      </el-form-item>
      
      <el-form-item label="标题" prop="title">
        <el-input 
          v-model="formData.title" 
          placeholder="请输入帖子标题"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      
      <el-form-item label="内容" prop="content">
        <!-- 富文本编辑区域，直接显示文字 + 图片 -->
        <div
          ref="editorRef"
          class="rich-editor"
          contenteditable="true"
          @input="onEditorInput"
        ></div>

        <!-- 隐藏字段用于表单校验和提交 -->
        <el-input v-model="formData.content" type="hidden" style="display: none" />

        <div class="inline-actions">
          <el-upload
            multiple
            :http-request="handleInsertImages"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button type="primary" link>插入图片（多张）</el-button>
          </el-upload>
          <span class="upload-tip">图片将插入到当前光标位置，文字和图片一起排版。</span>
        </div>
      </el-form-item>

      <el-form-item label="摘要">
        <el-input
          v-model="formData.summary"
          type="textarea"
          placeholder="帖子摘要（选填，不填则自动截取内容前200字）"
          :rows="3"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '发布帖子' }}
        </el-button>
        <el-button @click="$router.go(-1)">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSectionList } from '../api/section'
import { createPost, updatePost, getPostDetail, uploadPostImage } from '../api/post'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const sections = ref([])
const formRef = ref(null)
const submitting = ref(false)
const editorRef = ref(null)

const formData = reactive({
  id: null,
  sectionId: null,
  title: '',
  content: '',
  summary: ''
})

const rules = {
  sectionId: [
    { required: true, message: '请选择板块', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度为5-100个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ]
}

// 加载板块列表
const loadSections = async () => {
  try {
    const { data } = await getSectionList(1)
    sections.value = data || []
  } catch (error) {
    console.error('加载板块失败:', error)
  }
}

// 加载帖子详情（编辑模式）
const loadPostDetail = async () => {
  if (!route.params.id) return
  try {
    const { data } = await getPostDetail(route.params.id)
    formData.id = data.id
    formData.sectionId = data.sectionId
    formData.title = data.title
    formData.content = data.content || ''

    // 将内容填充到富文本编辑区域
    await nextTick()
    if (editorRef.value) {
      editorRef.value.innerHTML = formData.content
    }

    // 摘要如果是系统自动截取的，编辑时不强制回显，避免用户误以为是自己手填的
    formData.summary = ''
  } catch (error) {
    console.error('加载帖子失败:', error)
    ElMessage.error('帖子不存在或无权编辑')
    router.go(-1)
  }
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePost({
        id: formData.id,
        sectionId: formData.sectionId,
        title: formData.title,
        content: formData.content,
        summary: formData.summary || undefined
      })
      ElMessage.success('修改成功')
      router.push(`/post/${formData.id}`)
    } else {
      const { data: postId } = await createPost({
        sectionId: formData.sectionId,
        title: formData.title,
        content: formData.content,
        summary: formData.summary || undefined
      })
      ElMessage.success('发布成功，等待审核')
      router.push(`/post/${postId}`)
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadSections()
  if (isEdit.value) {
    loadPostDetail()
  } else {
    // 新建帖子时确保编辑器为空
    nextTick(() => {
      if (editorRef.value) {
        editorRef.value.innerHTML = ''
      }
    })
  }
})

// 上传并在当前光标位置插入图片（富文本编辑器内联展示）
const handleInsertImages = async (option) => {
  const files = Array.isArray(option.file) ? option.file : [option.file]
  for (const file of files) {
    try {
      const { data } = await uploadPostImage(file)
      insertImageAtCursor(data)
      onEditorInput()
    } catch (error) {
      console.error('插入图片失败', error)
      ElMessage.error(error?.response?.data?.msg || '插入图片失败')
      // 不中断后续文件
    }
  }
}

// 编辑器输入同步到表单字段
const onEditorInput = () => {
  if (editorRef.value) {
    formData.content = editorRef.value.innerHTML
  }
}

// 在当前光标位置插入图片标签
const insertImageAtCursor = (url) => {
  if (!editorRef.value) return
  const imgHtml = `<img src="${url}" alt="图片" />`
  editorRef.value.focus()
  const selection = window.getSelection()
  if (!selection || selection.rangeCount === 0) {
    editorRef.value.innerHTML += imgHtml
    return
  }
  const range = selection.getRangeAt(0)
  range.deleteContents()
  const temp = document.createElement('div')
  temp.innerHTML = imgHtml
  const frag = document.createDocumentFragment()
  let node
  while ((node = temp.firstChild)) {
    frag.appendChild(node)
  }
  range.insertNode(frag)
  // 将光标移动到图片之后
  range.collapse(false)
  selection.removeAllRanges()
  selection.addRange(range)
}
</script>

<style scoped>
.create-post-page {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.page-header h2 {
  font-size: 20px;
  color: #333;
}

:deep(.el-select) {
  width: 300px;
}

:deep(.el-input),
:deep(.el-textarea) {
  max-width: 800px;
}
.upload-block {
  display: inline-block;
}

.cover-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}

.upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 6px;
}
.rich-editor {
  width: 100%;
  max-width: 800px;
  min-height: 260px;
  padding: 10px 12px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  font-size: 14px;
  line-height: 1.6;
  outline: none;
  white-space: pre-wrap;
}

.rich-editor:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 1px rgba(64, 158, 255, 0.2);
}

/* 编辑器中的图片约束尺寸，效果与详情页类似 */
:deep(.rich-editor img) {
  max-width: 100%;
  max-height: 320px;
  height: auto;
  display: block;
  margin: 8px 0;
  border-radius: 6px;
  object-fit: contain;
}
</style>
