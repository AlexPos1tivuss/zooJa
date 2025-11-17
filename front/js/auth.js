document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    const registerBtn = document.getElementById('registerBtn');
    const errorMessage = document.getElementById('errorMessage');
    
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;
        
        try {
            const result = await API.auth.login(username, password);
            
            if (result.success) {
                if (result.user.role === 'admin') {
                    window.location.href = 'admin.html';
                } else {
                    window.location.href = 'shop.html';
                }
            }
        } catch (error) {
            errorMessage.textContent = error.message || 'Ошибка входа';
        }
    });
    
    registerBtn.addEventListener('click', () => {
        const username = prompt('Введите логин:');
        const password = prompt('Введите пароль:');
        const fullName = prompt('Введите ФИО:');
        const email = prompt('Введите email:');
        
        if (username && password && fullName) {
            API.auth.register({
                username,
                password,
                fullName,
                email,
                phone: ''
            }).then(result => {
                if (result.success) {
                    window.location.href = 'shop.html';
                }
            }).catch(error => {
                errorMessage.textContent = error.message || 'Ошибка регистрации';
            });
        }
    });
});
