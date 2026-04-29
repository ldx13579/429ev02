import request from '@/utils/request'

export function getMyCourses() {
  return request.get('/teacher/my-courses')
}

export function getMySchedules() {
  return request.get('/teacher/my-schedules')
}

export function getCourseStudents(courseId) {
  return request.get(`/teacher/course-students/${courseId}`)
}

export function saveGrade(data) {
  return request.post('/teacher/grade/save', data)
}

export function submitGrades(courseId) {
  return request.post(`/teacher/grade/submit/${courseId}`)
}

export function getCourseGrades(courseId) {
  return request.get(`/teacher/grade/course/${courseId}`)
}

export function getStudentsForAttendance(courseId) {
  return request.get(`/teacher/attendance/students/${courseId}`)
}

export function saveAttendance(data) {
  return request.post('/teacher/attendance/save', data)
}

export function batchSaveAttendance(data) {
  return request.post('/teacher/attendance/batch-save', data)
}

export function getAttendanceList(params) {
  return request.get('/teacher/attendance/list', { params })
}

export function getAttendanceStatistics(params) {
  return request.get('/teacher/attendance/statistics', { params })
}

export function getAttendanceByScheduleAndDate(params) {
  return request.get('/teacher/attendance/by-schedule-date', { params })
}
