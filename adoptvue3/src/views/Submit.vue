<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElUpload } from 'element-plus'
import { Delete, Plus, Document } from '@element-plus/icons-vue'
import axios from 'axios'

const form = reactive({
  name: '',
  typeId: '',
  age: null,
  gender: 'U',
  breed: '',
  healthStatus: '',
  personality: '',
  requirements: ''
})

const petTypes = ref([])
const rules = {
  name: [
    { required: true, message: '请输入宠物名称', trigger: 'blur' }
  ],
  typeId: [
    { required: true, message: '请选择宠物类型', trigger: 'change' }
  ],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' }
  ]
}

// 图片和疫苗记录相关
const petImages = ref([])
const vaccinationFiles = ref([])
const imagePreviews = ref([])

const formRef = ref(null)
const submitting = ref(false)

// 获取卖家信息
const getSellerId = () => {
  try {
    const raw = localStorage.getItem('auth_user') || sessionStorage.getItem('auth_user')
    if (raw) {
      const user = JSON.parse(raw)
      return user?.id || user?.userId || null
    }
  } catch (e) {
    console.error('获取卖家ID失败', e)
  }
  return null
}

// 获取宠物类型
const loadPetTypes = async () => {
  try {
    const response = await axios.get('/api/pet-types')
    petTypes.value = response.data.map(type => ({
      id: type.id,
      name: type.name
    }))
  } catch (error) {
    console.error('获取宠物类型失败:', error)
    ElMessage.error('获取宠物类型失败')
  }
}

// 获取卖家信息
const getSellerInfo = async () => {
  try {
    const response = await axios.get('/auth/seller/seller')
    return response.data
  } catch (error) {
    console.error('获取卖家信息失败:', error)
    ElMessage.error('获取卖家信息失败')
    return null
  }
}

// 处理图片选择
const handleImageUpload = (files) => {
  for (let file of files) {
    // 检查文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('只能上传图片文件')
      continue
    }
    
    // 检查文件大小 (限制为5MB)
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过5MB')
      continue
    }
    
    petImages.value.push(file)
    
    // 创建预览
    const reader = new FileReader()
    reader.onload = (e) => {
      imagePreviews.value.push(e.target.result)
    }
    reader.readAsDataURL(file)
  }
}

// 删除图片
const removeImage = (index) => {
  petImages.value.splice(index, 1)
  imagePreviews.value.splice(index, 1)
}

// 处理疫苗记录文件选择
const handleVaccinationUpload = (files) => {
  for (let file of files) {
    // 检查文件大小 (限制为10MB)
    if (file.size > 10 * 1024 * 1024) {
      ElMessage.error('文件大小不能超过10MB')
      continue
    }
    
    vaccinationFiles.value.push(file)
  }
}

// 删除疫苗记录文件
const removeVaccinationFile = (index) => {
  vaccinationFiles.value.splice(index, 1)
}

const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        // 获取卖家信息
        const seller = await getSellerInfo()
        if (!seller) {
          ElMessage.error('获取卖家信息失败')
          return
        }

        // 准备宠物数据
        const petData = {
          name: form.name,
          type: { id: parseInt(form.typeId) },
          age: parseInt(form.age),
          gender: form.gender,
          breed: form.breed,
          healthStatus: form.healthStatus,
          personalityDescription: form.personality,
          adoptionRequirements: form.requirements,
          adoptedStatus: 0, // 未被领养
          sellerId: seller.id // 直接使用sellerId
        }

        // 创建FormData来处理文件上传
        const formData = new FormData()
        
        // 添加宠物数据
        formData.append('data', JSON.stringify(petData))
        
        // 添加图片
        petImages.value.forEach((image, index) => {
          formData.append('images', image)
        })
        
        // 添加疫苗记录文件
        vaccinationFiles.value.forEach((file, index) => {
          formData.append('vaccinationRecords', file)
        })

        // 提交宠物信息（包含图片和疫苗记录）
        const response = await axios.post('/api/pets', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        console.log('提交响应:', response.data)
        ElMessage.success('宠物上架成功！')
        resetForm()
      } catch (error) {
        console.error('提交失败:', error)
        if (error.response) {
          ElMessage.error(`上架失败: ${error.response.data.message || '服务器错误'}`)
        } else {
          ElMessage.error('上架失败，请重试')
        }
      } finally {
        submitting.value = false
      }
    } else {
      ElMessage.error('请填写完整信息')
    }
  })
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.keys(form).forEach(key => {
    if (typeof form[key] === 'string') form[key] = ''
    else if (typeof form[key] === 'number') form[key] = null
    else if (key === 'gender') form[key] = 'U' // 默认性别为未知
  })
  
  // 清空图片和文件
  petImages.value = []
  vaccinationFiles.value = []
  imagePreviews.value = []
}

