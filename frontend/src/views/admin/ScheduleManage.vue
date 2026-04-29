<template>
  <div class="schedule-manage">
    <el-card>
      <template #header>
        <div class="header-actions">
          <span>排课管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增排课
          </el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="请选择课程"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教师">
          <el-select
            v-model="searchForm.teacherId"
            placeholder="请选择教师"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="teacher in teacherList"
              :key="teacher.id"
              :label="teacher.name"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="星期">
          <el-select
            v-model="searchForm.weekday"
            placeholder="请选择星期"
            clearable
            style="width: 120px"
          >
            <el-option v-for="i in 7" :key="i" :label="getWeekdayName(i)" :value="i" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="scheduleList" stripe v-loading="loading">
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column prop="weekday" label="星期" width="80">
          <template #default="scope">
            {{ getWeekdayName(scope.row.weekday) }}
          </template>
        </el-table-column>
        <el-table-column label="节次" width="120">
          <template #default="scope">
            第{{ scope.row.startSection }}-{{ scope.row.endSection }}节
          </template>
        </el-table-column>
        <el-table-column label="周次" width="120">
          <template #default="scope">
            第{{ scope.row.startWeek }}-{{ scope.row.endWeek }}周
          </template>
        </el-table-column>
        <el-table-column prop="classroomName" label="教室" width="150" />
        <el-table-column prop="building" label="教学楼" width="120" />
        <el-table-column prop="semester" label="学期" width="120" />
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
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="课程" prop="courseId">
          <el-select
            v-model="formData.courseId"
            placeholder="请选择课程"
            style="width: 100%"
            @change="handleCourseChange"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教师" prop="teacherId">
          <el-select
            v-model="formData.teacherId"
            placeholder="请选择教师"
            style="width: 100%"
          >
            <el-option
              v-for="teacher in teacherList"
              :key="teacher.id"
              :label="teacher.name"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教室" prop="classroomId">
          <el-select
            v-model="formData.classroomId"
            placeholder="请选择教室"
            style="width: 100%"
          >
            <el-option
              v-for="classroom in classroomList"
              :key="classroom.id"
              :label="`${classroom.roomName} (${classroom.capacity}人)`"
              :value="classroom.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="星期" prop="weekday">
              <el-select v-model="formData.weekday" placeholder="请选择星期" style="width: 100%">
                <el-option v-for="i in 7" :key="i" :label="getWeekdayName(i)" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学期" prop="semester">
              <el-select v-model="formData.semester" placeholder="请选择学期" style="width: 100%">
                <el-option label="2024-2025-1" value="2024-2025-1" />
                <el-option label="2024-2025-2" value="2024-2025-2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始节次" prop="startSection">
              <el-select v-model="formData.startSection" placeholder="开始节次" style="width: 100%">
                <el-option v-for="i in 10" :key="i" :label="`第${i}节`" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束节次" prop="endSection">
              <el-select v-model="formData.endSection" placeholder="结束节次" style="width: 100%">
                <el-option v-for="i in 10" :key="i" :label="`第${i}节`" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始周" prop="startWeek">
              <el-select v-model="formData.startWeek" placeholder="开始周" style="width: 100%">
                <el-option v-for="i in 18" :key="i" :label="`第${i}周`" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束周" prop="endWeek">
              <el-select v-model="formData.endWeek" placeholder="结束周" style="width: 100%">
                <el-option v-for="i in 18" :key="i" :label="`第${i}周`" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="warning" @click="checkConflict">检查冲突</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getScheduleList, addSchedule, updateSchedule, deleteSchedule, checkScheduleConflict, getAllTeachers, getAllClassrooms, getCourseList as getCourseListApi } from '@/api/admin'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const scheduleList = ref([])
const courseList = ref([])
const teacherList = ref([])
const classroomList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  courseId: null,
  teacherId: null,
  weekday: null
})

const formData = reactive({
  id: null,
  courseId: null,
  teacherId: null,
  classroomId: null,
  weekday: null,
  startSection: 1,
  endSection: 2,
  startWeek: 1,
  endWeek: 16,
  semester: '2024-2025-2',
  status: 1
})

const formRules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  weekday: [{ required: true, message: '请选择星期', trigger: 'change' }],
  startSection: [{ required: true, message: '请选择开始节次', trigger: 'change' }],
  endSection: [{ required: true, message: '请选择结束节次', trigger: 'change' }]
}

const dialogTitle = computed(() => (isEdit.value ? '编辑排课' : '新增排课'))

const getWeekdayName = (weekday) => {
  const names = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return names[weekday] || '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      courseId: searchForm.courseId || undefined,
      teacherId: searchForm.teacherId || undefined,
      weekday: searchForm.weekday || undefined
    }
    const res = await getScheduleList(params)
    if (res.code === 200) {
      scheduleList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('获取排课列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCourseList = async () => {
  try {
    const params = { page: 1, size: 100 }
    const res = await getCourseListApi(params)
    if (res.code === 200) {
      courseList.value = res.data.records || []
    }
  } catch (e) {
    ElMessage.error('获取课程列表失败')
  }
}

const fetchTeacherList = async () => {
  try {
    const res = await getAllTeachers()
    if (res.code === 200) {
      teacherList.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取教师列表失败')
  }
}

const fetchClassroomList = async () => {
  try {
    const res = await getAllClassrooms()
    if (res.code === 200) {
      classroomList.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取教室列表失败')
  }
}

const handleCourseChange = (courseId) => {
  const course = courseList.value.find(c => c.id === courseId)
  if (course && course.teacherId) {
    formData.teacherId = course.teacherId
  }
}

const resetSearch = () => {
  searchForm.courseId = null
  searchForm.teacherId = null
  searchForm.weekday = null
  currentPage.value = 1
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    courseId: null,
    teacherId: null,
    classroomId: null,
    weekday: null,
    startSection: 1,
    endSection: 2,
    startWeek: 1,
    endWeek: 16,
    semester: '2024-2025-2',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

const checkConflict = async () => {
  if (formData.startSection > formData.endSection) {
    ElMessage.warning('开始节次不能大于结束节次')
    return
  }

  try {
    const res = await checkScheduleConflict(formData)
    if (res.code === 200) {
      if (res.data && res.data.length > 0) {
        ElMessage.warning('存在排课冲突！请检查教师和教室时间')
      } else {
        ElMessage.success('无冲突，可以排课')
      }
    }
  } catch (e) {
    ElMessage.error('检查冲突失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (formData.startSection > formData.endSection) {
    ElMessage.warning('开始节次不能大于结束节次')
    return
  }

  if (formData.startWeek > formData.endWeek) {
    ElMessage.warning('开始周不能大于结束周')
    return
  }

  submitting.value = true
  try {
    let res
    if (isEdit.value) {
      res = await updateSchedule(formData)
    } else {
      res = await addSchedule(formData)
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
    await ElMessageBox.confirm('确定要删除该排课吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    const res = await deleteSchedule(row.id)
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
  fetchCourseList()
  fetchTeacherList()
  fetchClassroomList()
})
</script>

<style scoped lang="scss">
.schedule-manage {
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
