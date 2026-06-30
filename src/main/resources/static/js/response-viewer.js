/**
 * ApexClient — Response Viewer
 * Pretty-print, syntax highlighting, JSON tree, timing waterfall
 */
ApexClient.responseViewer = {
    init() {
        this.bindTabs();

        ApexClient.on('response:updated', (evt) => {
            this.highlightBody();
            this.renderTiming();
        });
    },

    bindTabs() {
        document.querySelectorAll('.response-tabs .tab').forEach(tab => {
            tab.addEventListener('click', () => {
                const panelId = tab.dataset.panel;
                const tabsContainer = tab.parentElement;
                tabsContainer.querySelectorAll('.tab').forEach(t => t.classList.remove('tab--active'));
                tab.classList.add('tab--active');
                document.querySelectorAll('.response-panel').forEach(p => p.classList.remove('response-panel--active'));
                document.getElementById(panelId)?.classList.add('response-panel--active');
            });
        });
    },

    /**
     * Render the full response viewer from JSON data (ad-hoc send flow).
     */
    renderFromData(data) {
        const container = document.getElementById('response-viewer');
        if (!container) return;

        const resp = data.response || {};
        const timing = data.timing || {};
        const status = resp.statusCode || 0;
        const statusText = resp.statusText || '';
        const timeMs = resp.responseTimeMs || 0;
        const size = resp.responseSizeBytes || 0;
        const body = resp.body || '';
        const headers = resp.headers || {};
        const errorMsg = resp.errorMessage || '';

        const statusClass = ApexClient.utils.statusClass(status);
        const statusCodeClass = statusClass ? 'response-status__code--' + statusClass : '';

        let headersHtml = '';
        if (typeof headers === 'object' && !Array.isArray(headers)) {
            Object.entries(headers).forEach(([k, v]) => {
                headersHtml += `<tr><td>${ApexClient.utils.escapeHtml(k)}</td><td>${ApexClient.utils.escapeHtml(String(v))}</td></tr>`;
            });
        } else if (Array.isArray(headers)) {
            headers.forEach(h => {
                headersHtml += `<tr><td>${ApexClient.utils.escapeHtml(h.key || h[0])}</td><td>${ApexClient.utils.escapeHtml(h.value || h[1])}</td></tr>`;
            });
        }

        // Try to pretty-print JSON body
        let prettyBody = body;
        try {
            const parsed = JSON.parse(body);
            prettyBody = JSON.stringify(parsed, null, 2);
        } catch (e) {
            // Not JSON, leave as-is
        }

        let timingHtml = this.buildTimingHtml(timing);

        container.innerHTML = `
            <div class="response-viewer" id="response-viewer-inner">
                ${errorMsg ? `
                <div class="response-status" style="border-left:3px solid var(--color-error)">
                    <span class="response-status__code response-status__code--5xx">ERR</span>
                    <span class="text-sm text-error">${ApexClient.utils.escapeHtml(errorMsg)}</span>
                </div>` : `
                <div class="response-status">
                    <span class="response-status__code ${statusCodeClass}">${status || '—'}</span>
                    <span class="text-sm text-secondary">${ApexClient.utils.escapeHtml(statusText)}</span>
                    <div class="response-status__meta">
                        <span>${ApexClient.utils.formatDuration(timeMs)}</span>
                        <span>${ApexClient.utils.formatBytes(size)}</span>
                    </div>
                </div>`}

                <div class="response-tabs">
                    <span class="tab tab--active" data-panel="panel-body-resp">Body</span>
                    <span class="tab" data-panel="panel-headers-resp">Headers</span>
                    <span class="tab" data-panel="panel-timing-resp">Timing</span>
                    <span class="tab" data-panel="panel-tests-resp">Tests</span>
                </div>

                <div class="response-panel response-panel--active" id="panel-body-resp">
                    <div class="response-body">
                        <pre><code>${ApexClient.utils.escapeHtml(prettyBody)}</code></pre>
                    </div>
                </div>

                <div class="response-panel" id="panel-headers-resp">
                    <table class="headers-table"><tbody>${headersHtml || '<tr><td colspan="2" class="text-muted">No headers</td></tr>'}</tbody></table>
                </div>

                <div class="response-panel" id="panel-timing-resp">
                    ${timingHtml}
                </div>

                <div class="response-panel" id="panel-tests-resp">
                    <div class="test-results">
                        <div class="empty-state" style="height:auto;padding:var(--space-xl)">
                            <span class="empty-state__icon">🧪</span>
                            <span class="empty-state__title">No Tests Run</span>
                            <span class="empty-state__text">Add test scripts in the Tests tab and run them.</span>
                        </div>
                    </div>
                </div>
            </div>
        `;

        // Re-bind tabs
        this.bindTabs();
        // Highlight body
        this.highlightBody();
        // Render timing waterfall
        this.renderTiming();
    },

    buildTimingHtml(timing) {
        if (!timing || !timing.totalMs) {
            return `<div class="empty-state" style="height:auto;padding:var(--space-xl)">
                <span class="empty-state__icon">⏱️</span>
                <span class="empty-state__title">No Timing Data</span>
            </div>`;
        }

        const bars = [
            { label: 'DNS Lookup',       ms: timing.dnsMs || 0,     css: 'dns' },
            { label: 'TCP Connect',      ms: timing.tcpMs || 0,     css: 'tcp' },
            { label: 'TLS Handshake',    ms: timing.tlsMs || 0,     css: 'tls' },
            { label: 'Wait (TTFB)',      ms: timing.ttfbMs || 0,    css: 'ttfb' },
            { label: 'Content Transfer', ms: timing.contentTransferMs || 0, css: 'content' },
        ];

        const max = Math.max(...bars.map(b => b.ms), 1);
        const total = timing.totalMs || 0;

        let html = `<div class="timing-waterfall">
            <div class="timing-summary__total">${total} ms total</div>`;

        bars.forEach(b => {
            if (b.ms === 0 && b.label === 'TLS Handshake') return;
            const pct = (b.ms / max) * 100;
            html += `
            <div class="timing-bar-row">
                <span class="timing-bar-row__label">${b.label}</span>
                <div class="timing-bar-row__bar-container">
                    <div class="timing-bar-row__bar timing-bar-row__bar--${b.css}" style="width:${pct}%"></div>
                </div>
                <span class="timing-bar-row__value">${b.ms} ms</span>
            </div>`;
        });

        html += `</div>`;

        // TLS info if available
        if (timing.tlsVersion) {
            html += `<div class="timing-detail" style="margin-top:var(--space-lg)">
                <div class="timing-detail__card">
                    <div class="timing-detail__card__label">TLS Version</div>
                    <div class="timing-detail__card__value">${ApexClient.utils.escapeHtml(timing.tlsVersion)}</div>
                </div>
                <div class="timing-detail__card">
                    <div class="timing-detail__card__label">Cipher Suite</div>
                    <div class="timing-detail__card__value" style="font-size:var(--font-size-sm)">${ApexClient.utils.escapeHtml(timing.tlsCipher || 'N/A')}</div>
                </div>
            </div>`;
        }

        return html;
    },

    highlightBody() {
        const pre = document.querySelector('.response-body pre');
        if (!pre) return;

        const text = pre.textContent;
        try {
            JSON.parse(text);
            pre.innerHTML = ApexClient.utils.highlightJSON(text);
        } catch {
            if (text.trim().startsWith('<')) {
                pre.innerHTML = this.highlightXML(text);
            } else {
                pre.textContent = text;
            }
        }
    },

    highlightXML(text) {
        let html = ApexClient.utils.escapeHtml(text);
        html = html.replace(/(&lt;\/?)([\w:-]+)/g, '$1<span class="xml-tag">$2</span>');
        html = html.replace(/(\s)([\w-]+)=(".*?")/g, '$1<span class="xml-attr">$2</span>=<span class="xml-value">$3</span>');
        html = html.replace(/&lt;!--(.*?)--&gt;/g, '<span class="xml-comment">&lt;!--$1--&gt;</span>');
        return html;
    },

    renderTiming() {
        // Already rendered server-side or by renderFromData.
        // This handles the case where HTML comes from HTMX.
        const container = document.querySelector('.timing-waterfall');
        if (!container) return;

        const bars = [
            { label: 'DNS Lookup',       field: 'timing-dns',     css: 'dns' },
            { label: 'TCP Connect',      field: 'timing-tcp',     css: 'tcp' },
            { label: 'TLS Handshake',    field: 'timing-tls',     css: 'tls' },
            { label: 'Wait (TTFB)',      field: 'timing-ttfb',    css: 'ttfb' },
            { label: 'Content Transfer', field: 'timing-content', css: 'content' },
        ];

        const values = bars.map(b => {
            const el = container.querySelector('[data-' + b.field + ']');
            return el ? parseInt(el.dataset[b.field]) || 0 : 0;
        });

        const max = Math.max(...values, 1);

        bars.forEach((bar, i) => {
            const pct = (values[i] / max) * 100;
            const barEl = container.querySelector('.timing-bar-row__bar--' + bar.css);
            if (barEl) barEl.style.width = pct + '%';
        });
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.responseViewer?.init());
