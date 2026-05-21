<template>
  <div class="library-management">
    <el-card shadow="hover" class="main-card">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><Document /></el-icon>
          <span class="header-title">知识库管理</span>
        </div>
      </template>
      
      <!-- 功能切换标签 -->
      <el-tabs v-model="activeTab" type="card" class="mb-4 tabs-custom">
        <el-tab-pane v-for="tab in tabs" :key="tab.value" :label="tab.label" :name="tab.value">
          <!-- 支持库文件管理 -->
          <div v-if="activeTab === 'files'" class="file-management">
            <el-card shadow="hover" class="mb-4">
              <template #header>
                <div class="card-header">
                  <span>上传知识库文件</span>
                </div>
              </template>
              <div class="upload-section">
                <el-upload class="upload-demo" drag action="" :auto-upload="false" :on-change="handleFileSelect"
                  :multiple="true" :file-list="fileList" :limit="10" :disabled="uploading">
                  <el-icon class="el-icon--upload">
                    <UploadFilled />
                  </el-icon>
                  <div class="el-upload__text">
                    拖拽文件到此处，或 <em>点击上传</em>
                  </div>
                  <template #tip>
                    <div class="el-upload__tip text-muted">
                      支持上传文本文件，单个文件不超过10MB
                    </div>
                  </template>
                </el-upload>
                <div class="upload-actions mt-3">
                  <el-button type="primary" @click="uploadFiles" :disabled="!fileList.length || uploading"
                    :loading="uploading">
                    确认上传
                  </el-button>
                  <el-button @click="fileList = []" :disabled="!fileList.length || uploading">
                    清空
                  </el-button>
                </div>
              </div>
            </el-card>

            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>知识库文件列表</span>
                  <el-button type="info" size="small" @click="loadLibraryFiles" :loading="loadingFiles">
                    刷新
                  </el-button>
                </div>
              </template>
              <el-table :data="libraryFiles" style="width: 100%" v-loading="loadingFiles" element-loading-text="加载中..." fit>
                <el-table-column prop="filename" label="文件名" min-width="300" />
                <el-table-column prop="size" label="大小" width="120">
                  <template #default="scope">
                    {{ formatFileSize(scope.row.size) }}
                  </template>
                </el-table-column>
                <el-table-column prop="uploadTime" label="上传时间" min-width="200" />
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="scope">
                    <el-button type="primary" size="small" @click="viewFile(scope.row.filename)"
                      style="margin-right: 5px;">
                      查看
                    </el-button>
                    <el-button type="danger" size="small" @click="deleteFile(scope.row.filename)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div v-if="!loadingFiles && libraryFiles.length === 0" class="empty-state">
                <el-empty description="暂无文件" />
              </div>
            </el-card>
          </div>

          <!-- 支持库配置管理 -->
          <div v-else-if="activeTab === 'config'" class="config-management">
            <el-card shadow="hover" class="mb-4">
              <template #header>
                <div class="card-header">
                  <span>知识库配置</span>
                </div>
              </template>
              <el-form :model="libraryConfig" label-width="150px" @submit.prevent="saveConfig">
                <el-form-item label="知识库路径">
                  <el-input v-model="libraryConfig.path" placeholder="输入知识库路径" />
                </el-form-item>
                <el-form-item label="自动扫描间隔 (秒)">
                  <el-input-number v-model="libraryConfig.scanInterval" :min="10" :max="3600" :step="10" />
                </el-form-item>
                <el-form-item label="启用自动扫描">
                  <el-switch v-model="libraryConfig.autoScan" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit">保存配置</el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>配置状态</span>
                </div>
              </template>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="当前路径">
                  {{ currentConfig?.path || '未配置' }}
                </el-descriptions-item>
                <el-descriptions-item label="自动扫描">
                  <el-tag :type="currentConfig?.autoScan ? 'success' : 'info'">
                    {{ currentConfig?.autoScan ? '启用' : '禁用' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="扫描间隔">
                  {{ currentConfig?.scanInterval || 0 }} 秒
                </el-descriptions-item>
                <el-descriptions-item label="上次扫描">
                  {{ currentConfig?.lastScan || '从未' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </div>

          <!-- 支持库文档管理 -->
          <div v-else-if="activeTab === 'documents'" class="document-management">
            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>知识库文档列表</span>
                  <el-button type="info" size="small" @click="loadDocuments" :loading="loadingDocs">
                    刷新
                  </el-button>
                </div>
              </template>
              <el-table :data="documents" style="width: 100%" v-loading="loadingDocs" element-loading-text="加载中...">
                <el-table-column prop="name" label="文档名称" width="300" />
                <el-table-column prop="type" label="类型" width="100" />
                <el-table-column prop="size" label="大小" width="160">
                  <template #default="scope">
                    {{ formatFileSize(scope.row.size) }}
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="200">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 'loaded' ? 'success' : 'warning'">
                      {{ scope.row.status === 'loaded' ? '已加载' : '未加载' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="240" fixed="right">
                  <template #default="scope">
                    <el-button type="primary" size="small" @click="loadDocument(scope.row.id)"
                      :disabled="scope.row.status === 'loaded'">
                      加载
                    </el-button>
                    <el-button type="danger" size="small" @click="removeDocument(scope.row.id)">
                      移除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div v-if="!loadingDocs && documents.length === 0" class="empty-state">
                <el-empty description="暂无文档" />
              </div>
            </el-card>
          </div>

          <!-- 分类管理 -->
          <div v-else-if="activeTab === 'categories'" class="category-management">
            <el-card shadow="hover" class="mb-4">
              <template #header>
                <div class="card-header">
                  <span>分类管理</span>
                </div>
              </template>
              <el-form :model="newCategory" label-width="100px" @submit.prevent="addCategory">
                <el-form-item label="分类名称">
                  <el-input v-model="newCategory.name" placeholder="输入分类名称" />
                </el-form-item>
                <el-form-item label="分类描述">
                  <el-input v-model="newCategory.description" placeholder="输入分类描述" type="textarea" :rows="2" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit">添加分类</el-button>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card shadow="hover">
              <template #header>
                <div class="card-header">
                  <span>分类列表</span>
                </div>
              </template>
              <el-table :data="categories" style="width: 100%" v-loading="loadingCategories"
                element-loading-text="加载中...">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="分类名称" width="200" />
                <el-table-column prop="description" label="描述" />
                <el-table-column prop="createTime" label="创建时间" width="200" />
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="scope">
                    <el-button type="primary" size="small" @click="editCategory(scope.row)">
                      编辑
                    </el-button>
                    <el-button type="danger" size="small" @click="deleteCategory(scope.row.id)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div v-if="!loadingCategories && categories.length === 0" class="empty-state">
                <el-empty description="暂无分类" />
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- 文件内容查看对话框 -->
      <el-dialog
        v-model="viewDialogVisible"
        :title="`查看文件：${viewFileName}`"
        width="80%"
        height="80%"
        destroy-on-close
      >
        <div v-loading="loadingFileContent" style="min-height: 600px;">
          <el-scrollbar style="height: 600px;">
            <!-- Markdown文件 -->
            <div v-if="isMarkdownFile" class="markdown-content" v-html="parsedMarkdownContent"></div>
            <!-- 普通文本文件 -->
            <pre v-else style="white-space: pre-wrap; word-wrap: break-word; font-size: 16px;">{{ viewFileContent }}</pre>
          </el-scrollbar>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="viewDialogVisible = false">关闭</el-button>
          </span>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as libraryApi from '../api/library.js'
import { marked } from 'marked'

const activeTab = ref('files')
const tabs = [
  { label: '文件管理', value: 'files' },
  { label: '配置管理', value: 'config' },
  { label: '文档管理', value: 'documents' },
  { label: '分类管理', value: 'categories' }
]

// 文件管理相关
const fileList = ref([])
const uploading = ref(false)
const loadingFiles = ref(false)
const libraryFiles = ref([])

// 文件查看相关
const viewDialogVisible = ref(false)
const viewFileName = ref('')
const viewFileContent = ref('')
const loadingFileContent = ref(false)

// 计算属性：判断是否为Markdown文件
const isMarkdownFile = computed(() => {
  return viewFileName.value.toLowerCase().endsWith('.md')
})

// 计算属性：解析Markdown内容
const parsedMarkdownContent = computed(() => {
  if (isMarkdownFile.value) {
    try {
      return marked(viewFileContent.value)
    } catch (error) {
      console.error('Markdown解析失败:', error)
      return viewFileContent.value
    }
  }
  return viewFileContent.value
})

// 配置管理相关
const libraryConfig = ref({
  path: '',
  scanInterval: 300,
  autoScan: true
})
const currentConfig = ref(null)

// 文档管理相关
const loadingDocs = ref(false)
const documents = ref([])

// 分类管理相关
const loadingCategories = ref(false)
const categories = ref([])
const newCategory = ref({
  name: '',
  description: ''
})

// 处理文件选择
const handleFileSelect = (file, newFileList) => {
  // 过滤出有效文件
  const validFiles = newFileList.filter(f => f.raw)
  fileList.value = validFiles
}

// 上传文件
const uploadFiles = async () => {
  if (fileList.value.length === 0) return

  uploading.value = true
  try {
    for (const file of fileList.value) {
      const formData = new FormData()
      formData.append('file', file.raw)

      await libraryApi.uploadLibraryFile(formData)
    }

    // 上传成功后刷新文件列表
    await loadLibraryFiles()
    fileList.value = []
    ElMessage({
      message: '文件上传成功！',
      type: 'success'
    })
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage({
      message: '上传失败，请重试',
      type: 'error'
    })
  } finally {
    uploading.value = false
  }
}

// 加载支持库文件列表
const loadLibraryFiles = async () => {
  loadingFiles.value = true
  try {
    const response = await libraryApi.getLibraryFiles()
    libraryFiles.value = response.data || []
  } catch (error) {
    console.error('加载文件列表失败:', error)
    ElMessage({
      message: '加载文件列表失败',
      type: 'error'
    })
  } finally {
    loadingFiles.value = false
  }
}

// 查看文件内容
const viewFile = async (filename) => {
  viewFileName.value = filename
  viewFileContent.value = ''
  viewDialogVisible.value = true
  loadingFileContent.value = true

  try {
    // 这里需要根据实际后端API调整
    // 假设后端有获取文件内容的接口
    const response = await libraryApi.getLibraryFileContent(filename)
    if (response?.data) {
      viewFileContent.value = response.data
    } else {
      // 模拟文件内容
      viewFileContent.value = `文件 ${filename} 的内容...`
    }
  } catch (error) {
    console.error('获取文件内容失败:', error)
    viewFileContent.value = '无法加载文件内容'
  } finally {
    loadingFileContent.value = false
  }
}

// 删除文件
const deleteFile = async (filename) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除文件 ${filename} 吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await libraryApi.deleteLibraryFile(filename)
    await loadLibraryFiles()
    ElMessage({
      message: '文件删除成功！',
      type: 'success'
    })
  } catch (error) {
    if (error !== 'cancel' && !error.canceled) {
      console.error('删除失败:', error)
      ElMessage({
        message: '删除失败，请重试',
        type: 'error'
      })
    }
  }
}

// 保存配置
const saveConfig = async () => {
  try {
    await libraryApi.updateLibrary(libraryConfig.value)
    await loadCurrentConfig()
    ElMessage({
      message: '配置保存成功！',
      type: 'success'
    })
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage({
      message: '保存失败，请重试',
      type: 'error'
    })
  }
}

// 加载当前配置
const loadCurrentConfig = async () => {
  try {
    const response = await libraryApi.getLibraryList()
    currentConfig.value = response.data?.[0] || null
    if (currentConfig.value) {
      libraryConfig.value = {
        path: currentConfig.value.path || '',
        scanInterval: currentConfig.value.scanInterval || 300,
        autoScan: currentConfig.value.autoScan !== false
      }
    }
  } catch (error) {
    console.error('加载配置失败:', error)
    ElMessage({
      message: '加载配置失败',
      type: 'error'
    })
  }
}

// 加载文档
const loadDocument = async (id) => {
  try {
    await libraryApi.updateLibrary({ id, status: 'loaded' })
    await loadDocuments()
    ElMessage({
      message: '文档加载成功！',
      type: 'success'
    })
  } catch (error) {
    console.error('加载文档失败:', error)
    ElMessage({
      message: '加载失败，请重试',
      type: 'error'
    })
  }
}

// 移除文档
const removeDocument = async (id) => {
  try {
    await ElMessageBox.confirm(
      '确定要移除此文档吗？',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await libraryApi.deleteLibrary(id)
    await loadDocuments()
    ElMessage({
      message: '文档移除成功！',
      type: 'success'
    })
  } catch (error) {
    if (error !== 'cancel' && !error.canceled) {
      console.error('移除文档失败:', error)
      ElMessage({
        message: '移除失败，请重试',
        type: 'error'
      })
    }
  }
}

// 加载文档列表
const loadDocuments = async () => {
  loadingDocs.value = true
  try {
    const response = await libraryApi.getLibraryList()
    documents.value = response.data || []
  } catch (error) {
    console.error('加载文档列表失败:', error)
    ElMessage({
      message: '加载文档列表失败',
      type: 'error'
    })
  } finally {
    loadingDocs.value = false
  }
}

// 加载分类列表
const loadCategories = async () => {
  loadingCategories.value = true
  try {
    // 这里需要根据实际后端接口调整
    const response = await libraryApi.getLibraryList()
    categories.value = response.data || []
  } catch (error) {
    console.error('加载分类列表失败:', error)
    ElMessage({
      message: '加载分类列表失败',
      type: 'error'
    })
  } finally {
    loadingCategories.value = false
  }
}

// 添加分类
const addCategory = async () => {
  try {
    await libraryApi.addLibrary(newCategory.value)
    await loadCategories()
    newCategory.value = {
      name: '',
      description: ''
    }
    ElMessage({
      message: '分类添加成功！',
      type: 'success'
    })
  } catch (error) {
    console.error('添加分类失败:', error)
    ElMessage({
      message: '添加失败，请重试',
      type: 'error'
    })
  }
}

// 编辑分类
const editCategory = (category) => {
  // 这里可以实现编辑功能，打开对话框等
  ElMessage({
    message: '编辑功能开发中',
    type: 'info'
  })
}

// 删除分类
const deleteCategory = async (id) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除此分类吗？',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await libraryApi.deleteLibrary(id)
    await loadCategories()
    ElMessage({
      message: '分类删除成功！',
      type: 'success'
    })
  } catch (error) {
    if (error !== 'cancel' && !error.canceled) {
      console.error('删除分类失败:', error)
      ElMessage({
        message: '删除失败，请重试',
        type: 'error'
      })
    }
  }
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 页面加载时初始化数据
onMounted(async () => {
  await loadLibraryFiles()
  await loadCurrentConfig()
  await loadDocuments()
  await loadCategories()
})
</script>

<style scoped>
.library-management {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 80vh;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.upload-actions {
  display: flex;
  gap: 10px;
}

.empty-state {
  padding: 40px 0;
}

/* 主容器样式 */
.library-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 主卡片样式 */
.main-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.header-icon {
  font-size: 24px;
  color: #409eff;
  margin-right: 12px;
}

.header-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

/* 标签样式 */
.tabs-custom {
  margin-bottom: 24px;
}

.tabs-custom .el-tabs__header {
  margin-bottom: 20px;
}

.tabs-custom .el-tabs__tab {
  font-size: 14px;
  padding: 12px 20px;
  border-radius: 8px 8px 0 0;
  transition: all 0.3s;
}

.tabs-custom .el-tabs__tab:hover {
  color: #409eff;
}

.tabs-custom .el-tabs__tab.is-active {
  color: #409eff;
  font-weight: 500;
}

.tabs-custom .el-tabs__active-bar {
  height: 3px;
  background-color: #409eff;
  border-radius: 3px;
}

/* 卡片样式 */
.file-management .el-card,
.config-management .el-card,
.document-management .el-card,
.category-management .el-card {
  border-radius: 10px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.file-management .el-card:hover,
.config-management .el-card:hover,
.document-management .el-card:hover,
.category-management .el-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

/* 上传区域样式 */
.upload-section {
  padding: 30px;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 24px;
}

.upload-demo {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  padding: 40px 20px;
  transition: all 0.3s;
}

.upload-demo:hover {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.upload-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  justify-content: flex-start;
}

/* 表格样式 */
.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th {
  background-color: #f8f9fa;
  font-weight: 500;
  color: #333;
}

.el-table tr:hover > td {
  background-color: #f5f7fa;
}

/* 按钮样式 */
.el-button {
  border-radius: 6px;
  transition: all 0.3s;
}

.el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 表单样式 */
.el-form {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-form-item__label {
  font-weight: 500;
  color: #333;
}

/* 状态样式 */
.config-status {
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.status-item {
  padding: 12px;
  background-color: #fff;
  border-radius: 6px;
  margin-bottom: 12px;
  border-left: 4px solid #409eff;
}

/* 空状态样式 */
.empty-state {
  padding: 60px 20px;
  text-align: center;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-top: 20px;
}

.empty-state .el-empty__description {
  color: #666;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .library-management {
    padding: 10px;
  }
  
  .card-header {
    padding: 12px 16px;
  }
  
  .header-title {
    font-size: 16px;
  }
  
  .upload-section {
    padding: 20px;
  }
  
  .upload-actions {
    flex-direction: column;
  }
  
  .tabs-custom .el-tabs__tab {
    padding: 10px 16px;
    font-size: 13px;
  }
  
  .file-management .el-card,
  .config-management .el-card,
  .document-management .el-card,
  .category-management .el-card {
    margin-bottom: 16px;
  }
}

/* Markdown内容样式 */
.markdown-content {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  line-height: 1.6;
  color: #333;
  font-size: 16px;
}

.markdown-content h1,
.markdown-content h2,
.markdown-content h3,
.markdown-content h4,
.markdown-content h5,
.markdown-content h6 {
  margin-top: 20px;
  margin-bottom: 10px;
  font-weight: 600;
  line-height: 1.25;
}

.markdown-content h1 {
  font-size: 24px;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-content h2 {
  font-size: 20px;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-content h3 {
  font-size: 18px;
}

.markdown-content h4 {
  font-size: 16px;
}

.markdown-content h5 {
  font-size: 14px;
}

.markdown-content h6 {
  font-size: 12px;
  color: #6a737d;
}

.markdown-content p {
  margin-top: 0;
  margin-bottom: 16px;
}

.markdown-content ul,
.markdown-content ol {
  margin-top: 0;
  margin-bottom: 16px;
  padding-left: 2em;
}

.markdown-content li {
  margin-top: 0.25em;
}

.markdown-content code {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 0.9em;
  padding: 0.2em 0.4em;
  margin: 0;
  background-color: rgba(27, 31, 35, 0.05);
  border-radius: 3px;
}

.markdown-content pre {
  margin-top: 0;
  margin-bottom: 16px;
  padding: 16px;
  overflow: auto;
  font-size: 0.9em;
  line-height: 1.45;
  background-color: #f6f8fa;
  border-radius: 3px;
}

.markdown-content pre code {
  display: inline;
  padding: 0;
  margin: 0;
  overflow: visible;
  line-height: inherit;
  word-wrap: normal;
  background-color: transparent;
  border: 0;
}

.markdown-content blockquote {
  padding: 0 1em;
  color: #6a737d;
  border-left: 4px solid #dfe2e5;
  margin: 0 0 16px 0;
}

.markdown-content blockquote p {
  margin-bottom: 0;
}

.markdown-content a {
  color: #0366d6;
  text-decoration: none;
}

.markdown-content a:hover {
  text-decoration: underline;
}

.markdown-content img {
  max-width: 100%;
  box-sizing: content-box;
  background-color: #fff;
}

.markdown-content table {
  border-spacing: 0;
  border-collapse: collapse;
  margin-bottom: 16px;
  width: 100%;
  overflow: auto;
  display: block;
}

.markdown-content table th,
.markdown-content table td {
  padding: 6px 13px;
  border: 1px solid #dfe2e5;
}

.markdown-content table tr {
  background-color: #fff;
  border-top: 1px solid #c6cbd1;
}

.markdown-content table tr:nth-child(2n) {
  background-color: #f6f8fa;
}
</style>
