// =============================================
//  Smart Attendance System - Global JS Utilities
// =============================================

const API_BASE = '/api';

// ---- Auth Helpers ----
function getToken() {
    return localStorage.getItem('sat_token');
}

function setToken(token) {
    localStorage.setItem('sat_token', token);
}

function getUsername() {
    return localStorage.getItem('sat_username') || 'Admin';
}

function setUsername(username) {
    localStorage.setItem('sat_username', username);
}

function logout() {
    localStorage.removeItem('sat_token');
    localStorage.removeItem('sat_username');
    window.location.href = '/login.html';
}

function requireAuth() {
    const token = getToken();
    if (!token) {
        window.location.href = '/login.html';
        return false;
    }
    return true;
}

// ---- API Helpers ----
async function apiFetch(path, options = {}) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        ...options.headers
    };

    const response = await fetch(`${API_BASE}${path}`, {
        ...options,
        headers
    });

    if (response.status === 401) {
        logout();
        return null;
    }

    return response.json();
}

async function apiPost(path, body) {
    return apiFetch(path, {
        method: 'POST',
        body: JSON.stringify(body)
    });
}

async function apiGet(path) {
    return apiFetch(path, { method: 'GET' });
}

async function apiDelete(path) {
    return apiFetch(path, { method: 'DELETE' });
}

async function apiFormPost(path, formData) {
    const token = getToken();
    const response = await fetch(`${API_BASE}${path}`, {
        method: 'POST',
        headers: token ? { 'Authorization': `Bearer ${token}` } : {},
        body: formData
    });

    if (response.status === 401) {
        logout();
        return null;
    }

    return response.json();
}

// ---- UI Helpers ----
function showAlert(containerId, type, message) {
    const icons = {
        success: '✅',
        danger: '❌',
        warning: '⚠️',
        info: 'ℹ️'
    };
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = `
        <div class="alert alert-${type}">
            <span>${icons[type] || 'ℹ️'}</span>
            <span>${message}</span>
        </div>`;
    container.classList.remove('hidden');

    if (type === 'success') {
        setTimeout(() => {
            container.innerHTML = '';
            container.classList.add('hidden');
        }, 4000);
    }
}

function clearAlert(containerId) {
    const container = document.getElementById(containerId);
    if (container) {
        container.innerHTML = '';
        container.classList.add('hidden');
    }
}

function setLoading(btnId, loading, originalText = null) {
    const btn = document.getElementById(btnId);
    if (!btn) return;
    if (loading) {
        btn.disabled = true;
        btn.dataset.originalText = btn.innerHTML;
        btn.innerHTML = `<span class="spinner"></span> Loading...`;
    } else {
        btn.disabled = false;
        btn.innerHTML = originalText || btn.dataset.originalText || 'Submit';
    }
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', {
        day: '2-digit', month: 'short', year: 'numeric'
    });
}

function formatDateTime(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleString('en-IN', {
        day: '2-digit', month: 'short', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

function getInitials(name) {
    if (!name) return '?';
    return name.split(' ').map(n => n[0]).join('').toUpperCase().substring(0, 2);
}

function statusBadge(status) {
    const map = {
        'PRESENT': 'badge-success',
        'ABSENT': 'badge-danger',
        'LATE': 'badge-warning'
    };
    return `<span class="badge ${map[status] || 'badge-info'}">${status}</span>`;
}

// ---- Navbar Setup ----
function setupNavbar(activePage) {
    const usernameEl = document.getElementById('navUsername');
    if (usernameEl) usernameEl.textContent = getUsername();

    const links = document.querySelectorAll('.navbar-nav a');
    links.forEach(link => {
        if (link.dataset.page === activePage) link.classList.add('active');
    });

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) logoutBtn.addEventListener('click', logout);
}

// ---- Today's date helper ----
function todayISO() {
    return new Date().toISOString().split('T')[0];
}
