<template>
  <div class="content-card">
    <div class="content-header">
      <h2>用户管理</h2>
      <div class="content-actions">
        <el-input 
          v-model="keyword" 
          placeholder="用户名/手机号" 
          style="width:240px; margin-right: 10px;"
          clearable
          @keyup.enter="loadUser"
        />
        <el-button @click="loadUser">查询</el-button>
        <el-button type="primary" @click="addUser">注册用户</el-button>
      </div>
    </div>
    <el-table :data="userList" border style="width:100%; margin-top: 20px;" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="username" label="用户名" min-width="120"/>
      <el-table-column prop="email" label="邮箱" min-width="150"/>
      <el-table-column prop="phone" label="手机号" min-width="130"/>
      <el-table-column prop="equipmentMac" label="设备MAC" min-width="180"/>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{row}">
          <el-button 
            link 
            @click="editUser(row)"
            type="primary"
          >
            修改
          </el-button>
          <el-button 
            link 
            @click="delUser(row.id)"
            type="danger"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 注册/修改用户弹窗 -->
    <el-dialog v-model="userDlg" :title="userDialogTitle" width="500px" center>
      <template #header>
        <div class="dialog-header">
          <span>{{ userDialogTitle }}</span>
        </div>
      </template>
      <el-form :model="uForm" :rules="userRules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="uForm.username" 
            placeholder="请输入用户名"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password" :required="isAdd">
          <el-input 
            v-model="uForm.password" 
            placeholder="请输入密码" 
            type="password"
            clearable
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="uForm.email" 
            placeholder="请输入邮箱"
            clearable
          />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="uForm.phone" 
            placeholder="请输入手机号"
            clearable
          />
        </el-form-item>
        <el-form-item label="设备MAC地址">
          <el-input 
            v-model="uForm.equipment_mac" 
            placeholder="请输入设备MAC地址（可选）"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDlg=false">取消</el-button>
        <el-button type="primary" @click="confirmUser" :loading="userLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { register as registerApi, getUserList as getUserListApi, deleteUser as deleteUserApi, updateUser as updateUserApi } from '../api/auth.js'

// 用户管理相关
const userList = ref([])
const userDlg = ref(false)
const loading = ref(false)
const isAdd = ref(true)
const userDialogTitle = ref('注册用户')
const currentUserId = ref(null)
const uForm = reactive({ username: '', password: '', email: '', phone: '', equipment_mac: '' })
const userLoading = ref(false)
const userFormRef = ref()
const keyword = ref('')

// 用户表单验证规则
const userRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: () => isAdd.value, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
})

const loadUser = async () => {
  try {
    loading.value = true
    const res = await getUserListApi({
      pageNum: 1,
      pageSize: 100, // 暂时不做分页，获取所有用户
      username: keyword.value,
      phone: keyword.value
    })
    
    if (res.data && res.data.records) {
      userList.value = res.data.records
      ElMessage.success('用户列表加载成功')
    } else {
      userList.value = []
      ElMessage.info('暂无用户数据')
    }
  } catch (error) {
    console.error('加载用户列表失败', error)
    ElMessage.error(error.message || '加载用户列表失败')
    userList.value = []
  } finally {
    loading.value = false
  }
}

const delUser = async (id) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${id} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteUserApi(id)
    ElMessage.success(`用户 ${id} 删除成功`)
    // 重新加载用户列表
    await loadUser()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败', error)
      ElMessage.error(error.message || '删除用户失败')
    }
  }
}

// 添加用户
const addUser = () => {
  isAdd.value = true
  userDialogTitle.value = '注册用户'
  currentUserId.value = null
  // 重置表单
  Object.assign(uForm, { username: '', password: '', email: '', phone: '', equipment_mac: '' })
  userDlg.value = true
}

// 编辑用户
const editUser = (user) => {
  isAdd.value = false
  userDialogTitle.value = '修改用户'
  currentUserId.value = user.id
  // 填充表单数据
  Object.assign(uForm, {
    username: user.username,
    password: '', // 密码为空，不修改
    email: user.email,
    phone: user.phone,
    equipment_mac: user.equipmentMac
  })
  userDlg.value = true
}

const confirmUser = async () => {
  try {
    await userFormRef.value.validate()
    userLoading.value = true
    
    const userData = {
      username: uForm.username,
      email: uForm.email,
      phone: uForm.phone,
      equipmentMac: uForm.equipment_mac || uForm.equipmentMac
    }
    
    if (isAdd.value) {
      // 注册新用户
      userData.password = uForm.password
      await registerApi(userData)
      ElMessage.success('用户注册成功')
    } else {
      // 修改用户信息
      if (uForm.password) {
        userData.password = uForm.password
      }
      userData.id = currentUserId.value
      await updateUserApi(userData)
      ElMessage.success('用户信息修改成功')
    }
    
    userDlg.value = false
    // 重新加载用户列表
    await loadUser()
    // 重置表单
    Object.assign(uForm, { username: '', password: '', email: '', phone: '', equipment_mac: '' })
  } catch (error) {
    console.error(isAdd.value ? '注册用户失败' : '修改用户失败', error)
    ElMessage.error(error.message || (isAdd.value ? '注册用户失败' : '修改用户失败'))
  } finally {
    userLoading.value = false
  }
}

// 初始加载
onMounted(() => {
  loadUser()
})
</script>

<style scoped>
/* 用户管理组件样式已在 MainLayout.vue 中定义 */
</style>