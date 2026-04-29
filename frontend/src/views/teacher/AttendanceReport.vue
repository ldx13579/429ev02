<template>
  <div class="attendance-report">
    <el-card>
      <template #header>
        <span>考勤报表</span>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="选择课程"
            style="width: 250px"
            clearable
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchStatistics">统计</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="20" class="stats-row" v-if="statistics">
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">总考勤次数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-value text-success">{{ statistics.present }}</div>
              <div class="stat-label">出勤</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-value text-danger">{{ statistics.absent }}</div>
              <div class="stat-label">缺勤</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="stat-item">
              <div class="stat-value text-info">{{ statistics.attendanceRate }}%</div>
              <div class="stat-label">出勤率</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-table
        :data="attendanceList"
        stripe
        v-loading="loading"
        style="margin-top: 20px"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="attendanceDate" label="考勤日期" width="120" />
        <el-table-column label="星期" width="80">
          <template #default="scope">
            {{ getWeekdayName(scope.row.weekday) }}
          </template>
        </el-table-column>
        <el-table-column label="节次" width="80">
          <template #default="scope">
            第{{ scope.row.section }}节
          </template>
        </el-table-column>
        <el-table-column prop="status" label="考勤状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchAttendanceList"
        @current-change="fetchAttendanceList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyCourses, getAttendanceList, getAttendanceStatistics } from '@/api/teacher'

const loading = ref(false)
const courseList = ref([])
const attendanceList = ref([])
const statistics = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = ref({
  courseId: null,
  startDate: null,
  endDate: null
})

const getWeekdayName = (weekday) => {
  const names = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return names[weekday] || '-'
}

const getStatusType = (status) => {
  const typeMap = {
    'PRESENT': 'success',
    'ABSENT': 'danger',
    'LATE': 'warning',
    'LEAVE': 'info'
  }
  return typeMap[status] || ''
}

const getStatusText = (status) => {
  const textMap = {
    'PRESENT': '出勤',
    'ABSENT': '缺勤',
    'LATE': '迟到',
    'LEAVE': '请假'
  }
  return textMap[status] || status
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

const fetchStatistics = async () => {
  if (!searchForm.value.courseId) {
    ElMessage.warning('请选择课程')
    return
  }

  try {
    const params = {
      courseId: searchForm.value.courseId,
      startDate: searchForm.value.startDate,
      endDate: searchForm.value.endDate
    }
    const res = await getAttendanceStatistics(params)
    if (res.code === 200) {
      statistics.value = res.data
    }
  } catch (e) {
    ElMessage.error('获取统计数据失败')
  }

  fetchAttendanceList()
}

const fetchAttendanceList = async () => {
  if (!searchForm.value.courseId) return

  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      courseId: searchForm.value.courseId,
      startDate: searchForm.value.startDate,
      endDate: searchForm.value.endDate
    }
    const res = await getAttendanceList(params)
    if (res.code === 200) {
      attendanceList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('获取考勤列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCourseList()
})
</script>

<style scoped lang="scss">
.attendance-report {
  .search-form {
    margin-bottom: 20px;
  }

  .stats-row {
    margin-bottom: 20px;
  }

  .stat-item {
    text-align: center;

    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #303133;
    }

    .stat-label {
      font-size: 14px;
      color: #909399;
      margin-top: 10px;
    }

    .text-success {
      color: #67c23a;
    }

    .text-danger {
      color: #f56c6c;
    }

    .text-info {
      color: #409eff;
    }
  }
}
</style>
