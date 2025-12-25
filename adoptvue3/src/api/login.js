import axios from 'axios'

// 登录API
export const login = (username, password) => {
  return axios.post('/auth/login', {
    username,
    password
  })
}

// 获取用户信息API
export const getUserInfo = () => {
  return axios.get('/auth/user')
}

export const register = (username, password) => {
  return axios.post('/auth/register', {
    username,
    password
  })
}