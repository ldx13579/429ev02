<template>
  <div class="my-grades">
    <el-card class="gpa-card">
      <template #header>
        <span>成绩概览</span>
      </template>
      <div class="gpa-content">
        <div class="gpa-item">
          <div class="gpa-value">{{ gpa.toFixed(2) }}</div>
          <div class="gpa-label">平均绩点(GPA)</div>
        </div>
        <div class="gpa-item">
          <div class="gpa-value">{{ totalCredits.toFixed(1) }}</div>
          <div class="gpa-label">已修学分</div>
        </div>
        <div class="gpa-item">
          <div class="gpa-value">{{ courseCount }}</div>
          <div class="gpa-label">已修课程</div>
        </div>
      </div>
    </el-card>

    <el-card>
      <template #header>
        <span>成绩明细</span>
      </template>

      <el-table :data="gradeList" stripe v-loading="loading">
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="credits" label="学分" width="80" />
        <el-table-column prop="dailyScore" label="平时成绩" width="100">
          <template #default="scope">
            {{ scope.row.dailyScore != null ? scope.row.dailyScore : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="finalScore" label="期末成绩" width="100">
          <template #default="scope">
            {{ scope.row.finalScore != null ? scope.row.finalScore : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总评成绩" width="100">
          <template #default="scope">
            <span :class="{ passed: scope.row.isPassed === 1, failed: scope.row.isPassed === 0 }">
              {{ scope.row.totalScore != null ? scope.row.totalScore : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="绩点" width="80">
          <template #default="scope">
            {{ scope.row.gpa != null ? scope.row.gpa : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="isPassed" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.isPassed === 1 ? 'success' : 'danger'" v-if="scope.row.isPassed !== null">
              {{ scope.row.isPassed === 1 ? '及格' : '不及格' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="gradeList.length === 0 && !loading" description="暂无成绩记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyGrades } from '@/api/student'

const loading = ref(false)
const gradeList = ref([])
const gpa = ref(0)

const totalCredits = computed(() => {
  return gradeList.value.reduce((sum, item) => {
    return sum + (item.credits || 0)
  }, 0)
})

const courseCount = computed(() => {
  return gradeList.value.length
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyGrades()
    if (res.code === 200) {
      gradeList.value = res.data.grades || []
      gpa.value = res.data.gpa || 0
    }
  } catch (e) {
    ElMessage.error('获取成绩失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.my-grades {
  .gpa-card {
    margin-bottom: 20px;

    .gpa-content {
      display: flex;
      justify-content: space-around;
      padding: 20px 0;
    }

    .gpa-item {
      text-align: center;

      .gpa-value {
        font-size: 48px;
        font-weight: bold;
        color: #409eff;
      }

      .gpa-label {
        font-size: 14px;
        color: #909399;
        margin-top: 10px;
      }
    }
  }

  .passed {
    color: #67c23a;
    font-weight: bold;
  }

  .failed {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
