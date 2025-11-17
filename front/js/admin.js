document.addEventListener('DOMContentLoaded', async () => {
    await checkAuth();
    
    document.getElementById('logoutBtn').addEventListener('click', async (e) => {
        e.preventDefault();
        await API.auth.logout();
        window.location.href = 'index.html';
    });
    
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
    
    document.getElementById('addProductBtn').addEventListener('click', showAddProductModal);
    
    document.querySelector('.close').addEventListener('click', closeModal);
    
    await loadStatistics();
});

async function checkAuth() {
    try {
        const authCheck = await API.auth.checkAuth();
        if (!authCheck.authenticated || authCheck.user.role !== 'admin') {
            window.location.href = 'login.html';
        }
    } catch (error) {
        window.location.href = 'login.html';
    }
}

function switchTab(tabName) {
    document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(content => content.classList.remove('active'));
    
    event.target.classList.add('active');
    document.getElementById(tabName).classList.add('active');
    
    if (tabName === 'statistics') loadStatistics();
    if (tabName === 'products') loadProducts();
    if (tabName === 'orders') loadOrders();
}

async function loadStatistics() {
    try {
        const stats = await API.admin.getStatistics();
        
        const statsGrid = document.getElementById('statsGrid');
        statsGrid.innerHTML = `
            <div class="stat-card">
                <div class="stat-value">${stats.totalRevenue?.toFixed(2) || 0} BYN</div>
                <div class="stat-label">Выручка</div>
            </div>
            <div class="stat-card" style="background: linear-gradient(135deg, #2196F3, #1976D2);">
                <div class="stat-value">${stats.totalCosts?.toFixed(2) || 0} BYN</div>
                <div class="stat-label">Расходы</div>
            </div>
            <div class="stat-card" style="background: linear-gradient(135deg, #FF9800, #F57C00);">
                <div class="stat-value">${stats.profit?.toFixed(2) || 0} BYN</div>
                <div class="stat-label">Прибыль</div>
            </div>
            <div class="stat-card" style="background: linear-gradient(135deg, #9C27B0, #7B1FA2);">
                <div class="stat-value">${stats.totalOrders || 0}</div>
                <div class="stat-label">Заказов</div>
            </div>
        `;
        
        const topProducts = document.getElementById('topProducts');
        topProducts.innerHTML = `
            <h3 style="margin: 2rem 0 1rem;">Популярные товары</h3>
            <table>
                <thead>
                    <tr>
                        <th>Товар</th>
                        <th>Продано</th>
                    </tr>
                </thead>
                <tbody>
                    ${(stats.topProducts || []).map(p => `
                        <tr>
                            <td>${p.name}</td>
                            <td>${p.totalSold}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

async function loadProducts() {
    try {
        const products = await API.admin.getProducts();
        
        const table = document.getElementById('productsTable');
        table.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Название</th>
                        <th>Цена</th>
                        <th>Количество</th>
                        <th>Действия</th>
                    </tr>
                </thead>
                <tbody>
                    ${products.map(p => `
                        <tr>
                            <td>${p.id}</td>
                            <td>${p.name}</td>
                            <td>${p.price.toFixed(2)} BYN</td>
                            <td>${p.quantity}</td>
                            <td>
                                <button class="btn btn-secondary" onclick="showEditProductModal(${p.id})">Изменить</button>
                                <button class="btn btn-secondary" onclick="showRestockModal(${p.id}, '${p.name}')">Пополнить</button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

async function loadOrders() {
    try {
        const orders = await API.admin.getOrders();
        
        const table = document.getElementById('ordersTable');
        table.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>№</th>
                        <th>Дата</th>
                        <th>Сумма</th>
                        <th>Товары</th>
                    </tr>
                </thead>
                <tbody>
                    ${orders.map(o => `
                        <tr>
                            <td>${o.id}</td>
                            <td>${new Date(o.createdAt).toLocaleString('ru-RU')}</td>
                            <td>${o.totalPrice.toFixed(2)} BYN</td>
                            <td>
                                ${o.items.map(i => `${i.productName} (${i.quantity} шт.)`).join(', ')}
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    } catch (error) {
        console.error('Error loading orders:', error);
    }
}

function showAddProductModal() {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>Добавить товар</h2>
        <form id="productForm">
            <div class="form-group">
                <label>Название</label>
                <input type="text" id="productName" required>
            </div>
            <div class="form-group">
                <label>Описание</label>
                <input type="text" id="productDescription" required>
            </div>
            <div class="form-group">
                <label>Цена</label>
                <input type="number" step="0.01" id="productPrice" required>
            </div>
            <div class="form-group">
                <label>Количество</label>
                <input type="number" id="productQuantity" required>
            </div>
            <div class="form-group">
                <label>Категория</label>
                <input type="text" id="productCategory" required>
            </div>
            <div class="form-group">
                <label>Путь к изображению</label>
                <input type="text" id="productImage" placeholder="images/product.jpg" required>
            </div>
            <button type="submit" class="btn btn-primary">Добавить</button>
        </form>
    `;
    
    modal.style.display = 'block';
    
    document.getElementById('productForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        try {
            await API.admin.createProduct({
                name: document.getElementById('productName').value,
                description: document.getElementById('productDescription').value,
                price: parseFloat(document.getElementById('productPrice').value),
                quantity: parseInt(document.getElementById('productQuantity').value),
                category: document.getElementById('productCategory').value,
                imagePath: document.getElementById('productImage').value
            });
            
            closeModal();
            await loadProducts();
            alert('Товар добавлен!');
        } catch (error) {
            alert('Ошибка: ' + error.message);
        }
    });
}

async function showEditProductModal(productId) {
    const products = await API.admin.getProducts();
    const product = products.find(p => p.id === productId);
    
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>Изменить товар</h2>
        <form id="editProductForm">
            <div class="form-group">
                <label>Название</label>
                <input type="text" id="editProductName" value="${product.name}" required>
            </div>
            <div class="form-group">
                <label>Описание</label>
                <input type="text" id="editProductDescription" value="${product.description}" required>
            </div>
            <div class="form-group">
                <label>Цена</label>
                <input type="number" step="0.01" id="editProductPrice" value="${product.price}" required>
            </div>
            <div class="form-group">
                <label>Количество</label>
                <input type="number" id="editProductQuantity" value="${product.quantity}" required>
            </div>
            <div class="form-group">
                <label>Категория</label>
                <input type="text" id="editProductCategory" value="${product.category}" required>
            </div>
            <div class="form-group">
                <label>Путь к изображению</label>
                <input type="text" id="editProductImage" value="${product.imagePath}" required>
            </div>
            <button type="submit" class="btn btn-primary">Сохранить</button>
        </form>
    `;
    
    modal.style.display = 'block';
    
    document.getElementById('editProductForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        try {
            await API.admin.updateProduct(productId, {
                name: document.getElementById('editProductName').value,
                description: document.getElementById('editProductDescription').value,
                price: parseFloat(document.getElementById('editProductPrice').value),
                quantity: parseInt(document.getElementById('editProductQuantity').value),
                category: document.getElementById('editProductCategory').value,
                imagePath: document.getElementById('editProductImage').value
            });
            
            closeModal();
            await loadProducts();
            alert('Товар обновлен!');
        } catch (error) {
            alert('Ошибка: ' + error.message);
        }
    });
}

function showRestockModal(productId, productName) {
    const modal = document.getElementById('modal');
    const modalBody = document.getElementById('modalBody');
    
    modalBody.innerHTML = `
        <h2>Пополнить товар: ${productName}</h2>
        <form id="restockForm">
            <div class="form-group">
                <label>Количество</label>
                <input type="number" id="restockQuantity" required>
            </div>
            <div class="form-group">
                <label>Себестоимость</label>
                <input type="number" step="0.01" id="restockCost" required>
            </div>
            <button type="submit" class="btn btn-primary">Пополнить</button>
        </form>
    `;
    
    modal.style.display = 'block';
    
    document.getElementById('restockForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        try {
            await API.admin.restock(
                productId,
                parseInt(document.getElementById('restockQuantity').value),
                parseFloat(document.getElementById('restockCost').value)
            );
            
            closeModal();
            await loadProducts();
            await loadStatistics();
            alert('Товар пополнен!');
        } catch (error) {
            alert('Ошибка: ' + error.message);
        }
    });
}

function closeModal() {
    document.getElementById('modal').style.display = 'none';
}
