<template>
  <div class="event-form-container">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑活动' : '发布活动' }}</h2>
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>
    
    <el-card shadow="hover">
      <el-form
        ref="eventFormRef"
        :model="eventForm"
        :rules="formRules"
        label-width="100px"
        label-position="left"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动名称" prop="title">
              <el-input
                v-model="eventForm.title"
                placeholder="请输入活动名称"
                clearable
                maxlength="100"
                show-word-limit
              ></el-input>
            </el-form-item>
            
            <el-form-item label="所属社团" prop="clubId">
              <el-select
                v-model="eventForm.clubId"
                placeholder="请选择所属社团"
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="club in clubs"
                  :key="club.id"
                  :label="club.name"
                  :value="club.id"
                ></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="活动状态" prop="status">
              <el-select
                v-model="eventForm.status"
                placeholder="请选择活动状态"
                style="width: 100%"
              >
                <el-option label="草稿" value="DRAFT"></el-option>
                <el-option label="已发布" value="PUBLISHED"></el-option>
                <el-option label="进行中" value="ONGOING"></el-option>
                <el-option label="已完成" value="COMPLETED"></el-option>
                <el-option label="已取消" value="CANCELED"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="eventForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
            
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="eventForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
            
            <el-form-item label="活动地点" prop="location">
              <el-input
                v-model="eventForm.location"
                placeholder="请输入活动地点"
                clearable
                maxlength="100"
                show-word-limit
              ></el-input>
            </el-form-item>
            
            <el-form-item label="组织者" prop="organizer">
              <el-input
                v-model="eventForm.organizer"
                placeholder="请输入组织者姓名"
                clearable
                maxlength="50"
                show-word-limit
              ></el-input>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input
                v-model="eventForm.contactPerson"
                placeholder="请输入联系人"
                clearable
                maxlength="50"
                show-word-limit
              ></el-input>
            </el-form-item>
            
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input
                v-model="eventForm.contactPhone"
                placeholder="请输入联系电话"
                clearable
              ></el-input>
            </el-form-item>
            
            <el-form-item label="活动类型" prop="type">
              <el-select
                v-model="eventForm.type"
                placeholder="请选择活动类型"
                clearable
                style="width: 100%"
              >
                <el-option label="会议" value="meeting"></el-option>
                <el-option label="讲座" value="lecture"></el-option>
                <el-option label="比赛" value="competition"></el-option>
                <el-option label="活动" value="activity"></el-option>
                <el-option label="培训" value="training"></el-option>
                <el-option label="其他" value="other"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="参与人数" prop="maxParticipants">
              <el-input-number
                v-model="eventForm.maxParticipants"
                :min="1"
                :max="1000"
                :precision="0"
                placeholder="请输入最大参与人数"
              ></el-input-number>
            </el-form-item>
            
            <el-form-item label="活动封面">
              <el-upload
                class="cover-uploader"
                action="/api/file/upload"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleCoverSuccess"
                :on-error="handleCoverError"
                :before-upload="beforeCoverUpload"
                accept="image/*"
              >
                <img v-if="eventForm.coverImage" :src="eventForm.coverImage" class="cover-preview-img" />
                <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <div class="upload-tip">支持 jpg、png 格式，大小不超过 10MB</div>
            </el-form-item>
            
            <el-form-item label="是否公开">
              <el-switch v-model="eventForm.isPublic"></el-switch>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row>
          <el-col :span="24">
            <el-form-item label="活动简介" prop="summary">
              <el-input
                v-model="eventForm.summary"
                type="textarea"
                :rows="3"
                placeholder="请输入活动简介"
                maxlength="200"
                show-word-limit
              ></el-input>
            </el-form-item>
            
            <el-form-item label="活动详情" prop="description">
              <el-input
                v-model="eventForm.description"
                type="textarea"
                :rows="10"
                placeholder="请输入活动详情"
                maxlength="2000"
                show-word-limit
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <div class="form-actions">
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '发布活动' }}
          </el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import api from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'

