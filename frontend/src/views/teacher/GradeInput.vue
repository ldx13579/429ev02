<template>
  <div class="grade-input">
    <el-card>
      <template #header>
        <div class="header-actions">
          <span>成绩录入</span>
          <el-select
            v-model="selectedCourse"
            placeholder="选择课程"
            style="width: 250px; margin-left: 20px"
            @change="fetchCourseStudents"
            clearable
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </div>
      </template>

      <div v-if="selectedCourse" class="grade-form">
        <el-table :data="studentList" stripe v-loading="loading">
          <el-table-column prop="studentName" label="学生姓名" width="120" />
          <el-table-column prop="username" label="学号" width="150">
            <template #default="scope">
              {{ scope.row.username || scope.row.studentId }}
            </template>
          </el-table-column>
          <el-table-column label="平时成绩(40%)" width="150">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.dailyScore"
                :min="0"
                :max="100"
                :precision="1"
                size="small"
                controls-position="right"
              />
            </template>
          </el-table-column>
          <el-table-column label="期末成绩(60%)" width="150">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.finalScore"
                :min="0"
                :max="100"
                :precision="1"
                size="small"
                controls-position="right"
              />
            </template>
          </el-table-column>
          <el-table-column label="总评成绩" width="120">
            <template #default="scope">
              <span :class="{ passed: calculateTotal(scope.row) >= 60, failed: calculateTotal(scope.row) < 60 && calculateTotal(scope.row) != null }">
                {{ formatScore(calculateTotal(scope.row)) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="绩点" width="80">
            <template #default="scope">
              {{ formatScore(calculateGPA(scope.row)) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="primary" size="small" @click="saveSingleGrade(scope.row)">
                保存
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="action-buttons" style="margin-top: 20px">
          <el-button type="primary" @click="saveAllGrades" :loading="saving">
            批量保存
          </el-button>
          <el-button type="success" @click="handleSubmitGrades" :disabled="!hasSavedGrades()">
            提交成绩
          </el-button>
        </div>
      </div>

      <el-empty v-else description="请先选择课程" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyCourses, getCourseStudents, saveGrade, submitGrades, getCourseGrades } from '@/api/teacher'

const loading = ref(false)
const saving = ref(false)
const courseList = ref([])
const selectedCourse = ref(null)
const studentList = ref([])

const calculateTotal = (row) => {
  if (row.dailyScore == null && row.finalScore == null) return null
  const daily = row.dailyScore || 0
  const final = row.finalScore || 0
  return Math.round((daily * 0.4 + final * 0.6) * 100) / 100
}

const calculateGPA = (row) => {
  const total = calculateTotal(row)
  if (total == null) return null
  if (total >= 90) return 4.0
  if (total >= 85) return 3.7
  if (total >= 82) return 3.3
  if (total >= 78) return 3.0
  if (total >= 75) return 2.7
  if (total >= 72) return 2.3
  if (total >= 68) return 2.0
  if (total >= 66) return 1.7
  if (total >= 64) return 1.3
  if (total >= 60) return 1.0
  return 0.0
}

const formatScore = (score) => {
  if (score == null) return '-'
  return score.toFixed(1)
}

const hasSavedGrades = () => {
  return studentList.value.some(row => row.dailyScore != null || row.finalScore != null)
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

const fetchCourseStudents = async () => {
  if (!selectedCourse.value) return

  loading.value = true
  try {
    const studentsRes = await getCourseStudents(selectedCourse.value)
    const gradesRes = await getCourseGrades(selectedCourse.value)

    if (studentsRes.code === 200) {
      studentList.value = studentsRes.data.map(student => {
        const grade = gradesRes.code === 200 ? gradesRes.data.find(g => g.studentId === student.studentId) : null
        return {
          ...student,
          dailyScore: grade?.dailyScore,
          finalScore: grade?.finalScore
        }
      })
    }
  } catch (e) {
    ElMessage.error('获取学生列表失败')
  } finally {
    loading.value = false
  }
}

const saveSingleGrade = async (row) => {
  if (row.dailyScore == null && row.finalScore == null) {
    ElMessage.warning('请至少输入一项成绩')
    return
  }

  const data = {
    studentCourseId: row.id,
    studentId: row.studentId,
    courseId: selectedCourse.value,
    dailyScore: row.dailyScore,
    finalScore: row.finalScore
  }

  try {
    const res = await saveGrade(data)
    if (res.code === 200) {
      ElMessage.success(res.message)
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const saveAllGrades = async () => {
  const studentsToSave = studentList.value.filter(row => row.dailyScore != null || row.finalScore != null)
  if (studentsToSave.length === 0) {
    ElMessage.warning('没有需要保存的成绩')
    return
  }

  saving.value = true
  let successCount = 0

  for (const row of studentsToSave) {
    const data = {
      studentCourseId: row.id,
      studentId: row.studentId,
      courseId: selectedCourse.value,
      dailyScore: row.dailyScore,
      finalScore: row.finalScore
    }

    try {
      const res = await saveGrade(data)
      if (res.code === 200) {
        successCount++
      }
    } catch (e) {}
  }

  saving.value = false
  if (successCount === studentsToSave.length) {
    ElMessage.success('全部保存成功')
  } else {
    ElMessage.warning(`成功保存 ${successCount}/${studentsToSave.length} 条`)
  }
}

const handleSubmitGrades = async () => {
  try {
    await ElMessageBox.confirm('提交后成绩将不可修改，确定要提交吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    const res = await submitGrades(selectedCourse.value)
    if (res.code === 200) {
      ElMessage.success('成绩提交成功')
    } else {
      ElMessage.error(res.message)
    }
  } catch (e) {
    ElMessage.error('提交失败')
  }
}

onMounted(() => {
  fetchCourseList()
})
</script>

<style scoped lang="scss">
.grade-input {
  .header-actions {
    display: flex;
    align-items: center;
  }

  .passed {
    color: #67c23a;
    font-weight: bold;
  }

  .failed {
    color: #f56c6c;
    font-weight: bold;
  }

  .action-buttons {
    display: flex;
    gap: 10px;
  }
}
</style>
