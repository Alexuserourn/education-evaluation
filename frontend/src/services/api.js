import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api',  // Spring Boot 后端 API 地址
    headers: {
        'Content-Type': 'application/json'
    }
});

export default api;
