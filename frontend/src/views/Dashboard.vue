<template>
  <div class="dashboard">
    <el-card class="welcome-card">
      <h2>欢迎使用教务管理系统</h2>
      <p>当前用户：{{ userStore.userInfo?.name }}</p>
      <p>角色：{{ roleName }}</p>
      <p>院系：{{ userStore.userInfo?.department || '-' }}</p>
    </el-card>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-if="userStore.isStudent()">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon"><Reading /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ myCourses.length }}</div>
              <div class="stat-label">已选课程</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6" v-if="userStore.isStudent()">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon"><Trophy /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ gpa.toFixed(2) }}</div>
              <div class="stat-label">平均绩点</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6" v-if="userStore.isTeacher()">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon"><Notebook /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ teacherCourses.length }}</div>
              <div class="stat-label">教授课程</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6" v-if="userStore.isTeacher()">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon"><Calendar /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ schedules.length }}</div>
              <div class="stat-label">排课数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card v-if="userStore.isStudent()" class="section-card">
      <template #header>
        <span>我的课程</span>
      </template>
      <el-table :data="myCourses" stripe>
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="credits" label="学分" width="80" />
        <el-table-column prop="teacherName" label="授课教师" width="120" />
        <el-table-column prop="selectTime" label="选课时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.selectTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="userStore.isTeacher()" class="section-card">
      <template #header>
        <span>我的课程</span>
      </template>
      <el-table :data="teacherCourses" stripe>
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="credits" label="学分" width="80" />
        <el-table-column prop="selectedCount" label="已选人数" width="100" />
        <el-table-column prop="maxStudents" label="最大人数" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '开放' : '关闭' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="userStore.isTeacher()" class="section-card">
      <template #header>
        <span>我的课表</span>
      </template>
      <el-table :data="schedules" stripe>
        <el-table-column prop="courseName" label="课程名称" />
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
        <el-table-column prop="classroomName" label="教室" />
        <el-table-column label="周次" width="120">
          <template #default="scope">
            第{{ scope.row.startWeek }}-{{ scope.row.endWeek }}周
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyCourses, getMyGrades } from '@/api/student'
import { getMyCourses as getTeacherCoursesApi, getMySchedules } from '@/api/teacher'
import dayjs from 'dayjs'

const userStore = useUserStore()

const myCourses = ref([])
const gpa = ref(0)
const teacherCourses = ref([])
const schedules = ref([])

const roleName = computed(() => {
  const roleMap = {
    'STUDENT': '学生',
    'TEACHER': '教师',
    'ADMIN': '管理员'
  }
  return roleMap[userStore.userInfo?.role] || userStore.userInfo?.role
})

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getWeekdayName = (weekday) => {
  const names = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return names[weekday] || '-'
}

const loadStudentData = async () => {
  try {
    const coursesRes = await getMyCourses()
    if (coursesRes.code === 200) {
      myCourses.value = coursesRes.data
    }
  } catch (e) {}

  try {
    const gradesRes = await getMyGrades()
    if (gradesRes.code === 200) {
      gpa.value = gradesRes.data.gpa || 0
    }
  } catch (e) {}
}

const loadTeacherData = async () => {
  try {
    const coursesRes = await getTeacherCoursesApi()
    if (coursesRes.code === 200) {
      teacherCourses.value = coursesRes.data
    }
  } catch (e) {}

  try {
    const schedulesRes = await getMySchedules()
    if (schedulesRes.code === 200) {
      schedules.value = schedulesRes.data
    }
  } catch (e) {}
}

onMounted(() => {
  if (userStore.isStudent()) {
    loadStudentData()
  } else if (userStore.isTeacher()) {
    loadTeacherData()
  }
})
</script>

<style scoped lang="scss">
.dashboard {
  .welcome-card {
    margin-bottom: 20px;
    text-align: center;

    h2 {
      margin-bottom: 10px;
      color: #409eff;
    }

    p {
      color: #606266;
      margin: 5px 0;
    }
  }

  .stats-row {
    margin-bottom: 20px;
  }

  .stat-card {
    :deep(.el-card__body) {
      padding: 20px;
    }

    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        margin-right: 20px;
        color: #409eff;
      }

      .stat-info {
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }

  .section-card {
    margin-top: 20px;
  }
}
</style>
