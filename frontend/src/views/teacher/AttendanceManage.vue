<template>
  <div class="attendance-manage">
    <el-card>
      <template #header>
        <span>考勤管理</span>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="选择课程"
            style="width: 250px"
            clearable
            @change="fetchStudents"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排课">
          <el-select
            v-model="searchForm.scheduleId"
            placeholder="选择排课"
            style="width: 250px"
            clearable
          >
            <el-option
              v-for="schedule in scheduleList"
              :key="schedule.id"
              :label="`${getWeekdayName(schedule.weekday)} 第${schedule.startSection}-${schedule.endSection}节`"
              :value="schedule.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.attendanceDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="节次">
          <el-select v-model="searchForm.section" placeholder="选择节次" style="width: 120px">
            <el-option v-for="i in 10" :key="i" :label="`第${i}节`" :value="i" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchAttendance">查询</el-button>
        </el-form-item>
      </el-form>

      <div v-if="studentList.length > 0" class="attendance-table">
        <el-table :data="studentList" stripe v-loading="loading">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="studentName" label="学生姓名" width="120" />
          <el-table-column prop="username" label="学号" width="150">
            <template #default="scope">
              {{ scope.row.username || scope.row.studentId }}
            </template>
          </el-table-column>
          <el-table-column label="考勤状态" width="200">
            <template #default="scope">
              <el-radio-group v-model="scope.row.status" size="small">
                <el-radio value="PRESENT">出勤</el-radio>
                <el-radio value="ABSENT">缺勤</el-radio>
                <el-radio value="LATE">迟到</el-radio>
                <el-radio value="LEAVE">请假</el-radio>
              </el-radio-group>
            </template>
          </el-table-column>
          <el-table-column label="备注">
            <template #default="scope">
              <el-input
                v-model="scope.row.remark"
                placeholder="备注"
                size="small"
                clearable
              />
            </template>
          </el-table-column>
        </el-table>

        <div class="action-buttons" style="margin-top: 20px">
          <el-button type="primary" @click="batchSaveAttendance" :loading="saving">
            批量保存考勤
          </el-button>
          <el-button @click="markAllPresent">全部标记出勤</el-button>
          <el-button @click="markAllAbsent">全部标记缺勤</el-button>
        </div>
      </div>

      <el-empty v-else description="请先选择课程并查询" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyCourses, getMySchedules, getStudentsForAttendance, getAttendanceByScheduleAndDate, batchSaveAttendance } from '@/api/teacher'
import dayjs from 'dayjs'

const loading = ref(false)
const saving = ref(false)
const courseList = ref([])
const scheduleList = ref([])
const studentList = ref([])

const searchForm = ref({
  courseId: null,
  scheduleId: null,
  attendanceDate: dayjs().format('YYYY-MM-DD'),
  section: 1
})

const getWeekdayName = (weekday) => {
  const names = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return names[weekday] || '-'
}

const fetchCourseList = async () => {
  try {
    const res = await getMyCourses()
    if (res.code === 200) {
      courseList.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取课程列表失败')
  }
}

const fetchScheduleList = async () => {
  try {
    const res = await getMySchedules()
    if (res.code === 200) {
      scheduleList.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取排课列表失败')
  }
}

const fetchStudents = async () => {
  if (!searchForm.value.courseId) {
    studentList.value = []
    return
  }

  loading.value = true
  try {
    const res = await getStudentsForAttendance(searchForm.value.courseId)
    if (res.code === 200) {
      studentList.value = res.data.map(item => ({
        ...item,
        status: 'PRESENT',
        remark: ''
      }))
    }
  } catch (e) {
    ElMessage.error('获取学生列表失败')
  } finally {
    loading.value = false
  }
}

const fetchAttendance = async () => {
  if (!searchForm.value.scheduleId || !searchForm.value.attendanceDate) {
    ElMessage.warning('请选择排课和日期')
    return
  }

  loading.value = true
  try {
    const params = {
      scheduleId: searchForm.value.scheduleId,
      attendanceDate: searchForm.value.attendanceDate
    }
    const res = await getAttendanceByScheduleAndDate(params)
    if (res.code === 200 && res.data.length > 0) {
      studentList.value = res.data
    } else if (searchForm.value.courseId) {
      await fetchStudents()
    }
  } catch (e) {
    ElMessage.error('获取考勤记录失败')
  } finally {
    loading.value = false
  }
}

const markAllPresent = () => {
  studentList.value.forEach(item => {
    item.status = 'PRESENT'
  })
}

const markAllAbsent = () => {
  studentList.value.forEach(item => {
    item.status = 'ABSENT'
  })
}

const batchSaveAttendance = async () => {
  if (!searchForm.value.scheduleId || !searchForm.value.attendanceDate) {
    ElMessage.warning('请选择排课和日期')
    return
  }

  if (!searchForm.value.section) {
    ElMessage.warning('请选择节次')
    return
  }

  const currentSchedule = scheduleList.value.find(s => s.id === searchForm.value.scheduleId)
  const weekday = currentSchedule?.weekday || dayjs(searchForm.value.attendanceDate).day() || 7

  const attendanceList = studentList.value.map(item => ({
    scheduleId: searchForm.value.scheduleId,
    studentId: item.studentId,
    courseId: searchForm.value.courseId,
    teacherId: item.teacherId,
    attendanceDate: searchForm.value.attendanceDate,
    weekday: weekday,
    section: searchForm.value.section,
    status: item.status,
    remark: item.remark
  }))

  saving.value = true
  try {
    const res = await batchSaveAttendance(attendanceList)
    if (res.code === 200) {
      ElMessage.success('考勤保存成功')
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchCourseList()
  fetchScheduleList()
})
</script>

<style scoped lang="scss">
.attendance-manage {
  .search-form {
    margin-bottom: 20px;
  }

  .action-buttons {
    display: flex;
    gap: 10px;
  }
}
</style>
