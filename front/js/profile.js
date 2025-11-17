document.addEventListener('DOMContentLoaded', async () => {
    await checkAuth();
    await loadProfile();
    
    document.getElementById('logoutBtn').addEventListener('click', async (e) => {
        e.preventDefault();
        await API.auth.logout();
        window.location.href = 'index.html';
    });
});

async function checkAuth() {
    try {
        const authCheck = await API.auth.checkAuth();
        if (!authCheck.authenticated) {
            window.location.href = 'login.html';
        }
    } catch (error) {
        window.location.href = 'login.html';
    }
}

async function loadProfile() {
    try {
        const profile = await API.profile.get();
        
        const profileInfo = document.getElementById('profileInfo');
        profileInfo.innerHTML = `
            <div class="info-item">
                <strong>Логин:</strong> ${profile.user.username}
            </div>
            <div class="info-item">
                <strong>ФИО:</strong> ${profile.user.fullName}
            </div>
            <div class="info-item">
                <strong>Email:</strong> ${profile.user.email || '-'}
            </div>
            <div class="info-item">
                <strong>Телефон:</strong> ${profile.user.phone || '-'}
            </div>
        `;
        
        const ordersList = document.getElementById('ordersList');
        
        if (profile.orders.length === 0) {
            ordersList.innerHTML = '<p>У вас пока нет заказов</p>';
            return;
        }
        
        ordersList.innerHTML = profile.orders.map(order => {
            const date = new Date(order.createdAt).toLocaleString('ru-RU');
            
            return `
                <div class="order-card">
                    <h3>Заказ №${order.id}</h3>
                    <p><strong>Дата:</strong> ${date}</p>
                    <p><strong>Сумма:</strong> ${order.totalPrice.toFixed(2)} BYN</p>
                    <p><strong>Статус:</strong> ${order.status === 'completed' ? 'Выполнен' : order.status}</p>
                    <div class="order-items">
                        <h4>Товары:</h4>
                        ${order.items.map(item => `
                            <div class="order-item">
                                ${item.productName} - ${item.quantity} шт. × ${item.price.toFixed(2)} BYN = ${(item.quantity * item.price).toFixed(2)} BYN
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }).join('');
    } catch (error) {
        console.error('Error loading profile:', error);
    }
}
