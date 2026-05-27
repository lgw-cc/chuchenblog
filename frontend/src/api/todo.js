import request from '@/utils/request'

// 管理员 API
export function getTodoPage(params) {
  return request.get('/admin/todo', { params })
}

export function getTodoById(id) {
  return request.get(`/admin/todo/${id}`)
}

export function getTodosByDate(date) {
  return request.get(`/admin/todo/date/${date}`)
}

export function getTodosByMonth(year, month) {
  return request.get(`/admin/todo/month/${year}/${month}`)
}

export function addTodo(data) {
  return request.post('/admin/todo', data)
}

export function updateTodo(id, data) {
  return request.put(`/admin/todo/${id}`, data)
}

export function deleteTodo(id) {
  return request.delete(`/admin/todo/${id}`)
}

export function toggleTodoComplete(id) {
  return request.put(`/admin/todo/${id}/toggle`)
}
