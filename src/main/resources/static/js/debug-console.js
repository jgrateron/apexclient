/**
 * ApexClient — Debug Console
 * Resizable panel, tab switching, auto-scroll, traffic display
 */
ApexClient.debugConsole = {
    height: 250,
    collapsed: true,

    init() {
        this.console = document.querySelector('.debug-console');
        if (!this.console) return;

        this.bindResize();
        this.bindTabs();

        ApexClient.on('debug:toggle', () => this.toggle());
    },

    bindResize() {
        const header = this.console.querySelector('.debug-console__header');
        if (!header) return;

        let dragging = false;
        let startY = 0;
        let startHeight = 0;

        header.addEventListener('mousedown', (e) => {
            dragging = true;
            startY = e.clientY;
            startHeight = this.console.offsetHeight;
            document.body.style.cursor = 'row-resize';
            document.body.style.userSelect = 'none';
        });

        document.addEventListener('mousemove', (e) => {
            if (!dragging) return;
            const delta = startY - e.clientY;
            const newHeight = Math.max(100, Math.min(600, startHeight + delta));
            this.console.style.height = newHeight + 'px';
            this.console.classList.remove('debug-console--collapsed');
            this.height = newHeight;
            this.collapsed = false;
        });

        document.addEventListener('mouseup', () => {
            dragging = false;
            document.body.style.cursor = '';
            document.body.style.userSelect = '';
        });
    },

    bindTabs() {
        this.console.querySelectorAll('.debug-console__tab').forEach(tab => {
            tab.addEventListener('click', () => {
                const panelId = tab.dataset.panel;
                tab.parentElement.querySelectorAll('.debug-console__tab').forEach(t => t.classList.remove('debug-console__tab--active'));
                tab.classList.add('debug-console__tab--active');
                this.console.querySelectorAll('.debug-console__panel').forEach(p => p.style.display = 'none');
                const panel = this.console.querySelector('[data-debug-panel="' + panelId + '"]');
                if (panel) panel.style.display = 'block';
            });
        });
    },

    toggle() {
        if (this.collapsed) {
            this.console.style.height = this.height + 'px';
            this.console.classList.remove('debug-console--collapsed');
        } else {
            this.console.classList.add('debug-console--collapsed');
        }
        this.collapsed = !this.collapsed;
    },

    open() {
        if (this.collapsed) {
            this.console.style.height = this.height + 'px';
            this.console.classList.remove('debug-console--collapsed');
            this.collapsed = false;
        }
        // Switch to Network tab when auto-opening
        const netTab = this.console.querySelector('.debug-console__tab[data-panel="network"]');
        if (netTab) {
            this.console.querySelectorAll('.debug-console__tab').forEach(t => t.classList.remove('debug-console__tab--active'));
            netTab.classList.add('debug-console__tab--active');
            this.console.querySelectorAll('.debug-console__panel').forEach(p => p.style.display = 'none');
            const panel = this.console.querySelector('[data-debug-panel="network"]');
            if (panel) panel.style.display = 'block';
        }
    },

    /**
     * Log the outgoing request to the Console tab.
     */
    logRequest(data) {
        this.log('info', '➤ Sending ' + data.method + ' ' + data.url);
        this.log('info', '  Headers: ' + (data.headersJson || '[]'));
        if (data.body) {
            this.log('info', '  Body (' + data.bodyType + '): ' + data.body.substring(0, 200));
        }
    },

    /**
     * Log a message to the Console tab.
     */
    log(level, message, data) {
        if (!this.console) return;
        const body = this.console.querySelector('[data-debug-panel="console"]');
        if (!body) return;

        const entry = document.createElement('div');
        entry.className = 'debug-console__entry debug-console__entry--' + level;
        const time = new Date().toLocaleTimeString('en-US', { hour12: false });
        entry.innerHTML = `<span class="debug-console__entry__time">${time}</span> ${ApexClient.utils.escapeHtml(message)}`;
        if (data) {
            entry.innerHTML += '\n' + ApexClient.utils.escapeHtml(JSON.stringify(data, null, 2));
        }
        body.appendChild(entry);
        body.scrollTop = body.scrollHeight;
    },

    /**
     * Display full request + response traffic in the Network tab.
     */
    showTraffic(data) {
        if (!this.console) return;

        const req = data.request || {};
        const resp = data.response || {};
        const timing = data.timing || {};

        // ── Console tab: summary ──
        const status = resp.statusCode || 0;
        const timeMs = resp.responseTimeMs || timing.totalMs || 0;
        const size = resp.responseSizeBytes || 0;
        const level = status >= 200 && status < 300 ? 'info' :
                      status >= 400 ? 'error' :
                      status >= 300 ? 'warn' : 'info';
        this.log(level, `➤ ${req.method} ${req.url} → ${status} ${resp.statusText || ''} (${ApexClient.utils.formatDuration(timeMs)}, ${ApexClient.utils.formatBytes(size)})`);

        // ── Network tab: full request + response ──
        const panel = this.console.querySelector('[data-debug-panel="network"]');
        if (!panel) return;

        let reqHeadersHtml = '';
        const reqHeaders = req.headers || [];
        if (Array.isArray(reqHeaders)) {
            reqHeaders.forEach(h => {
                const maskedVal = ApexClient.utils.maskSensitive(h.key, h.value || '');
                reqHeadersHtml += `<tr><td class="net-key">${ApexClient.utils.escapeHtml(h.key || '')}</td><td>${ApexClient.utils.escapeHtml(maskedVal)}</td></tr>`;
            });
        } else if (typeof reqHeaders === 'object') {
            Object.entries(reqHeaders).forEach(([k, v]) => {
                const maskedVal2 = ApexClient.utils.maskSensitive(k, String(v));
                reqHeadersHtml += `<tr><td class="net-key">${ApexClient.utils.escapeHtml(k)}</td><td>${ApexClient.utils.escapeHtml(maskedVal2)}</td></tr>`;
            });
        }

        let respHeadersHtml = '';
        const respHeaders = resp.headers || {};
        if (typeof respHeaders === 'object' && !Array.isArray(respHeaders)) {
            Object.entries(respHeaders).forEach(([k, v]) => {
                const maskedVal3 = ApexClient.utils.maskSensitive(k, String(v));
                respHeadersHtml += `<tr><td class="net-key">${ApexClient.utils.escapeHtml(k)}</td><td>${ApexClient.utils.escapeHtml(maskedVal3)}</td></tr>`;
            });
        }

        // Prettify body
        let reqBodyDisplay = ApexClient.utils.escapeHtml((req.body || '').substring(0, 2000));
        if (req.body && req.body.length > 2000) reqBodyDisplay += '\n... [TRUNCATED, ' + req.body.length + ' total chars]';

        let respBodyDisplay = ApexClient.utils.escapeHtml((resp.body || '').substring(0, 3000));
        if (resp.body && resp.body.length > 3000) respBodyDisplay += '\n... [TRUNCATED, ' + resp.body.length + ' total chars]';

        const timingEntries = [];
        if (timing.dnsMs > 0) timingEntries.push(`DNS: ${timing.dnsMs}ms`);
        if (timing.tcpMs > 0) timingEntries.push(`TCP: ${timing.tcpMs}ms`);
        if (timing.tlsMs > 0) timingEntries.push(`TLS: ${timing.tlsMs}ms (${timing.tlsVersion || '?'})`);
        if (timing.ttfbMs > 0) timingEntries.push(`TTFB: ${timing.ttfbMs}ms`);
        if (timing.contentTransferMs > 0) timingEntries.push(`Content Transfer: ${timing.contentTransferMs}ms`);

        const totalTiming = timing.totalMs || timeMs || 0;
        const timingBar = timingEntries.length > 0 ? this.buildInlineTimingBar(timing) : '';

        const respColor = status >= 200 && status < 300 ? 'var(--color-success)' :
                           status >= 400 ? 'var(--color-error)' : 'var(--color-warning)';

        panel.innerHTML = `
            <div style="padding:var(--space-md);overflow-y:auto;height:100%;font-family:var(--font-mono);font-size:var(--font-size-xs);line-height:1.6">
                <!-- REQUEST SECTION (collapsible) -->
                <div class="net-section" style="margin-bottom:var(--space-lg);border:1px solid var(--border-color);border-radius:var(--border-radius);overflow:hidden">
                    <div class="net-toggle" onclick="this.closest('.net-section').classList.toggle('net-collapsed')"
                         style="background:var(--color-bg-tertiary);padding:var(--space-xs) var(--space-md);font-weight:600;color:var(--color-accent);display:flex;justify-content:space-between;align-items:center;cursor:pointer;user-select:none">
                        <span><span class="net-arrow">▼</span> ➤ REQUEST</span>
                        <span style="color:var(--color-text-muted);font-weight:400;font-size:11px">${ApexClient.utils.escapeHtml(req.method || 'GET')} ${ApexClient.utils.escapeHtml((req.url || '').substring(0, 60))}</span>
                    </div>
                    <div class="net-body" style="padding:var(--space-sm) var(--space-md)">
                        <div style="color:var(--color-text-secondary);margin-bottom:var(--space-xs);font-weight:600">Headers</div>
                        <table style="width:100%"><tbody>${reqHeadersHtml || '<tr><td colspan="2" style="color:var(--color-text-muted)">(none)</td></tr>'}</tbody></table>
                        ${req.body ? `
                        <div style="color:var(--color-text-secondary);margin-top:var(--space-sm);margin-bottom:var(--space-xs);font-weight:600">Body (${req.bodyType || 'RAW'})</div>
                        <pre style="background:var(--color-bg-primary);padding:var(--space-sm);border-radius:var(--border-radius-sm);white-space:pre-wrap;max-height:200px;overflow-y:auto">${reqBodyDisplay}</pre>
                        ` : ''}
                    </div>
                </div>

                <!-- RESPONSE SECTION (collapsible) -->
                <div class="net-section" style="margin-bottom:var(--space-md);border:1px solid var(--border-color);border-radius:var(--border-radius);overflow:hidden">
                    <div class="net-toggle" onclick="this.closest('.net-section').classList.toggle('net-collapsed')"
                         style="background:var(--color-bg-tertiary);padding:var(--space-xs) var(--space-md);font-weight:600;display:flex;justify-content:space-between;align-items:center;cursor:pointer;user-select:none">
                        <span><span class="net-arrow">▼</span> <span style="color:${respColor}">➤ RESPONSE ${status} ${ApexClient.utils.escapeHtml(resp.statusText || '')}</span></span>
                        <span style="color:var(--color-text-muted);font-weight:400;font-size:11px">${ApexClient.utils.formatDuration(timeMs)} · ${ApexClient.utils.formatBytes(size)}</span>
                    </div>
                    <div class="net-body" style="padding:var(--space-sm) var(--space-md)">
                        ${resp.errorMessage ? `<div style="color:var(--color-error);margin-bottom:var(--space-sm)">Error: ${ApexClient.utils.escapeHtml(resp.errorMessage)}</div>` : ''}
                        <div style="color:var(--color-text-secondary);margin-bottom:var(--space-xs);font-weight:600">Headers</div>
                        <table style="width:100%"><tbody>${respHeadersHtml || '<tr><td colspan="2" style="color:var(--color-text-muted)">(none)</td></tr>'}</tbody></table>
                        ${resp.body ? `
                        <div style="color:var(--color-text-secondary);margin-top:var(--space-sm);margin-bottom:var(--space-xs);font-weight:600">Body</div>
                        <pre style="background:var(--color-bg-primary);padding:var(--space-sm);border-radius:var(--border-radius-sm);white-space:pre-wrap;max-height:300px;overflow-y:auto">${respBodyDisplay}</pre>
                        ` : ''}
                    </div>
                </div>

                <!-- TIMING SECTION (collapsible) -->
                ${totalTiming > 0 ? `
                <div class="net-section" style="margin-bottom:var(--space-md);border:1px solid var(--border-color);border-radius:var(--border-radius);overflow:hidden">
                    <div class="net-toggle" onclick="this.closest('.net-section').classList.toggle('net-collapsed')"
                         style="background:var(--color-bg-tertiary);padding:var(--space-xs) var(--space-md);font-weight:600;color:var(--color-text-secondary);display:flex;justify-content:space-between;align-items:center;cursor:pointer;user-select:none">
                        <span><span class="net-arrow">▼</span> ⏱ TIMING · ${totalTiming}ms total</span>
                        <span style="color:var(--color-text-muted);font-weight:400;font-size:11px">${timingEntries.slice(0,2).join(' · ')}</span>
                    </div>
                    <div class="net-body" style="padding:var(--space-sm) var(--space-md)">
                        ${timingBar}
                        <div style="display:flex;gap:var(--space-lg);margin-top:var(--space-sm);font-size:var(--font-size-xs);color:var(--color-text-muted);flex-wrap:wrap">
                            ${timingEntries.map(e => `<span>${e}</span>`).join('')}
                        </div>
                    </div>
                </div>
                ` : ''}
            </div>
            <style>
                .net-key { color: var(--color-accent); font-weight:600; white-space:nowrap; padding-right:var(--space-md); vertical-align:top; width:30%; }
                table td { padding: 1px 0; border-bottom: 1px solid var(--border-color-subtle); }
                .net-collapsed .net-body { display: none; }
                .net-collapsed .net-arrow { display: inline-block; transform: rotate(-90deg); transition: transform 0.15s ease; }
                .net-arrow { display: inline-block; transition: transform 0.15s ease; font-size: 10px; margin-right: 2px; }
                .net-toggle:hover { filter: brightness(1.1); }
            </style>
        `;
    },

    buildInlineTimingBar(timing) {
        const phases = [
            { label: 'DNS',  ms: timing.dnsMs || 0,             color: '#64b5f6' },
            { label: 'TCP',  ms: timing.tcpMs || 0,             color: '#ffb347' },
            { label: 'TLS',  ms: timing.tlsMs || 0,             color: '#e869a6' },
            { label: 'TTFB', ms: timing.ttfbMs || 0,            color: '#7c8cf8' },
            { label: 'Content', ms: timing.contentTransferMs || 0, color: '#50d890' },
        ];

        const total = timing.totalMs || phases.reduce((s, p) => s + p.ms, 0) || 1;

        let html = '<div style="display:flex;height:20px;border-radius:3px;overflow:hidden;gap:2px;background:var(--color-bg-primary)">';
        phases.forEach(p => {
            if (p.ms > 0) {
                const pct = (p.ms / total) * 100;
                html += `<div style="width:${pct}%;background:${p.color};display:flex;align-items:center;justify-content:center;font-size:9px;font-weight:600;color:#000" title="${p.label}: ${p.ms}ms">${p.ms}ms</div>`;
            }
        });
        html += '</div>';
        return html;
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.debugConsole?.init());
