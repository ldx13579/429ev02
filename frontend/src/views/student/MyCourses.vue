<template>
  <div class="my-courses">
    <el-card>
      <template #header>
        <span>我的课程</span>
      </template>

      <el-table :data="courseList" stripe v-loading="loading">
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="credits" label="学分" width="80" />
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column prop="selectTime" label="选课时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.selectTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button
              type="danger"
              size="small"
              :disabled="!inSelectTime"
              @click="handleDropCourse(scope.row)"
            >
              退课
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="courseList.length === 0 && !loading" description="暂无已选课程" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyCourses, dropCourse, getSelectTimeStatus } from '@/api/student'
import dayjs from 'dayjs'

const loading = ref(false)
const courseList = ref([])
const inSelectTime = ref(false)

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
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
    const res = await getMyCourses()
    if (res.code === 200) {
      courseList.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

const handleDropCourse = async (course) => {
  if (!inSelectTime.value) {
    ElMessage.warning('当前不在退课时间范围内')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要退选课程 "${course.courseName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await dropCourse(course.courseId)
    if (res.code === 200) {
      ElMessage.success(res.message)
      fetchData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('退课失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSelectTimeStatus()
  fetchData()
})
</script>

<style scoped lang="scss">
.my-courses {
}
</style>
