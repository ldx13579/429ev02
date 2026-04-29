import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'select-course',
        name: 'SelectCourse',
        component: () => import('@/views/student/SelectCourse.vue'),
        meta: { title: '学生选课', requiresAuth: true, roles: ['STUDENT'] }
      },
      {
        path: 'my-courses',
        name: 'MyCourses',
        component: () => import('@/views/student/MyCourses.vue'),
        meta: { title: '我的课程', requiresAuth: true, roles: ['STUDENT'] }
      },
      {
        path: 'my-grades',
        name: 'MyGrades',
        component: () => import('@/views/student/MyGrades.vue'),
        meta: { title: '成绩查询', requiresAuth: true, roles: ['STUDENT'] }
      },
      {
        path: 'grade-input',
        name: 'GradeInput',
        component: () => import('@/views/teacher/GradeInput.vue'),
        meta: { title: '成绩录入', requiresAuth: true, roles: ['TEACHER'] }
      },
      {
        path: 'attendance-manage',
        name: 'AttendanceManage',
        component: () => import('@/views/teacher/AttendanceManage.vue'),
        meta: { title: '考勤管理', requiresAuth: true, roles: ['TEACHER'] }
      },
      {
        path: 'attendance-report',
        name: 'AttendanceReport',
        component: () => import('@/views/teacher/AttendanceReport.vue'),
        meta: { title: '考勤报表', requiresAuth: true, roles: ['TEACHER'] }
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'course-manage',
        name: 'CourseManage',
        component: () => import('@/views/admin/CourseManage.vue'),
        meta: { title: '课程管理', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'schedule-manage',
        name: 'ScheduleManage',
        component: () => import('@/views/admin/ScheduleManage.vue'),
        meta: { title: '排课管理', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'classroom-manage',
        name: 'ClassroomManage',
        component: () => import('@/views/admin/ClassroomManage.vue'),
        meta: { title: '教室管理', requiresAuth: true, roles: ['ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 教务管理系统` : '教务管理系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }
  
  if (to.meta.roles && to.meta.roles.length > 0) {
    if (!userStore.userInfo) {
      try {
        await userStore.getUserInfo()
      } catch (e) {
        next('/login')
        return
      }
    }
    
    if (!to.meta.roles.includes(userStore.userInfo.role)) {
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
