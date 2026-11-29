import axios from 'axios'

const api = axios.create({
  baseURL: 'https://marketgrid-gateway.onrender.com',
  headers: {
    'Content-Type': 'application/json',
  },
})

function getToken() {
  return localStorage.getItem('token')
}

function addAuthorizationHeader(config) {
  const token = getToken()

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
}

api.interceptors.request.use(addAuthorizationHeader)

export default api