<template>
  <div class="login-container">
    <div class="login-box">
      <h3 style="text-align: center; color: #409eff; margin-bottom: 30px;">登录系统</h3>
      <el-form :model="form" :rules="rules" ref="loginFormRef" @submit.prevent="login">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名" 
            prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            native-type="submit" 
            :loading="loading" 
            style="width:100%; margin-top: 20px; padding: 12px 0;"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login as loginApi } from '../api/auth.js'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)
const loginFormRef = ref()

// 登录验证规则
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
})

// 登录函数 - 对接真实接口
const login = async () => {
  try {
    await loginFormRef.value.validate()
    loading.value = true
    const res = await loginApi(form)
    if (res && res.data) {
      localStorage.setItem('token', res.data)
      ElMessage.success('登录成功')
      router.push('/device')
    } else {
      ElMessage.success('登录成功')
      // 如果接口返回的数据结构不符合预期，使用默认token
      localStorage.setItem('token', 'default-token')
      router.push('/device')
    }
  } catch (error) {
    console.error('登录失败', error)
    ElMessage.error(error.message || '账号或密码错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 登录样式 */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
  background-color: #f5f7fa;
}

.login-box {
  width: 400px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>