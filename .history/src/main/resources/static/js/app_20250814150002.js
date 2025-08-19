const API_BASE = 'http://localhost:8080/api';
let currentUser = null;
let authToken = null;

// DOM Elements
const authSection = document.getElementById('authSection');
const dashboard = document.getElementById('dashboard');
const userInfo = document.getElementById('userInfo');
const usernameSpan = document.getElementById('username');
const messageDiv = document.getElementById('message');

// Initialize app
document.addEventListener('DOMContentLoaded', function() {
    checkAuthStatus();
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    document.getElementById('registerForm').addEventListener('submit', handleRegister);
    document.getElementById('paymentForm').addEventListener('submit', handlePayment);
}

function checkAuthStatus() {
    const token = localStorage.getItem('authToken');
    const username = localStorage.getItem('username');
    const userId = localStorage.getItem('userId');
    
    if (token && username && userId) {
        authToken = token;
        currentUser = { username, userId };
        showDashboard();
    }
}

async function handleLogin(e) {
    e.preventDefault();
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            authToken = data.token;
            currentUser = { username: data.username, userId: data.userId };
            
            localStorage.setItem('authToken', authToken);
            localStorage.setItem('username', data.username);
            localStorage.setItem('userId', data.userId);
            
            showMessage('Login successful!', 'success');
            showDashboard();
        } else {
            showMessage(data.error || 'Login failed', 'error');
        }
    } catch (error) {
        showMessage('Network error occurred', 'error');
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const username = document.getElementById('registerUsername').value;
    const email = document.getElementById('registerEmail').value;
    const password = document.getElementById('registerPassword').value;
    
    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage('Registration successful! Please login.', 'success');
            document.getElementById('registerForm').reset();
        } else {
            showMessage(data.error || 'Registration failed', 'error');
        }
    } catch (error) {
        showMessage('Network error occurred', 'error');
    }
}

async function handlePayment(e) {
    e.preventDefault();
    const amount = document.getElementById('amount').value;
    const merchantName = document.getElementById('merchant').value;
    
    try {
        const response = await fetch(`${API_BASE}/payments/process`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ amount: parseFloat(amount), merchantName })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            showMessage(`Payment processed! Status: ${data.status}`, 'success');
            document.getElementById('paymentForm').reset();
            loadDashboardData();
        } else {
            showMessage(data.error || 'Payment failed', 'error');
        }
    } catch (error) {
        showMessage('Network error occurred', 'error');
    }
}

async function loadDashboardData() {
    try {
        // Load analytics
        const analyticsResponse = await fetch(`${API_BASE}/analytics/dashboard`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (analyticsResponse.ok) {
            const analytics = await analyticsResponse.json();
            updateMetrics(analytics);
        }
        
        // Load transaction history
        const historyResponse = await fetch(`${API_BASE}/payments/history/${currentUser.userId}?page=0&size=5`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        
        if (historyResponse.ok) {
            const history = await historyResponse.json();
            updateTransactionHistory(history.content);
        }
    } catch (error) {
        console.error('Error loading dashboard data:', error);
    }
}

function updateMetrics(data) {
    document.getElementById('completedCount').textContent = data.todayCompleted || 0;
    document.getElementById('failedCount').textContent = data.todayFailed || 0;
    document.getElementById('pendingCount').textContent = data.todayPending || 0;
    document.getElementById('successRate').textContent = (data.successRate || 0) + '%';
}

function updateTransactionHistory(transactions) {
    const historyDiv = document.getElementById('transactionHistory');
    historyDiv.innerHTML = '';
    
    if (transactions.length === 0) {
        historyDiv.innerHTML = '<p>No transactions found</p>';
        return;
    }
    
    transactions.forEach(transaction => {
        const div = document.createElement('div');
        div.className = `transaction-item ${transaction.status.toLowerCase()}`;
        div.innerHTML = `
            <div><strong>ID:</strong> ${transaction.transactionId}</div>
            <div><strong>Amount:</strong> $${transaction.amount}</div>
            <div><strong>Merchant:</strong> ${transaction.merchantName}</div>
            <div><strong>Status:</strong> ${transaction.status}</div>
            <div><strong>Date:</strong> ${new Date(transaction.createdAt).toLocaleString()}</div>
        `;
        historyDiv.appendChild(div);
    });
}

function showDashboard() {
    authSection.classList.add('hidden');
    dashboard.classList.remove('hidden');
    userInfo.classList.remove('hidden');
    usernameSpan.textContent = currentUser.username;
    loadDashboardData();
}

function logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('username');
    localStorage.removeItem('userId');
    authToken = null;
    currentUser = null;
    
    dashboard.classList.add('hidden');
    userInfo.classList.add('hidden');
    authSection.classList.remove('hidden');
    
    showMessage('Logged out successfully', 'success');
}

function showMessage(message, type) {
    messageDiv.textContent = message;
    messageDiv.className = type;
    setTimeout(() => {
        messageDiv.textContent = '';
        messageDiv.className = '';
    }, 5000);
}
