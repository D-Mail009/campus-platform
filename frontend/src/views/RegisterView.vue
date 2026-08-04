<template>
  <div class="register-container">
    <div class="register-card">
      <div class="card-header">
        <h2 class="card-title">校园生活服务系统</h2>
        <p class="card-subtitle">创建你的账户</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleRegister"
      >
        <el-form-item label="学号/工号" prop="studentId">
          <el-input 
            v-model="form.studentId" 
            placeholder="系统自动生成" 
            size="large" 
            :disabled="true"
            :loading="loadingStudentId"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码（至少6位）" show-password size="large" />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password size="large" />
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" clearable size="large" />
        </el-form-item>

        <el-form-item label="院系/单位" prop="department">
          <el-input v-model="form.department" placeholder="请输入所属院系/单位" clearable size="large" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入手机号" clearable size="large" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱（用于密码重置）" clearable size="large" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" class="register-btn" size="large" @click="handleRegister">
            注册
          </el-button>
        </el-form-item>

        <div class="form-links">
          <router-link to="/login">已有账户？返回登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import * as authApi from '../api/auth'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const loadingStudentId = ref(false)

const form = reactive({
  studentId: '',
  password: '',
  confirmPassword: '',
  name: '',
  department: '',
  contact: '',
  email: ''
})

// 自动获取下一个学号
onMounted(async () => {
  loadingStudentId.value = true
  try {
    const res = await authApi.getNextStudentId()
    form.studentId = res.data
  } catch (error) {
    console.error('获取学号失败:', error)
    ElMessage.warning('获取学号失败，使用默认学号')
    form.studentId = '2026001'
  } finally {
    loadingStudentId.value = false
  }
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  studentId: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  department: [{ required: true, message: '请输入所属院系/单位', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.register({
      studentId: form.studentId,
      password: form.password,
      name: form.name,
      department: form.department,
      contact: form.contact,
      email: form.email
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (err) {
    // Error already handled by Axios interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100vw;
  min-height: 100vh;
  overflow-y: auto;
  background: #000;
  position: relative;
  padding: 40px 0;
}

.register-container::before {
  content: '';
  position: fixed;
  inset: 0;
  background:
    radial-gradient(ellipse at 20% 50%, rgba(0, 113, 227, 0.15) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 50%, rgba(175, 82, 222, 0.1) 0%, transparent 50%),
    radial-gradient(ellipse at 50% 100%, rgba(52, 199, 89, 0.08) 0%, transparent 40%);
  pointer-events: none;
}

.register-card {
  position: relative;
  width: 440px;
  padding: 44px 40px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: saturate(180%) blur(40px);
  -webkit-backdrop-filter: saturate(180%) blur(40px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.card-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #F5F5F7;
  letter-spacing: -0.02em;
}

.card-subtitle {
  margin: 10px 0 0;
  color: #A1A1A6;
  font-size: 15px;
}

.register-card :deep(.el-form-item__label) {
  color: #A1A1A6;
  font-size: 13px;
}

.register-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.12) inset !important;
  border-radius: 12px !important;
}

.register-card :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.2) inset !important;
}

.register-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(0, 113, 227, 0.6) inset !important;
}

.register-card :deep(.el-input__inner) {
  color: #F5F5F7;
}

.register-card :deep(.el-input__inner::placeholder) {
  color: #6E6E73;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px !important;
  background: #0071E3 !important;
  border-color: #0071E3 !important;
}

.register-btn:hover {
  background: #2997FF !important;
  border-color: #2997FF !important;
}

.form-links {
  text-align: center;
  font-size: 14px;
  margin-top: 4px;
}

.form-links a {
  color: #2997FF;
  text-decoration: none;
}

.form-links a:hover {
  color: #6CB6FF;
  text-decoration: underline;
}
</style>
