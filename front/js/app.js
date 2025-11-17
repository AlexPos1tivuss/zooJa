document.addEventListener('DOMContentLoaded', async () => {
    try {
        const authCheck = await API.auth.checkAuth();
        
        if (authCheck.authenticated) {
            const user = authCheck.user;
            if (user.role === 'admin') {
                window.location.href = 'admin.html';
            } else {
                window.location.href = 'shop.html';
            }
        }
    } catch (error) {
        console.log('Not authenticated');
    }
    
    const loginBtns = document.querySelectorAll('.login-btn');
    loginBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            window.location.href = 'login.html';
        });
    });
});
