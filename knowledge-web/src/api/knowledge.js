import axios from 'axios';

// 创建统一的 Axios 实例，指向网关 8080
const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000
});

// 🌟 请求拦截器：每次发请求前，自动去 localStorage 找 Token，带在头上
request.interceptors.request.use(config => {
    const token = localStorage.getItem('industrial_token');
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`; // 标准的 Bearer Token 格式
    }
    return config;
}, error => {
    return Promise.reject(error);
});

// --- Auth 相关接口 ---
export const loginApi = (data) => {
    return request.post('/api/auth/login', data);
};

// --- Knowledge 相关接口 ---
export const searchByTitle = (title) => request.get('/api/knowledge/search/title', { params: { title } });
export const searchByMetadata = (metadata) => request.get('/api/knowledge/search/metadata', { params: { metadata } });
export const addKnowledge = (data) => request.post('/knowledge/add', data);
export const updateKnowledge = (data) => request.put('/knowledge/update', data);
export const deleteKnowledge = (id) => request.delete(`/knowledge/delete/${id}`);

// --- 【新增】上传文件并自动分块接口 ---
export const uploadKnowledge = (formData) => {
    return request.post('/knowledge/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    });
};