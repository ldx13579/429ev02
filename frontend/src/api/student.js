import request from '@/utils/request'

export function getAvailableCourses() {
  return request.get('/student/courses')
}

export function getSelectTimeStatus() {
  return request.get('/student/select-time-status')
}

export function selectCourse(courseId) {
  return request.post(`/student/select-course/${courseId}`)
}

export function dropCourse(courseId) {
  return request.post(`/student/drop-course/${courseId}`)
}

export function getMyCourses() {
  return request.get('/student/my-courses')
}

export function getMyGrades() {
  return request.get('/student/grades')
}
