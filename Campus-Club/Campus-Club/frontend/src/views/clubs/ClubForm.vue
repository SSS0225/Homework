<template>
  <div class="club-form-container">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑社团' : '创建社团' }}</h2>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <el-form
        ref="clubFormRef"
        :model="clubForm"
        :rules="clubRules"
        label-position="top"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="社团名称" prop="name">
              <el-input v-model="clubForm.name" placeholder="请输入社团名称"></el-input>
            </el-form-item>
            <el-form-item label="社团类别" prop="category">
              <el-select v-model="clubForm.category" placeholder="请选择社团类别" style="width: 100%">
                <el-option label="学术科技" value="学术科技"></el-option>
                <el-option label="文化体育" value="文化体育"></el-option>
                <el-option label="公益服务" value="公益服务"></el-option>
                <el-option label="创新创业" value="创新创业"></el-option>
                <el-option label="兴趣爱好" value="兴趣爱好"></el-option>
                <el-option label="其他" value="其他"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="社长" prop="president">
              <el-input v-model="clubForm.president" placeholder="请输入社长姓名"></el-input>
            </el-form-item>
            <el-form-item label="联系邮箱" prop="contactEmail">
              <el-input v-model="clubForm.contactEmail" type="email" placeholder="请输入联系邮箱"></el-input>
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="clubForm.contactPhone" placeholder="请输入联系电话"></el-input>
            </el-form-item>
            <el-form-item label="社团地址" prop="location">
              <el-input v-model="clubForm.location" placeholder="请输入社团活动地址"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="社团简介" prop="description">
              <el-input
                v-model="clubForm.description"
                type="textarea"
                placeholder="请输入社团简介（10-200字）"
                :rows="4"
                maxlength="200"
                show-word-limit
              ></el-input>
            </el-form-item>
            <el-form-item label="社团状态" prop="status">
              <el-radio-group v-model="clubForm.status">
                <el-radio :label="1">正常</el-radio>
                <el-radio :label="0">暂停</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="社团Logo" prop="logo">
              <el-upload
                class="logo-uploader"
                action="/api/file/upload"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleLogoSuccess"
                :on-error="handleLogoError"
                :before-upload="beforeLogoUpload"
                accept="image/*"
              >
                <img v-if="clubForm.logo" :src="clubForm.logo" class="logo-preview-img" />
                <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <div class="upload-tip">支持 jpg、png 格式，大小不超过 10MB</div>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="社团详细介绍" prop="introduction">
          <el-input
            v-model="clubForm.introduction"
            type="textarea"
            placeholder="请输入详细的社团介绍（50-2000字）"
            :rows="8"
            maxlength="2000"
            show-word-limit
          ></el-input>
        </el-form-item>
        
        <div class="form-actions">
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '创建社团' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../../utils/api'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { useStore } from 'vuex'

export default {
  name: 'ClubForm',
  components: {
    ArrowLeft,
    Plus
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    const clubFormRef = ref(null)
    const submitting = ref(false)
    
    // 上传请求头（带token）
    const uploadHeaders = computed(() => ({
      'Authorization': `Bearer ${store.state.token}`
    }))
    
    // 检查是否是编辑模式
    const isEdit = computed(() => !!route.query.id)
    
    const clubForm = reactive({
      name: '',
      category: '',
      description: '',
      introduction: '',
      president: '',
      contactEmail: '',
      contactPhone: '',
      location: '',
      logo: '',
      status: 1
    })
    
    const clubRules = {
      name: [
        { required: true, message: '请输入社团名称', trigger: 'blur' },
        { min: 2, max: 50, message: '社团名称长度在 2 到 50 个字符', trigger: 'blur' }
      ],
      category: [
        { required: true, message: '请选择社团类别', trigger: 'change' }
      ],
      president: [
        { required: true, message: '请输入社长姓名', trigger: 'blur' }
      ],
      contactEmail: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
      ],
      contactPhone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: ['blur', 'change'] }
      ],
      description: [
        { required: true, message: '请输入社团简介', trigger: 'blur' },
        { min: 10, max: 200, message: '社团简介长度在 10 到 200 个字符', trigger: 'blur' }
      ]
    }
    
    // 获取社团详情
    const getClubDetail = async () => {
      if (!isEdit.value) return
      
      try {
        const response = await api.club.getDetail(route.query.id)
        if (response.code === 200) {
          Object.assign(clubForm, response.data)
        } else {
          ElMessage.error('获取社团详情失败')
          router.back()
        }
      } catch (error) {
        console.error('Get club detail error:', error)
        ElMessage.error('获取社团详情失败')
        router.back()
      }
    }
    
    // 提交表单
    const handleSubmit = async () => {
      await clubFormRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            let response
            if (isEdit.value) {
              response = await api.club.update(route.query.id, clubForm)
            } else {
              response = await api.club.create(clubForm)
            }
            
            if (response.code === 200) {
              ElMessage.success(isEdit.value ? '编辑成功' : '创建成功')
              router.push('/clubs')
            } else {
              ElMessage.error(response.message || (isEdit.value ? '编辑失败' : '创建失败'))
            }
          } catch (error) {
            console.error('Submit club error:', error)
            ElMessage.error(isEdit.value ? '编辑失败' : '创建失败')
          } finally {
            submitting.value = false
          }
        }
      })
    }
    
    onMounted(() => {
      getClubDetail()
    })
    
    // Logo上传成功处理
    const handleLogoSuccess = (response) => {
      if (response.code === 200) {
        clubForm.logo = response.data.url
        ElMessage.success('Logo上传成功')
      } else {
        ElMessage.error(response.message || 'Logo上传失败')
      }
    }
    
    // Logo上传失败处理
    const handleLogoError = () => {
      ElMessage.error('Logo上传失败，请重试')
    }
    
    // Logo上传前校验
    const beforeLogoUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      const isLt10M = file.size / 1024 / 1024 < 10
      
      if (!isImage) {
        ElMessage.error('只能上传图片文件')
        return false
      }
      if (!isLt10M) {
        ElMessage.error('图片大小不能超过 10MB')
        return false
      }
      return true
    }
    
    return {
      clubFormRef,
      clubForm,
      clubRules,
      isEdit,
      submitting,
      uploadHeaders,
      handleSubmit,
      handleLogoSuccess,
      handleLogoError,
      beforeLogoUpload
    }
  }
}
</script>

<style scoped>
.club-form-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.form-actions {
  margin-top: 30px;
  text-align: right;
}

.form-actions .el-button {
  margin-left: 10px;
}

.logo-preview {
  margin-top: 10px;
}

.logo-preview img {
  border: 1px solid #ddd;
  border-radius: 4px;
}

:deep(.logo-uploader .el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}

:deep(.logo-uploader .el-upload:hover) {
  border-color: #409eff;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.logo-preview-img {
  width: 178px;
  height: 178px;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
