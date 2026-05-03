<template>
  <div class="classroom-manage">
    <el-card>
      <template #header>
        <div class="header-actions">
          <span>教室管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增教室
          </el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="教室名称">
          <el-input
            v-model="searchForm.roomName"
            placeholder="请输入教室名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="教学楼">
          <el-input
            v-model="searchForm.building"
            placeholder="请输入教学楼"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.type"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="普通教室" value="普通教室" />
            <el-option label="多媒体教室" value="多媒体教室" />
            <el-option label="实验室" value="实验室" />
            <el-option label="机房" value="机房" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="classroomList" stripe v-loading="loading">
        <el-table-column prop="roomCode" label="教室编号" width="120" />
        <el-table-column prop="roomName" label="教室名称" />
        <el-table-column prop="building" label="教学楼" width="150" />
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag>{{ scope.row.type || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '可用' : '不可用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="教室编号" prop="roomCode">
          <el-input v-model="formData.roomCode" placeholder="请输入教室编号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="教室名称" prop="roomName">
          <el-input v-model="formData.roomName" placeholder="请输入教室名称" />
        </el-form-item>
        <el-form-item label="教学楼" prop="building">
          <el-input v-model="formData.building" placeholder="请输入教学楼" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number
            v-model="formData.capacity"
            :min="1"
            :max="500"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="教室类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%" clearable>
            <el-option label="普通教室" value="普通教室" />
            <el-option label="多媒体教室" value="多媒体教室" />
            <el-option label="实验室" value="实验室" />
            <el-option label="机房" value="机房" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">可用</el-radio>
            <el-radio :label="0">不可用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getClassroomList, addClassroom, updateClassroom, deleteClassroom } from '@/api/admin'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const classroomList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  roomName: '',
  building: '',
  type: ''
})

const formData = reactive({
  id: null,
  roomCode: '',
  roomName: '',
  building: '',
  capacity: 50,
  type: '',
  description: '',
  status: 1
})

const formRules = {
  roomCode: [{ required: true, message: '请输入教室编号', trigger: 'blur' }],
  roomName: [{ required: true, message: '请输入教室名称', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const dialogTitle = computed(() => (isEdit.value ? '编辑教室' : '新增教室'))

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      roomName: searchForm.roomName || undefined,
      building: searchForm.building || undefined,
      type: searchForm.type || undefined
    }
    const res = await getClassroomList(params)
    if (res.code === 200) {
      classroomList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('获取教室列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.roomName = ''
  searchForm.building = ''
  searchForm.type = ''
  currentPage.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    roomCode: '',
    roomName: '',
    building: '',
    capacity: 50,
    type: '',
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    let res
    if (isEdit.value) {
      res = await updateClassroom(formData)
    } else {
      res = await addClassroom(formData)
    }
    
    if (res.code === 200) {
      ElMessage.success(res.message)
      dialogVisible.value = false
      fetchData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error(isEdit.value ? '编辑失败' : '新增失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除教室 "${row.roomName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    const res = await deleteClassroom(row.id)
    if (res.code === 200) {
      ElMessage.success(res.message)
      fetchData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.classroom-manage {
  .header-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }
}
</style>
