document.addEventListener('DOMContentLoaded', async () => {
    await checkAuth();
    await loadCart();
    
    document.getElementById('logoutBtn').addEventListener('click', async (e) => {
        e.preventDefault();
        await API.auth.logout();
        window.location.href = 'index.html';
    });
    
    document.getElementById('checkoutBtn').addEventListener('click', checkout);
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

async function loadCart() {
    try {
        const cartItems = await API.cart.get();
        const container = document.getElementById('cartItems');
        
        if (cartItems.length === 0) {
            container.innerHTML = '<p style="text-align: center; padding: 2rem;">Корзина пуста</p>';
            document.getElementById('totalPrice').textContent = '0 BYN';
            return;
        }
        
        let total = 0;
        
        container.innerHTML = cartItems.map(item => {
            const itemTotal = item.product.price * item.quantity;
            total += itemTotal;
            
            return `
                <div class="cart-item">
                    <img src="${item.product.imagePath}" alt="${item.product.name}" class="cart-item-image">
                    <div class="cart-item-info">
                        <h3>${item.product.name}</h3>
                        <div class="product-price">${item.product.price.toFixed(2)} BYN</div>
                        <div class="cart-item-controls">
                            <button class="quantity-btn" onclick="updateQuantity(${item.productId}, ${item.quantity - 1})">-</button>
                            <span style="margin: 0 1rem;">${item.quantity}</span>
                            <button class="quantity-btn" onclick="updateQuantity(${item.productId}, ${item.quantity + 1})">+</button>
                            <button class="btn btn-secondary" onclick="removeItem(${item.productId})" style="margin-left: auto;">Удалить</button>
                        </div>
                        <div style="margin-top: 0.5rem;">Итого: ${itemTotal.toFixed(2)} BYN</div>
                    </div>
                </div>
            `;
        }).join('');
        
        document.getElementById('totalPrice').textContent = `${total.toFixed(2)} BYN`;
    } catch (error) {
        console.error('Error loading cart:', error);
    }
}

async function updateQuantity(productId, quantity) {
    try {
        if (quantity <= 0) {
            await removeItem(productId);
        } else {
            await API.cart.update(productId, quantity);
            await loadCart();
        }
    } catch (error) {
        alert('Ошибка: ' + error.message);
    }
}

async function removeItem(productId) {
    try {
        await API.cart.remove(productId);
        await loadCart();
    } catch (error) {
        alert('Ошибка: ' + error.message);
    }
}

async function checkout() {
    try {
        const result = await API.orders.create();
        if (result.success) {
            alert('Заказ успешно оформлен! Номер заказа: ' + result.orderId);
            window.location.href = 'profile.html';
        }
    } catch (error) {
        alert('Ошибка оформления заказа: ' + error.message);
    }
}
