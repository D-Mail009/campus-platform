<template>
  <div class="publish-container">
    <div class="publish-header">
      <h1>发布二手物品</h1>
    </div>
    
    <div class="publish-content">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="publish-form">
        <el-form-item label="物品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入物品标题" maxlength="50" />
        </el-form-item>
        
        <el-form-item label="物品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述物品情况"
            maxlength="500"
          />
        </el-form-item>
        
        <el-form-item label="图片">
          <ImageUploader ref="imageUploaderRef" @update:files="handleFilesUpdate" />
        </el-form-item>
        
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="请输入价格" style="width: 100%" />
        </el-form-item>
        
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0" :precision="2" placeholder="请输入原价（可选）" style="width: 100%" />
        </el-form-item>
        
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="电子产品" value="电子产品" />
            <el-option label="书籍资料" value="书籍资料" />
            <el-option label="生活用品" value="生活用品" />
            <el-option label="运动器材" value="运动器材" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="成色" prop="condition">
          <el-select v-model="form.condition" placeholder="请选择成色" style="width: 100%">
            <el-option label="全新" value="全新" />
            <el-option label="几乎全新" value="几乎全新" />
            <el-option label="轻微使用" value="轻微使用" />
            <el-option label="明显使用" value="明显使用" />
            <el-option label="较旧" value="较旧" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="交易方式" prop="tradeMode">
          <el-select v-model="form.tradeMode" placeholder="请选择交易方式" style="width: 100%">
            <el-option label="面交" value="面交" />
            <el-option label="邮寄" value="邮寄" />
            <el-option label="均可" value="均可" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="交易地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入交易地点" />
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
import ImageUploader from '../components/ImageUploader.vue'
import { createSecondHand, publishSecondHand, uploadSecondHandImages } from '../api/secondHand'

const router = useRouter()
const formRef = ref(null)
const imageUploaderRef = ref(null)
const submitting = ref(false)
const selectedFiles = ref([])

const form = ref({
  title: '',
  description: '',
  price: null,
  originalPrice: null,
  category: '',
  condition: '',
  tradeMode: '',
  location: ''
})

const rules = {
  title: [{ required: true, message: '请输入物品标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入物品描述', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  tradeMode: [{ required: true, message: '请选择交易方式', trigger: 'change' }],
  location: [{ required: true, message: '请输入交易地点', trigger: 'blur' }]
}

function handleFilesUpdate(files) {
  selectedFiles.value = files
}

async function handleSubmit() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 第一步：创建二手物品
        const createRes = await createSecondHand(form.value)
        const itemId = createRes.data
        
        // 第二步：如果有图片，上传图片（同步等待上传完成）
        if (selectedFiles.value.length > 0 && itemId) {
          try {
            await uploadSecondHandImages(itemId, selectedFiles.value)
            console.log('图片上传成功')
          } catch (imgErr) {
            console.error('图片上传失败:', imgErr)
          }
        }
        
        ElMessage.success('提交成功，请等待审核')
        router.push('/second-hand')
      } catch (err) {
        ElMessage.error('发布失败: ' + (err.message || '未知错误'))
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.publish-container {
  max-width: 700px;
  margin: 0 auto;
  padding: 30px 20px;
}

.publish-header {
  margin-bottom: 30px;
}

.publish-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #1d1d1f;
}

.publish-form {
  background: #fff;
  padding: 30px;
  border-radius: 16px;
}
</style>
