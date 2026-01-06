<template>
  <div class="edit-pet">
    <div class="header">
      <h1>编辑宠物信息</h1>
    </div>

    <el-card class="form-card">
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef"
        label-width="120px"
        size="default"
      >
        <el-form-item label="宠物名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入宠物名称" />
        </el-form-item>

        <el-form-item label="宠物类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择宠物类型" style="width: 100%">
            <el-option 
              v-for="type in petTypes" 
              :key="type.id" 
              :label="type.name" 
              :value="type.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="年龄" prop="age">
          <el-input-number 
            v-model="form.age" 
            :min="0" 
            :max="30" 
            placeholder="请输入年龄"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="M">公</el-radio>
            <el-radio label="F">母</el-radio>
            <el-radio label="U">未知</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="品种" prop="breed">
          <el-input v-model="form.breed" placeholder="请输入品种" />
        </el-form-item>

        <el-form-item label="健康状况" prop="healthStatus">
          <el-input 
            v-model="form.healthStatus" 
            type="textarea" 
            :rows="3"
            placeholder="请输入健康状况描述"
          />
        </el-form-item>

        <el-form-item label="性格描述" prop="personality">
          <el-input 
            v-model="form.personality" 
            type="textarea" 
            :rows="3"
            placeholder="请输入性格描述"
          />
        </el-form-item>

        <el-form-item label="领养要求" prop="requirements">
          <el-input 
            v-model="form.requirements" 
            type="textarea" 
            :rows="4"
            placeholder="请输入领养要求"
          />
        </el-form-item>

        <el-form-item label="宠物照片">
          <div class="image-upload-section">
            <div class="image-previews">
              <div 
                v-for="(image, index) in imagePreviews" 
                :key="index" 
                class="image-preview-item"
              >
                <img :src="image" :alt="`Pet image ${index + 1}`" />
                <div class="image-actions">
                  <el-button 
                    size="small" 
                    type="danger" 
                    @click="removeImage(index)"
                    :icon="Delete"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
            
            <el-upload
              class="upload-container"
              :auto-upload="false"
              :multiple="true"
              :show-file-list="false"
              accept="image/*"
              @change="handleImageUpload"
            >
              <el-button type="primary" :icon="Plus">
                添加照片
              </el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="疫苗记录">
          <div class="vaccination-section">
            <div class="vaccination-list">
              <div 
                v-for="(vac, index) in vaccinationFiles" 
                :key="index" 
                class="vaccination-item"
              >
                <span class="file-name">{{ vac.name }}</span>
                <el-button 
                  size="small" 
                  type="danger" 
                  @click="removeVaccination(index)"
                  :icon="Delete"
                >
                  删除
                </el-button>
              </div>
            </div>
            
            <el-upload
              class="upload-container"
              :auto-upload="false"
              :multiple="true"
              :show-file-list="false"
              accept=".pdf,.doc,.docx,.jpg,.jpeg,.png"
              @change="handleVaccinationUpload"
            >
              <el-button type="primary" :icon="Document">
                添加疫苗记录
              </el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            @click="submitForm" 
            :loading="submitting"
            size="large"
          >
            更新宠物信息
          </el-button>
          <el-button @click="cancelEdit" size="large">
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElUpload } from 'element-plus'
import { Delete, Plus, Document } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)

// 表单数据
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

// 表单验证规则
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

// 宠物类型列表
const petTypes = ref([])

// 图片和疫苗记录相关
const petImages = ref([])
const vaccinationFiles = ref([])
const imagePreviews = ref([])
const submitting = ref(false)

// 获取路径参数
const petId = ref(Number(route.params.id))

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

// 获取宠物详情
const loadPetDetails = async () => {
  try {
    const response = await axios.get(`/api/pets/${petId.value}`)
    const pet = response.data.pet || response.data
    
    form.name = pet.name || ''
    form.typeId = pet.type?.id || pet.typeId || ''
    form.age = pet.age || null
    form.gender = pet.gender || 'U'
    form.breed = pet.breed || ''
    form.healthStatus = pet.healthStatus || pet.health_status || ''
    form.personality = pet.personalityDescription || pet.personality_description || ''
    form.requirements = pet.adoptionRequirements || pet.adoption_requirements || ''
    
    // 加载宠物图片
    if (response.data.images) {
      imagePreviews.value = response.data.images.map(img => img.url)
      // 注意：这里我们只加载预览，不保留文件对象，因为编辑时可能不需要重新上传
    } else if (pet.imageUrl) {
      imagePreviews.value = [pet.imageUrl]
    }
  } catch (error) {
    console.error('获取宠物详情失败:', error)
    ElMessage.error('获取宠物详情失败')
    router.push('/MyPets')
  }
}

// 处理图片选择
const handleImageUpload = (file) => {
  const newFile = file.raw
  if (!newFile.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return
  }
  
  if (newFile.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }
  
  petImages.value.push(newFile)
  
  // 创建预览
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreviews.value.push(e.target.result)
  }
  reader.readAsDataURL(newFile)
}

// 删除图片
const removeImage = (index) => {
  petImages.value.splice(index, 1)
  imagePreviews.value.splice(index, 1)
}

// 处理疫苗记录上传
const handleVaccinationUpload = (file) => {
  const newFile = file.raw
  vaccinationFiles.value.push(newFile)
}

// 删除疫苗记录
const removeVaccination = (index) => {
  vaccinationFiles.value.splice(index, 1)
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('请检查表单信息')
      return
    }
    
    submitting.value = true
    try {
      // 创建FormData对象
      const formData = new FormData()
      formData.append('name', form.name)
      formData.append('typeId', form.typeId)
      formData.append('age', form.age || '')
      formData.append('gender', form.gender)
      formData.append('breed', form.breed || '')
      formData.append('healthStatus', form.healthStatus || '')
      formData.append('personality', form.personality || '')
      formData.append('requirements', form.requirements || '')
      
      // 添加图片文件
      petImages.value.forEach((file, index) => {
        formData.append('images', file)
      })
      
      // 添加疫苗记录文件
      vaccinationFiles.value.forEach((file, index) => {
        formData.append('vaccinationRecords', file)
      })
      
      // 发送更新请求
      const response = await axios.put(`/api/pets/${petId.value}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
      
      if (response.status === 200) {
        ElMessage.success('宠物信息更新成功')
        router.push('/MyPets')
      } else {
        ElMessage.error('更新失败')
      }
    } catch (error) {
      console.error('更新宠物信息失败:', error)
      ElMessage.error('更新失败: ' + (error.response?.data?.message || error.message))
    } finally {
      submitting.value = false
    }
  })
}

// 取消编辑
const cancelEdit = () => {
  router.push('/MyPets')
}

onMounted(() => {
  loadPetTypes()
  loadPetDetails()
})
</script>

<style scoped>
.edit-pet {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
}

.header {
  margin-bottom: 24px;
}

.header h1 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
}

.form-card {
  margin-top: 16px;
}

.image-upload-section, .vaccination-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.image-previews {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
}

.image-preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.image-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  top: 4px;
  right: 4px;
}

.vaccination-list {
  margin-bottom: 16px;
}

.vaccination-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  margin-bottom: 8px;
}

.file-name {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-container {
  display: inline-block;
}
</style>