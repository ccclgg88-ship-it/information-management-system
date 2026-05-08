import axios from 'axios'

// 自动适配当前访问的主机名
const baseURL = window.location.hostname === 'localhost' 
    ? 'http://localhost:8081/api'
    : `http://${window.location.hostname}:8081/api`

const api = axios.create({
    baseURL: baseURL,
    timeout: 10000
})

export default api
