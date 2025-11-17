let cartCount = 0;

document.addEventListener('DOMContentLoaded', async () => {
    await checkAuth();
    await loadProducts();
    await updateCartCount();
    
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

async function loadProducts() {
    try {
        const products = await API.products.getAll();
        const grid = document.getElementById('productsGrid');
        
        grid.innerHTML = products.map(product => `
            <div class="product-card">
                <img src="${product.imagePath}" alt="${product.name}" class="product-image">
                <div class="product-info">
                    <div class="product-name">${product.name}</div>
                    <div class="product-description">${product.description}</div>
                    <div class="product-price">${product.price.toFixed(2)} BYN</div>
                    <div class="product-quantity">В наличии: ${product.quantity} шт.</div>
                    <button class="btn btn-primary" onclick="addToCart(${product.id})" 
                            ${product.quantity === 0 ? 'disabled' : ''}>
                        ${product.quantity === 0 ? 'Нет в наличии' : 'В корзину'}
                    </button>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

async function addToCart(productId) {
    try {
        await API.cart.add(productId, 1);
        await updateCartCount();
        alert('Товар добавлен в корзину!');
    } catch (error) {
        alert('Ошибка: ' + error.message);
    }
}

async function updateCartCount() {
    try {
        const cartItems = await API.cart.get();
        cartCount = cartItems.reduce((sum, item) => sum + item.quantity, 0);
        const badge = document.getElementById('cartCount');
        if (badge) badge.textContent = cartCount;
    } catch (error) {
        console.error('Error updating cart count:', error);
    }
}