// 添加格式化文件大小的方法
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

onMounted(async () => {
  await loadPetTypes()
})
</script>

<template>
  <div class="submit-page">
    <h1>宠物上架</h1>
    <el-card class="submit-card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="宠物名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入宠物名称" />
        </el-form-item>
        
        <el-form-item label="宠物类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择宠物类型">
            <el-option 
              v-for="type in petTypes" 
              :key="type.id" 
              :label="type.name" 
              :value="type.id" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="0" :max="30" />
        </el-form-item>
        
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="M">公</el-radio>
            <el-radio label="F">母</el-radio>
            <el-radio label="U">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="品种" prop="breed">
          <el-input v-model="form.breed" placeholder="请输入宠物品种" />
        </el-form-item>
        
        <el-form-item label="健康状况" prop="healthStatus">
          <el-input 
            v-model="form.healthStatus" 
            type="textarea" 
            :rows="3"
            placeholder="描述宠物的健康状况，疫苗接种情况等" 
          />
        </el-form-item>
        
        <el-form-item label="性格描述" prop="personality">
          <el-input 
            v-model="form.personality" 
            type="textarea" 
            :rows="3"
            placeholder="描述宠物的性格特点" 
          />
        </el-form-item>
        
        <el-form-item label="领养要求" prop="requirements">
          <el-input 
            v-model="form.requirements" 
            type="textarea" 
            :rows="4"
            placeholder="描述领养此宠物的要求，如居住环境、经验等" 
          />
        </el-form-item>
        
        <!-- 宠物图片上传 -->
        <el-form-item label="宠物图片">
          <div class="image-upload-area">
            <div class="image-preview-grid">
              <div 
                v-for="(preview, index) in imagePreviews" 
                :key="index" 
                class="image-preview-item"
              >
                <img :src="preview" alt="图片预览" class="preview-image" />
                <div class="image-actions">
                  <el-button 
                    type="danger" 
                    size="small" 
                    @click="removeImage(index)"
                    circle
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
            
            <div class="upload-controls">
              <input 
                type="file" 
                ref="imageUploadRef" 
                multiple 
                accept="image/*" 
                @change="(e) => handleImageUpload(Array.from(e.target.files || []))" 
                style="display: none" 
              />
              <el-button 
                @click="$refs.imageUploadRef.click()" 
                type="primary" 
                plain
              >
                <el-icon><Plus /></el-icon>
                选择图片
              </el-button>
              <p class="upload-hint">支持 JPG、PNG 格式，单张不超过 5MB</p>
            </div>
          </div>
        </el-form-item>
        
        <!-- 疫苗记录上传 -->
        <el-form-item label="疫苗记录">
          <div class="file-upload-area">
            <div class="file-list">
              <div 
                v-for="(file, index) in vaccinationFiles" 
                :key="index" 
                class="file-item"
              >
                <div class="file-info">
                  <el-icon><Document /></el-icon>
                  <span class="file-name">{{ file.name }}</span>
                  <span class="file-size">({{ formatFileSize(file.size) }})</span>
                </div>
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="removeVaccinationFile(index)"
                  circle
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            
            <div class="upload-controls">
              <input 
                type="file" 
                ref="vaccinationUploadRef" 
                multiple 
                @change="(e) => handleVaccinationUpload(Array.from(e.target.files || []))" 
                style="display: none" 
              />
              <el-button 
                @click="$refs.vaccinationUploadRef.click()" 
                type="success" 
                plain
              >
                <el-icon><Plus /></el-icon>
                上传疫苗记录
              </el-button>
              <p class="upload-hint">支持任意格式文件，单个不超过 10MB</p>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">提交上架</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.submit-page{
  padding: 16px;
}

.image-upload-area {
  width: 100%;
}

.image-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.image-preview-item {
  position: relative;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  aspect-ratio: 1/1;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  top: 4px;
  right: 4px;
}

.file-upload-area {
  width: 100%;
}

.file-list {
  margin-bottom: 12px;
}

.file-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.file-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.file-name {
  margin: 0 8px;
  font-size: 14px;
  color: #606266;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

.upload-controls {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.upload-hint {
  margin: 8px 0 0 0;
  font-size: 12px;
  color: #909399;
}
</style>