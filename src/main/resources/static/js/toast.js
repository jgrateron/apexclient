/**
 * ApexClient — Toast Notifications
 */
window.ApexClient = window.ApexClient || {};
ApexClient.toast = {
    init() {
        // Toast container should already be in the DOM
    },

    show(message, level = 'info', duration = 3000) {
        const container = document.getElementById('toast-container');
        if (!container) return;

        const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };

        const toast = document.createElement('div');
        toast.className = 'toast toast--' + level;
        toast.innerHTML = `
            <span class="toast__icon">${icons[level] || icons.info}</span>
            <span class="toast__message">${ApexClient.utils.escapeHtml(message)}</span>
            <span class="toast__close" onclick="this.parentElement.remove()">✕</span>
        `;

        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transition = 'opacity 200ms ease';
            setTimeout(() => toast.remove(), 200);
        }, duration);
    }
};
