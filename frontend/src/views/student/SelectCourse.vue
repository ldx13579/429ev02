<template>
  <div class="select-course">
    <el-card>
      <template #header>
        <div class="header-actions">
          <span>可选课程列表</span>
          <el-alert
            v-if="inSelectTime"
            title="当前为选课时间，您可以进行选课"
            type="success"
            :closable="false"
            show-icon
            style="margin-left: 20px"
          />
          <el-alert
            v-else
            title="当前不在选课时间范围内，无法进行选课"
            type="warning"
            :closable="false"
            show-icon
            style="margin-left: 20px"
          />
        </div>
      </template>

      <el-table :data="courseList" stripe v-loading="loading">
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="credits" label="学分" width="80" />
        <el-table-column prop="totalHours" label="学时" width="80" />
        <el-table-column prop="department" label="开课院系" width="150" />
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column label="选课情况" width="120">
          <template #default="scope">
            <span :class="{ full: scope.row.selectedCount >= scope.row.maxStudents }">
              {{ scope.row.selectedCount }}/{{ scope.row.maxStudents }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              :disabled="!inSelectTime || scope.row.selectedCount >= scope.row.maxStudents || isSelected(scope.row.id)"
              @click="handleSelectCourse(scope.row)"
            >
              {{ isSelected(scope.row.id) ? '已选' : '选课' }}
            </el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailableCourses, selectCourse, getMyCourses, getSelectTimeStatus } from '@/api/student'

const loading = ref(false)
const courseList = ref([])
const myCourseIds = ref([])
const inSelectTime = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const isSelected = (courseId) => {
  return myCourseIds.value.includes(courseId)
}

const fetchMyCourses = async () => {
  try {
    const res = await getMyCourses()
    if (res.code === 200) {
      myCourseIds.value = res.data.map(item => item.courseId)
    }
  } catch (e) {}
}

const fetchSelectTimeStatus = async () => {
  try {
    const res = await getSelectTimeStatus()
    if (res.code === 200) {
      inSelectTime.value = res.data.inSelectTime
    }
  } catch (e) {}
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAvailableCourses()
    if (res.code === 200) {
      courseList.value = res.data
      total.value = res.data.length
    }
  } catch (e) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

const handleSelectCourse = async (course) => {
  try {
    await ElMessageBox.confirm(`确定要选择课程 "${course.courseName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await selectCourse(course.id)
    if (res.code === 200) {
      ElMessage.success(res.message)
      fetchData()
      fetchMyCourses()
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('选课失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSelectTimeStatus()
  fetchMyCourses()
  fetchData()
})
</script>

<style scoped lang="scss">
.select-course {
  .header-actions {
    display: flex;
    align-items: center;

    :deep(.el-alert) {
      height: 32px;
      line-height: 32px;
    }
  }

  .full {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
