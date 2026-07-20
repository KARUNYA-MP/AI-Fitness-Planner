const API_BASE = '/api';

const api = {
    async request(url, options = {}) {
        const { silent = false, ...fetchOptions } = options;

        fetchOptions.headers = {
            'Content-Type': 'application/json',
            ...fetchOptions.headers
        };
        fetchOptions.credentials = 'include';
        
        try {
            const response = await fetch(`${API_BASE}${url}`, fetchOptions);
            const data = await response.json().catch(() => ({}));
            
            if (!response.ok) {
                const errorMessage = data.error || data.message || `Request failed with status ${response.status}`;
                throw new Error(errorMessage);
            }
            return data;
        } catch (error) {
            if (!silent) {
                console.error(`API Error on ${url}:`, error);
            }
            throw error;
        }
    },

    register(username, email, password) {
        return this.request('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ username, email, password })
        });
    },

    login(username, password) {
        return this.request('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
    },

    googleLogin(idToken) {
        return this.request('/auth/google', {
            method: 'POST',
            body: JSON.stringify({ idToken })
        });
    },

    getGoogleClientId() {
        return this.request('/auth/google-client-id', { silent: true });
    },

    logout() {
        return this.request('/auth/logout', { method: 'POST' });
    },

    getCurrentUser() {
        return this.request('/auth/current-user', { silent: true });
    },

    forgotPassword(email) {
        return this.request('/auth/forgot-password', {
            method: 'POST',
            body: JSON.stringify({ email })
        });
    },

    resetPassword(token, newPassword) {
        return this.request('/auth/reset-password', {
            method: 'POST',
            body: JSON.stringify({ token, newPassword })
        });
    },

    getProfile() {
        return this.request('/profile');
    },

    saveProfile(profileData) {
        return this.request('/profile', {
            method: 'POST',
            body: JSON.stringify(profileData)
        });
    },

    getFitnessPlan() {
        return this.request('/fitness-plan');
    },

    getLogs() {
        return this.request('/daily-log');
    },

    getTodayLog() {
        return this.request('/daily-log/today');
    },

    getLogsRange(startDate, endDate) {
        return this.request(`/daily-log/range?startDate=${startDate}&endDate=${endDate}`);
    },

    saveLog(logData) {
        return this.request('/daily-log', {
            method: 'POST',
            body: JSON.stringify(logData)
        });
    },

    getChatHistory() {
        return this.request('/chat');
    },

    sendMessage(message) {
        return this.request('/chat', {
            method: 'POST',
            body: JSON.stringify({ message })
        });
    },

    getMonthlyReport() {
        return this.request('/report/monthly');
    }
};
