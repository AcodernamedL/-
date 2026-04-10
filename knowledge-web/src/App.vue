<template>
  <div class="industrial-container">
    
    <transition name="fade" mode="out-in">
      <div class="login-wrapper" v-if="!isLoggedIn">
        <el-card class="login-card" shadow="always">
          <div class="login-header">
            <el-icon class="logo-icon-large"><Setting /></el-icon>
            <h2>工业知识检索中台</h2>
            <p>生产环境授权系统</p>
          </div>
          
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="工号 / 账号 (默认: admin)" :prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="授权密匙 (默认: 123456)" :prefix-icon="Lock" size="large" show-password @keyup.enter="handleLogin" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" size="large" :loading="loginLoading" @click="handleLogin">
                接入系统
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="workspace-wrapper" v-else>
        <header class="header">
          <div class="logo-area">
            <el-icon class="logo-icon"><Setting /></el-icon>
            <h1>工业知识检索中台</h1>
            <el-button type="danger" plain size="small" style="margin-left: 20px" @click="handleLogout">退出登录</el-button>
          </div>
          <p class="subtitle">基于模块化微服务的企业级知识资产库</p>
        </header>

        <main class="main-content">
          <div class="search-wrapper">
            <el-input v-model="keyword" placeholder="请输入检索关键字..." class="input-with-select" size="large" @keyup.enter="doSearch" clearable>
              <template #prepend>
                <el-select v-model="searchType" placeholder="检索条件" style="width: 140px" size="large">
                  <el-option label="按知识标题" value="title" />
                  <el-option label="按分类/标签" value="metadata" />
                </el-select>
              </template>
              <template #append>
                <el-button :icon="Search" @click="doSearch" type="primary" :loading="loading">全库检索</el-button>
              </template>
            </el-input>
          </div>

          <div class="action-bar">
            <el-button type="success" :icon="Plus" @click="openAddDrawer" size="large">📥 录入新知识</el-button>
          </div>

          <div class="result-area">
            <el-skeleton :rows="5" animated v-if="loading" class="skeleton-box" />
            <transition-group name="list" tag="div" v-else-if="results.length > 0">
              <el-card shadow="hover" v-for="doc in results" :key="doc.id" class="doc-card">
                <template #header>
                  <div class="card-header">
                    <span class="doc-title">{{ doc.title }}</span>
                    <el-tag effect="dark" type="success" size="small">{{ doc.category }}</el-tag>
                  </div>
                </template>
                <div class="doc-content">{{ doc.content }}</div>
                <div class="doc-footer">
                  <div class="tags-area">
                    <span class="footer-label">关联标签：</span>
                    <el-tag v-for="(tag, index) in doc.tags?.split(',')" :key="index" size="small" type="info" class="meta-tag">{{ tag.trim() }}</el-tag>
                  </div>
                  <div class="action-area">
                    <el-button type="primary" link :icon="Edit" @click="openEditDrawer(doc)">编辑</el-button>
                    <el-button type="danger" link :icon="Delete" @click="handleDelete(doc.id)">删除</el-button>
                  </div>
                </div>
              </el-card>
            </transition-group>
            <el-empty v-else-if="hasSearched && !loading" description="未检索到相关工业知识" :image-size="150" />
          </div>
        </main>

        <el-drawer v-model="drawerVisible" :title="isEditMode ? '修改工业知识' : '知识资产入库'" direction="rtl" size="45%" :before-close="handleCloseDrawer">
          <div class="drawer-content">
            <el-tabs v-model="activeInputTab" class="input-tabs">
              
              <el-tab-pane label="✍️ 手工录入片段" name="manual">
                <el-form :model="formData" :rules="rules" ref="formRef" label-position="top">
                  <el-form-item label="知识标题 (Title)" prop="title"><el-input v-model="formData.title" size="large"/></el-form-item>
                  <el-row :gutter="20">
                    <el-col :span="12"><el-form-item label="所属分类 (Category)" prop="category"><el-select v-model="formData.category" style="width: 100%" size="large" allow-create filterable><el-option label="设备维护" value="设备维护" /><el-option label="质量检测" value="质量检测" /><el-option label="操作规程" value="操作规程" /><el-option label="故障排查" value="故障排查" /></el-select></el-form-item></el-col>
                    <el-col :span="12"><el-form-item label="关联标签 (Tags)" prop="tags"><el-input v-model="formData.tags" size="large"/></el-form-item></el-col>
                  </el-row>
                  <el-form-item label="详细内容 (Content)" prop="content"><el-input v-model="formData.content" type="textarea" :rows="8"/></el-form-item>
                </el-form>
                <div style="text-align: right; margin-top: 20px;">
                  <el-button @click="drawerVisible = false">取消</el-button>
                  <el-button type="primary" :loading="submitLoading" @click="submitKnowledge">{{ isEditMode ? '确认修改' : '确认存入' }}</el-button>
                </div>
              </el-tab-pane>

              <el-tab-pane label="📄 文档智能解析 (TXT)" name="upload" :disabled="isEditMode">
                <el-form :model="uploadData" label-position="top" ref="uploadFormRef">
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="统一分类 (Category)" required>
                        <el-select v-model="uploadData.category" style="width: 100%" size="large" allow-create filterable>
                          <el-option label="设备维护" value="设备维护" />
                          <el-option label="质量检测" value="质量检测" />
                          <el-option label="操作规程" value="操作规程" />
                          <el-option label="故障排查" value="故障排查" />
                        </el-select>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="统一标签 (Tags)">
                        <el-input v-model="uploadData.tags" placeholder="多标签用逗号分隔" size="large"/>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  
                  <el-form-item label="选择工业文档" required>
                    <el-upload
                      class="upload-area"
                      drag
                      action="#"
                      :auto-upload="false"
                      :on-change="handleFileChange"
                      :on-remove="handleFileRemove"
                      :limit="1"
                      accept=".txt"
                      ref="uploadRef"
                    >
                      <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                      <div class="el-upload__text">
                        将 .txt 文件拖到此处，或 <em>点击选择文件</em>
                      </div>
                      <template #tip>
                        <div class="el-upload__tip">
                          系统将自动读取 TXT 文件，并按段落切片入库 (Chunking)
                        </div>
                      </template>
                    </el-upload>
                  </el-form-item>
                </el-form>
                <div style="text-align: right; margin-top: 20px;">
                  <el-button @click="drawerVisible = false">取消</el-button>
                  <el-button type="success" :loading="uploadLoading" @click="submitUpload">🚀 开始解析并入库</el-button>
                </div>
              </el-tab-pane>

            </el-tabs>
          </div>
        </el-drawer>

      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
