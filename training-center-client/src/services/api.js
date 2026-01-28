import axios from 'axios';

const API_BASE_URL = '/api';

const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
    withCredentials: true,
});

export const courseService = {
    getAll: () => api.get('/cours'),
    getById: (id) => api.get(`/cours/${id}`),
};

export const authService = {
    register: (data) => api.post('/auth/register', data),
    login: (username, password) => api.post('/auth/login', { username, password }),
};

export const specialityService = {
    getAll: () => api.get('/specialites'),
};

export const studentService = {
    getAll: () => api.get('/etudiants'),
    getById: (id) => api.get(`/etudiants/${id}`),
    getByMatricule: (matricule) => api.get(`/etudiants/matricule/${matricule}`),
};

export const gradeService = {
    getStudentGrades: (studentId) => api.get(`/notes/student/${studentId}`),
    getStudentAverage: (studentId) => api.get(`/notes/student/${studentId}/average`),
};

export const enrollmentService = {
    enroll: (studentId, courseId) => api.post(`/inscriptions/enroll/${studentId}/${courseId}`),
    getStudentEnrollments: (studentId) => api.get(`/inscriptions/student/${studentId}`),
};

export const profileService = {
    get: () => api.get('/profile'),
    update: (data) => api.put('/profile', data),
    changePassword: (oldPassword, newPassword) => api.post('/profile/password', { oldPassword, newPassword }),
};

export const scheduleService = {
    getMine: () => api.get('/schedule'),
};

export default api;
