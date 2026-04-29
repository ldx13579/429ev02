import request from '@/utils/request'

export function getUserList(params) {
  return request.get('/admin/users', { params })
}

export function getUserById(id) {
  return request.get(`/admin/users/${id}`)
}

export function addUser(data) {
  return request.post('/admin/users', data)
}

export function updateUser(data) {
  return request.put('/admin/users', data)
}

export function deleteUser(id) {
  return request.delete(`/admin/users/${id}`)
}

export function resetPassword(id) {
  return request.post(`/admin/users/reset-password/${id}`)
}

export function getCourseList(params) {
  return request.get('/admin/courses', { params })
}

export function getCourseById(id) {
  return request.get(`/admin/courses/${id}`)
}

export function addCourse(data) {
  return request.post('/admin/courses', data)
}

export function updateCourse(data) {
  return request.put('/admin/courses', data)
}

export function deleteCourse(id) {
  return request.delete(`/admin/courses/${id}`)
}

export function getScheduleList(params) {
  return request.get('/admin/schedules', { params })
}

export function getScheduleById(id) {
  return request.get(`/admin/schedules/${id}`)
}

export function addSchedule(data) {
  return request.post('/admin/schedules', data)
}

export function updateSchedule(data) {
  return request.put('/admin/schedules', data)
}

export function deleteSchedule(id) {
  return request.delete(`/admin/schedules/${id}`)
}

export function checkScheduleConflict(data) {
  return request.post('/admin/schedules/check-conflict', data)
}

export function getAllTeachers() {
  return request.get('/admin/teachers/all')
}

export function getAllClassrooms() {
  return request.get('/admin/classrooms/all')
}

export function getClassroomList(params) {
  return request.get('/admin/classrooms', { params })
}

export function addClassroom(data) {
  return request.post('/admin/classrooms', data)
}

export function updateClassroom(data) {
  return request.put('/admin/classrooms', data)
}

export function deleteClassroom(id) {
  return request.delete(`/admin/classrooms/${id}`)
}