// 引入了 UploadFilled 图标
import { Search, Setting, Plus, Edit, Delete, User, Lock, UploadFilled } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
// 确保引入了所有的 API，包含新增的 uploadKnowledge
import { loginApi, searchByTitle, searchByMetadata, addKnowledge, updateKnowledge, deleteKnowledge, uploadKnowledge } from './api/knowledge';

// --- 登录相关状态 ---
const isLoggedIn = ref(false);
const loginLoading = ref(false);
const loginFormRef = ref(null);
const loginForm = reactive({ username: '', password: '' });
const loginRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密匙', trigger: 'blur' }]
};

onMounted(() => {
  if (localStorage.getItem('industrial_token')) {
    isLoggedIn.value = true;
  }
});

const handleLogin = async () => {
  if (!loginFormRef.value) return;
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true;
      try {
        const res = await loginApi(loginForm);
        const token = res.data?.token || res.data || "fake-token-888"; 
        localStorage.setItem('industrial_token', token);
        ElMessage.success('授权成功，欢迎进入系统');
        isLoggedIn.value = true;
      } catch (error) {
        ElMessage.error('授权失败，账号或密码错误（或服务未启动）');
      } finally {
        loginLoading.value = false;
      }
    }
  });
};

const handleLogout = () => {
  localStorage.removeItem('industrial_token');
  isLoggedIn.value = false;
  loginForm.username = '';
  loginForm.password = '';
};

// --- 工作台原有逻辑 ---
const searchType = ref('title');
const keyword = ref('');
const results = ref([]);
const loading = ref(false);
const hasSearched = ref(false);
const drawerVisible = ref(false);
const submitLoading = ref(false);
const formRef = ref(null);
const isEditMode = ref(false);

const formData = reactive({ id: null, title: '', category: '', tags: '', content: '' });
const rules = { title: [{ required: true, message: '必填', trigger: 'blur' }], category: [{ required: true, message: '必填', trigger: 'change' }], content: [{ required: true, message: '必填', trigger: 'blur' }] };

const doSearch = async () => {
  if (!keyword.value.trim()) return ElMessage.warning('请输入搜索关键字');
  loading.value = true; hasSearched.value = false; results.value = [];
  try {
    let res = searchType.value === 'title' ? await searchByTitle(keyword.value) : await searchByMetadata(keyword.value);
    results.value = res.data; hasSearched.value = true;
  } catch (error) { ElMessage.error('微服务连接失败或未授权'); } finally { loading.value = false; }
};

// --- 文件智能解析与上传逻辑 ---
const activeInputTab = ref('manual'); 
const uploadLoading = ref(false);
const selectedFile = ref(null);
const uploadRef = ref(null); // 上传组件的引用
const uploadData = reactive({ category: '', tags: '' });

const handleFileChange = (file) => {
  selectedFile.value = file.raw;
};

const handleFileRemove = () => {
  selectedFile.value = null;
};

const submitUpload = async () => {
  if (!uploadData.category) return ElMessage.warning('请选择文档的所属分类');
  if (!selectedFile.value) return ElMessage.warning('请先选择或拖拽一个 TXT 文件');

  uploadLoading.value = true;
  
  // 使用 FormData 组装文件流和参数
  const formDataObj = new FormData();
  formDataObj.append('file', selectedFile.value);
  formDataObj.append('category', uploadData.category);
  if (uploadData.tags) {
    formDataObj.append('tags', uploadData.tags);
  }

  try {
    const res = await uploadKnowledge(formDataObj);
    ElMessage.success(`🎉 ${res.data || '文件解析入库成功'}`);
    drawerVisible.value = false;
    
    // 清理现场
    selectedFile.value = null;
    uploadData.category = '';
    uploadData.tags = '';
    if(uploadRef.value) uploadRef.value.clearFiles();
    
    // 可选：触发全库检索查看新数据
    keyword.value = uploadData.category || '维护';
    searchType.value = 'metadata';
    await doSearch(); 
  } catch (error) {
    console.error(error);
    ElMessage.error('解析失败，请检查后端切块接口配置');
  } finally {
    uploadLoading.value = false;
  }
};

