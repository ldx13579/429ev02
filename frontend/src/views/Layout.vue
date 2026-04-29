<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside">
      <div class="logo">
        <el-icon :size="28"><OfficeBuilding /></el-icon>
        <span v-show="!isCollapse">教务管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>

        <el-sub-menu v-if="userStore.isStudent()" index="student">
          <template #title>
            <el-icon><Reading /></el-icon>
            <span>学生功能</span>
          </template>
          <el-menu-item index="/select-course">学生选课</el-menu-item>
          <el-menu-item index="/my-courses">我的课程</el-menu-item>
          <el-menu-item index="/my-grades">成绩查询</el-menu-item>
        </el-sub-menu>

        <el-sub-menu v-if="userStore.isTeacher()" index="teacher">
          <template #title>
            <el-icon><User /></el-icon>
            <span>教师功能</span>
          </template>
          <el-menu-item index="/grade-input">成绩录入</el-menu-item>
          <el-menu-item index="/attendance-manage">考勤管理</el-menu-item>
          <el-menu-item index="/attendance-report">考勤报表</el-menu-item>
        </el-sub-menu>

        <el-sub-menu v-if="userStore.isAdmin()" index="admin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/user-manage">用户管理</el-menu-item>
          <el-menu-item index="/course-manage">课程管理</el-menu-item>
          <el-menu-item index="/schedule-manage">排课管理</el-menu-item>
          <el-menu-item index="/classroom-manage">教室管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              {{ userStore.userInfo?.name || '用户' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100%;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: bold;
    border-bottom: 1px solid #3a4a5c;

    span {
      margin-left: 10px;
    }
  }

  .el-menu {
    border-right: none;
  }
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;

  .header-left {
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      padding: 5px 10px;
      border-radius: 4px;

      &:hover {
        background: #f0f0f0;
      }
    }
  }

  .header-right {
    .user-info {
      cursor: pointer;
      display: flex;
      align-items: center;
      padding: 0 10px;
    }
  }
}

.main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
