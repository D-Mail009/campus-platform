<template>
  <div class="create-container">
    <div class="create-header">
      <h1>发布帖子</h1>
    </div>
    
    <div class="create-content">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="create-form">
        <el-form-item label="选择板块" prop="sectionId">
          <el-select v-model="form.sectionId" placeholder="请选择板块" style="width: 100%">
            <el-option label="学习交流" :value="1" />
            <el-option label="生活分享" :value="2" />
            <el-option label="情感树洞" :value="3" />
            <el-option label="兴趣爱好" :value="4" />
            <el-option label="求职招聘" :value="5" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入帖子标题" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="帖子内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入帖子内容"
            maxlength="5000"
          />
        </el-form-item>
        
        <el-form-item label="标签" prop="tags">
          <el-input v-model="form.tags" placeholder="请输入标签，多个标签用逗号分隔" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createPost } from '../api/forum'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  sectionId: null,
  title: '',
  content: '',
  tags: ''
})

const rules = {
  sectionId: [{ required: true, message: '请选择板块', trigger: 'change' }],
  title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入帖子内容', trigger: 'blur' }]
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await createPost(form.value)
        ElMessage.success('发布成功')
        router.push('/forum')
      } catch (err) {
        ElMessage.error('发布失败')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.create-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 30px 20px;
}

.create-header {
  margin-bottom: 30px;
}

.create-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #1d1d1f;
}

.create-form {
  background: #fff;
  padding: 30px;
  border-radius: 16px;
}
</style>
