/**
 * ApexClient — Shared Utilities
 */
window.ApexClient = window.ApexClient || {};

ApexClient.utils = {
    debounce(fn, ms = 150) {
        let timer;
        return (...args) => { clearTimeout(timer); timer = setTimeout(() => fn(...args), ms); };
    },

    throttle(fn, ms = 100) {
        let last = 0;
        return (...args) => {
            const now = Date.now();
            if (now - last >= ms) { last = now; fn(...args); }
        };
    },

    async copyToClipboard(text) {
        try {
            await navigator.clipboard.writeText(text);
            ApexClient.toast?.show('Copied to clipboard', 'success');
        } catch {
            // Fallback
            const ta = document.createElement('textarea');
            ta.value = text;
            ta.style.position = 'fixed';
            ta.style.opacity = '0';
            document.body.appendChild(ta);
            ta.select();
            document.execCommand('copy');
            document.body.removeChild(ta);
            ApexClient.toast?.show('Copied to clipboard', 'success');
        }
    },

    formatBytes(bytes) {
        if (!bytes || bytes <= 0) return '0 B';
        const units = ['B', 'KB', 'MB', 'GB'];
        const i = Math.floor(Math.log(bytes) / Math.log(1024));
        return (bytes / Math.pow(1024, i)).toFixed(i > 0 ? 1 : 0) + ' ' + units[i];
    },

    formatDuration(ms) {
        if (ms == null) return '—';
        if (ms < 1) return '<1 ms';
        if (ms < 1000) return ms + ' ms';
        if (ms < 60000) return (ms / 1000).toFixed(1) + ' s';
        return (ms / 60000).toFixed(1) + ' min';
    },

    prettyPrintJSON(str) {
        try {
            const obj = typeof str === 'string' ? JSON.parse(str) : str;
            return JSON.stringify(obj, null, 2);
        } catch {
            return str;
        }
    },

    escapeHtml(str) {
        if (!str) return '';
        return str.replace(/&/g, '&amp;').replace(/</g, '&lt;')
                  .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    },

    statusClass(status) {
        if (!status) return '';
        if (status < 300) return '2xx';
        if (status < 400) return '3xx';
        if (status < 500) return '4xx';
        return '5xx';
    },

    methodColor(method) {
        const colors = {
            GET: 'var(--color-method-get)',
            POST: 'var(--color-method-post)',
            PUT: 'var(--color-method-put)',
            PATCH: 'var(--color-method-patch)',
            DELETE: 'var(--color-method-delete)',
            HEAD: 'var(--color-method-head)',
            OPTIONS: 'var(--color-method-options)',
            GRAPHQL: 'var(--color-method-graphql)'
        };
        return colors[method?.toUpperCase()] || 'var(--color-text-secondary)';
    },

    highlightJSON(text) {
        if (!text) return '';
        let html = ApexClient.utils.escapeHtml(text);
        // Basic JSON syntax highlighting
        html = html.replace(/"([^"]+)":/g, '<span class="json-key">"$1"</span>:');
        html = html.replace(/: "([^"]*)"/g, ': <span class="json-string">"$1"</span>');
        html = html.replace(/: (\d+\.?\d*)/g, ': <span class="json-number">$1</span>');
        html = html.replace(/: (true|false)/g, ': <span class="json-bool">$1</span>');
        html = html.replace(/: (null)/g, ': <span class="json-null">$1</span>');
        return html;
    },

    uuid() {
        return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, c => {
            const r = Math.random() * 16 | 0;
            return (c === 'x' ? r : (r & 0x3 | 0x8)).toString(16);
        });
    },

    /**
     * Mask sensitive header values (Authorization, tokens, cookies, etc.)
     * Returns the value obfuscated if the header name is sensitive.
     */
    maskSensitive(headerName, value) {
        if (!value) return '';
        if (!this._isSensitive(headerName)) return value;
        if (value.length <= 8) return '********';
        return value.substring(0, 3) + '***' + value.substring(value.length - 3);
    },

    _isSensitive(name) {
        if (!name) return false;
        const lower = name.toLowerCase().trim();
        const sensitive = [
            'authorization', 'proxy-authorization',
            'cookie', 'set-cookie',
            'x-api-key', 'api-key', 'apikey',
            'x-auth-token', 'x-access-token',
            'x-csrf-token', 'csrf-token',
            'x-amz-security-token'
        ];
        return sensitive.includes(lower)
            || lower.endsWith('-token')
            || lower.endsWith('-key')
            || lower.endsWith('-secret')
            || lower.startsWith('x-auth-');
    }
};
