<template>
  <div class="create-container">
    <div class="create-header">
      <h1>创建活动</h1>
    </div>
    
    <div class="create-content">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="create-form">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="活动描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述活动内容"
            maxlength="1000"
          />
        </el-form-item>
        
        <el-form-item label="活动图片">
          <ImageUploader ref="imageUploaderRef" @update:files="handleFilesUpdate" />
        </el-form-item>
        
        <el-form-item label="活动分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="学术讲座" value="学术讲座" />
            <el-option label="文体活动" value="文体活动" />
            <el-option label="社团活动" value="社团活动" />
            <el-option label="志愿服务" value="志愿服务" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="报名截止" prop="registrationDeadline">
          <el-date-picker
            v-model="form.registrationDeadline"
            type="datetime"
            placeholder="选择报名截止时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="1" placeholder="请输入最大参与人数" style="width: 100%" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话（可选）" />
        </el-form-item>
        
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱（可选）" />
        </el-form-item>
        
        <el-form-item label="签到码" prop="checkInCode">
          <el-input v-model="form.checkInCode" placeholder="请设置活动签到码，参与者现场获取后签到" maxlength="20" show-word-limit />
          <div class="form-tip">签到码用于活动现场签到验证，参与者将在现场向您获取</div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">创建</el-button>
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
import { createActivity, uploadActivityImages } from '../api/activity'

const router = useRouter()
const formRef = ref(null)
const imageUploaderRef = ref(null)
const submitting = ref(false)
const selectedFiles = ref([])

const form = ref({
  title: '',
  description: '',
  category: '',
  startTime: null,
  endTime: null,
  registrationDeadline: null,
  location: '',
  maxParticipants: null,
  contactPhone: '',
  contactEmail: '',
  checkInCode: ''
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入活动描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  maxParticipants: [{ required: true, message: '请输入最大参与人数', trigger: 'blur' }]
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
        // 第一步：创建活动
        const createRes = await createActivity(form.value)
        const activityId = createRes.data
        
        // 第二步：如果有图片，上传图片
        if (selectedFiles.value.length > 0 && activityId) {
          try {
            await uploadActivityImages(activityId, selectedFiles.value)
          } catch (imgErr) {
            console.error('图片上传失败:', imgErr)
          }
        }
        
        ElMessage.success('活动已提交，等待管理员审核通过后将在平台显示')
        router.push('/activity')
      } catch (err) {
        ElMessage.error('创建失败')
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

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