// --- 抽屉管理 ---
const openAddDrawer = () => { 
  isEditMode.value = false; 
  activeInputTab.value = 'manual'; // 打开时默认回到手工录入
  Object.assign(formData, { id: null, title: '', category: '', tags: '', content: '' }); 
  drawerVisible.value = true; 
};

const openEditDrawer = (doc) => { 
  isEditMode.value = true; 
  activeInputTab.value = 'manual'; // 编辑模式强制手工修改
  Object.assign(formData, doc); 
  drawerVisible.value = true; 
};

const submitKnowledge = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        isEditMode.value ? await updateKnowledge(formData) : await addKnowledge(formData);
        ElMessage.success(isEditMode.value ? '✏️ 修改成功' : '🎉 存入成功');
        drawerVisible.value = false; await doSearch();
      } catch (error) { ElMessage.error('操作失败'); } finally { submitLoading.value = false; }
    }
  });
};

const handleDelete = (id) => {
  ElMessageBox.confirm('数据将永久删除，继续？', '⚠️ 警告', { type: 'warning' }).then(async () => {
    try { await deleteKnowledge(id); ElMessage.success('🗑️ 删除成功'); await doSearch(); } catch (error) { ElMessage.error('删除失败'); }
  }).catch(() => {});
};

const handleCloseDrawer = (done) => {
  if (formData.title || formData.content || selectedFile.value) {
    ElMessageBox.confirm('放弃当前更改或未上传的文件？').then(() => { 
      formRef.value?.resetFields(); 
      selectedFile.value = null;
      if(uploadRef.value) uploadRef.value.clearFiles();
      done(); 
    }).catch(() => {});
  } else { done(); }
};
</script>

<style scoped>
/* 融合了登录页面的高级工业风样式 */
.industrial-container { min-height: 100vh; background-color: #f0f2f5; font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', sans-serif; display: flex; justify-content: center; align-items: center;}
.workspace-wrapper { width: 100%; padding: 40px 20px; align-self: flex-start; }

/* 登录界面样式 */
.login-wrapper { width: 400px; }
.login-card { border-radius: 8px; border-top: 4px solid #1890ff; padding: 20px; }
.login-header { text-align: center; margin-bottom: 30px; }
.logo-icon-large { font-size: 48px; color: #1890ff; margin-bottom: 10px; }
.login-header h2 { margin: 0; color: #001529; letter-spacing: 1px; }
.login-header p { margin: 5px 0 0; color: #8c8c8c; font-size: 14px; }
.login-btn { width: 100%; letter-spacing: 2px; font-weight: bold; }

/* 动画过渡 */
.fade-enter-active, .fade-leave-active { transition: opacity 0.5s ease, transform 0.5s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; transform: translateY(10px); }

/* 原有基础样式精简版 */
.header { text-align: center; margin-bottom: 40px; }
.logo-area { display: flex; align-items: center; justify-content: center; gap: 15px; color: #001529; }
.logo-icon { font-size: 36px; color: #1890ff; }
.header h1 { font-size: 32px; margin: 0; letter-spacing: 2px; }
.subtitle { color: #5c6b77; font-size: 16px; margin-top: 10px; }
.main-content { max-width: 900px; margin: 0 auto; }
.search-wrapper { margin-bottom: 20px; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05); }
.action-bar { text-align: right; margin-bottom: 20px; }
:deep(.el-input-group__prepend) { background-color: #fafafa; border-right: 0; }
:deep(.el-input-group__append) { background-color: #1890ff; color: white; border: 1px solid #1890ff; }
.result-area { min-height: 300px; }
.skeleton-box { background: white; padding: 30px; border-radius: 8px; }
.doc-card { margin-bottom: 15px; border-radius: 6px; border: 1px solid #e8e8e8; transition: all 0.3s; }
.doc-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15) !important; border-color: #91d5ff; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.doc-title { font-size: 18px; font-weight: 600; }
.doc-content { color: #595959; font-size: 14px; line-height: 1.8; margin-bottom: 15px; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.doc-footer { border-top: 1px dashed #e8e8e8; padding-top: 12px; display: flex; justify-content: space-between; align-items: center; }
.tags-area { display: flex; gap: 8px; align-items: center;}
.action-area { display: flex; gap: 10px; }
.footer-label { font-size: 13px; color: #8c8c8c; }

/* 拖拽上传区域额外样式 */
.upload-area { margin-top: 10px; }
:deep(.el-upload-dragger) { padding: 30px 10px; background-color: #fafafa; }
:deep(.el-upload-dragger:hover) { background-color: #f0f7ff; }
</style>