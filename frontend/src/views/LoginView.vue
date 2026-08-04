<template>
  <div class="login-container">
    <div class="login-card">
      <div class="card-header">
      <h2 class="card-title">校园生活服务系统</h2>
      <p class="card-subtitle">登录你的账户</p>
    </div>

      <div class="form-wrapper">
        <div class="form-item">
          <label class="form-label">学号/工号</label>
          <input class="form-input"
            v-model="form.studentId"
            placeholder="请输入学号/工号"
            @keyup.enter="handleLogin"
          />
        </div>

        <div class="form-item">
          <label class="form-label">密码</label>
          <input class="form-input"
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            @keyup.enter="handleLogin"
          />
        </div>

        <div class="form-item">
          <button class="login-btn" @click="handleLogin" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </div>

        <div class="form-links">
          <router-link to="/register">创建新账户</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  studentId: '',
  password: ''
})

const loading = ref(false)

async function handleLogin() {
  if (!form.studentId || !form.password) {
    ElMessage.warning('请输入学号/工号和密码')
    return
  }

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功！')
    router.push('/')
  } catch (error) {
    console.error('Login error:', error)
    ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100vw;
  height: 100vh;
  background: #000;
}

.login-card {
  width: 400px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.card-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #f5f5f7;
}

.card-subtitle {
  margin: 10px 0 0;
  color: #a1a1a6;
  font-size: 15px;
}

.form-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  color: #a1a1a6;
  font-size: 13px;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  color: #f5f5f7;
  font-size: 15px;
  outline: none;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: #0071e3;
}

.login-btn {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  font-size: 16px;
  font-weight: 500;
  border: none;
  border-radius: 12px;
  background: #0071e3;
  color: #fff;
  cursor: pointer;
}

.form-links {
  display: flex;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #a1a1a6;
}

.form-links a {
  color: #0071e3;
  text-decoration: none;
}

.form-links a:hover {
  text-decoration: underline;
}
</style>
