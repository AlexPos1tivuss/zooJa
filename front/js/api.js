const API = {
    async request(url, options = {}) {
        try {
            const response = await fetch(url, {
                ...options,
                headers: {
                    'Content-Type': 'application/json',
                    ...options.headers
                }
            });
            
            if (response.ok) {
                return await response.json();
            } else {
                const error = await response.json();
                throw new Error(error.error || 'Request failed');
            }
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },
    
    async get(url) {
        return this.request(url);
    },
    
    async post(url, data) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },
    
    async put(url, data) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },
    
    async delete(url) {
        return this.request(url, {
            method: 'DELETE'
        });
    },
    
    auth: {
        async login(username, password) {
            return API.post('/api/auth/login', { username, password });
        },
        
        async register(userData) {
            return API.post('/api/auth/register', userData);
        },
        
        async logout() {
            return API.post('/api/auth/logout');
        },
        
        async checkAuth() {
            return API.get('/api/auth/check');
        }
    },
    
    products: {
        async getAll() {
            return API.get('/api/products/');
        },
        
        async getById(id) {
            return API.get(`/api/products/${id}`);
        }
    },
    
    cart: {
        async get() {
            return API.get('/api/cart/');
        },
        
        async add(productId, quantity = 1) {
            return API.post('/api/cart/', { productId, quantity });
        },
        
        async update(productId, quantity) {
            return API.put('/api/cart/', { productId, quantity });
        },
        
        async remove(productId) {
            return API.delete(`/api/cart/${productId}`);
        },
        
        async clear() {
            return API.delete('/api/cart/clear');
        }
    },
    
    orders: {
        async create() {
            return API.post('/api/orders/');
        },
        
        async getAll() {
            return API.get('/api/orders/');
        }
    },
    
    profile: {
        async get() {
            return API.get('/api/profile/');
        },
        
        async update(userData) {
            return API.put('/api/profile/', userData);
        }
    },
    
    admin: {
        async getOrders() {
            return API.get('/api/admin/orders');
        },
        
        async getStatistics() {
            return API.get('/api/admin/statistics');
        },
        
        async getProducts() {
            return API.get('/api/admin/products');
        },
        
        async createProduct(product) {
            return API.post('/api/admin/products', product);
        },
        
        async updateProduct(id, product) {
            return API.put(`/api/admin/products/${id}`, product);
        },
        
        async deleteProduct(id) {
            return API.delete(`/api/admin/products/${id}`);
        },
        
        async restock(productId, quantity, cost) {
            return API.post('/api/admin/restock', { productId, quantity, cost });
        }
    }
};