export default {
  name: 'EventForm',
  components: {
    ArrowLeft,
    Plus
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    const eventFormRef = ref()
    const isEdit = ref(false)
    const eventId = ref('')
    const clubs = ref([])
    
    // 上传请求头（带token）
    const uploadHeaders = computed(() => ({
      'Authorization': `Bearer ${store.state.token}`
    }))
    
    // 表单数据
    const eventForm = reactive({
      title: '',
      clubId: '',
      status: 'DRAFT',
      startTime: new Date(),
      endTime: new Date(Date.now() + 3600000 * 2), // 默认2小时后结束
      location: '',
      organizer: '',
      contactPerson: '',
      contactPhone: '',
      type: 'activity',
      maxParticipants: 100,
      coverImage: '',
      isPublic: true,
      summary: '',
      description: ''
    })
    
    // 表单验证规则
    const formRules = {
      title: [
        { required: true, message: '请输入活动名称', trigger: 'blur' },
        { min: 5, max: 100, message: '活动名称长度在5到100个字符之间', trigger: 'blur' }
      ],
      clubId: [
        { required: true, message: '请选择所属社团', trigger: 'change' }
      ],
      startTime: [
        { required: true, message: '请选择开始时间', trigger: 'change' }
      ],
      endTime: [
        { required: true, message: '请选择结束时间', trigger: 'change' },
        {
          validator: (rule, value, callback) => {
            if (value && eventForm.startTime && value < eventForm.startTime) {
              callback(new Error('结束时间不能早于开始时间'))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }
      ],
      location: [
        { required: true, message: '请输入活动地点', trigger: 'blur' },
        { min: 2, max: 100, message: '活动地点长度在2到100个字符之间', trigger: 'blur' }
      ],
      organizer: [
        { required: true, message: '请输入组织者姓名', trigger: 'blur' },
        { min: 2, max: 50, message: '组织者姓名长度在2到50个字符之间', trigger: 'blur' }
      ],
      summary: [
        { required: true, message: '请输入活动简介', trigger: 'blur' },
        { min: 10, max: 200, message: '活动简介长度在10到200个字符之间', trigger: 'blur' }
      ],
      description: [
        { required: true, message: '请输入活动详情', trigger: 'blur' },
        { min: 50, max: 2000, message: '活动详情长度在50到2000个字符之间', trigger: 'blur' }
      ],
      contactPhone: [
        {
          validator: (rule, value, callback) => {
            if (value && !/^1[3-9]\d{9}$/.test(value)) {
              callback(new Error('请输入有效的手机号码'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ],
      maxParticipants: [
        {
          validator: (rule, value, callback) => {
            if (value && (value < 1 || value > 1000)) {
              callback(new Error('参与人数必须在1到1000之间'))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }
      ]
    }
    
    // 获取社团列表
    const getClubs = async () => {
      try {
        const response = await api.club.getList({ pageSize: 100 })
        if (response.code === 200) {
          clubs.value = response.data.records
        }
      } catch (error) {
        console.error('Get clubs error:', error)
        ElMessage.error('获取社团列表失败')
      }
    }
    
    // 获取活动详情
    const getEventDetail = async (id) => {
      try {
        const response = await api.activity.getDetail(id)
        if (response.code === 200) {
          // 填充表单数据
          Object.assign(eventForm, response.data)
          // 格式化日期
          if (eventForm.startTime) {
            eventForm.startTime = new Date(eventForm.startTime)
          }
          if (eventForm.endTime) {
            eventForm.endTime = new Date(eventForm.endTime)
          }
          // 格式化封面图片
          if (eventForm.coverImage && typeof eventForm.coverImage === 'string') {
            // 保持原样
          } else if (!eventForm.coverImage) {
            eventForm.coverImage = ''
          }
        } else {
          ElMessage.error('获取活动详情失败')
          handleBack()
        }
      } catch (error) {
        console.error('Get event detail error:', error)
        ElMessage.error('获取活动详情失败')
        handleBack()
      }
    }
    
    // 提交表单
    const handleSubmit = async () => {
      if (!eventFormRef.value) return
      
      try {
        await eventFormRef.value.validate()
        
        // 处理表单数据
        const formData = { ...eventForm }
        
        // 格式化日期为字符串
        if (formData.startTime instanceof Date) {
          formData.startTime = formatDateForSubmit(formData.startTime)
        }
        if (formData.endTime instanceof Date) {
          formData.endTime = formatDateForSubmit(formData.endTime)
        }
        
        // 封面图片已经是URL字符串，无需特殊处理
        if (!formData.coverImage) {
          delete formData.coverImage
        }
        
        let response
        if (isEdit.value) {
          response = await api.activity.update(eventId.value, formData)
        } else {
          response = await api.activity.create(formData)
        }
        
        if (response.code === 200) {
          ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
          router.push('/activities')
        } else {
          ElMessage.error(isEdit.value ? '修改失败' : '发布失败')
        }
      } catch (error) {
        console.error('Submit form error:', error)
        if (error && error.name === 'ValidationError') {
          // 表单验证失败，不显示错误信息
          return
        }
        ElMessage.error('操作失败')
      }
    }
    
    // 格式化日期用于提交
    const formatDateForSubmit = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }
    
    // 重置表单
    const handleReset = () => {
      if (!eventFormRef.value) return
      eventFormRef.value.resetFields()
      // 如果是编辑模式，保留初始数据
      if (isEdit.value) {
        getEventDetail(eventId.value)
      }
    }
    
    // 返回列表
    const handleBack = () => {
      router.push('/activities')
    }
    
    // 封面上传成功处理
    const handleCoverSuccess = (response) => {
      if (response.code === 200) {
        eventForm.coverImage = response.data.url
        ElMessage.success('封面上传成功')
      } else {
        ElMessage.error(response.message || '封面上传失败')
      }
    }
    
    // 封面上传失败处理
    const handleCoverError = () => {
      ElMessage.error('封面上传失败，请重试')
    }
    
    // 封面上传前校验
    const beforeCoverUpload = (file) => {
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
    
    // 监听路由参数变化
    watch(() => route.query.id, (newId) => {
      if (newId) {
        isEdit.value = true
        eventId.value = newId
        getEventDetail(newId)
      } else {
        isEdit.value = false
        eventId.value = ''
        // 重置表单
        Object.assign(eventForm, {
          title: '',
          clubId: '',
          status: 'DRAFT',
          startTime: new Date(),
          endTime: new Date(Date.now() + 3600000 * 2),
          location: '',
          organizer: '',
          contactPerson: '',
          contactPhone: '',
          type: 'activity',
          maxParticipants: 100,
          coverImage: '',
          isPublic: true,
          summary: '',
          description: ''
        })
      }
    })
    
    onMounted(() => {
      getClubs()
      // 检查是否有编辑参数
      const id = route.query.id
      if (id) {
        isEdit.value = true
        eventId.value = id
        getEventDetail(id)
      }
    })
    
    return {
      eventFormRef,
      eventForm,
      formRules,
      isEdit,
      clubs,
      uploadHeaders,
      handleSubmit,
      handleReset,
      handleBack,
      handleCoverSuccess,
      handleCoverError,
      beforeCoverUpload
    }
  }
}
</script>

<style scoped>
.event-form-container {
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
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 表单样式优化 */
:deep(.el-form-item) {
  margin-bottom: 25px;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper),
:deep(.el-date-editor),
:deep(.el-input-number) {
  border-radius: 4px;
}

/* 上传图片样式 */
:deep(.cover-uploader .el-upload) {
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

:deep(.cover-uploader .el-upload:hover) {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.cover-preview-img {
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