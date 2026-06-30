/**
 * ApexClient — Test Scripts
 * Script editor with line numbers, snippet palette, run tests
 */
ApexClient.testScripts = {
    snippets: [
        { label: 'Status code is 200',         code: 'assert.status == 200;' },
        { label: 'Status is 2xx',             code: 'assert.statusIn([200, 201, 204]);' },
        { label: 'Response time < 500ms',     code: 'assert.responseTimeLessThan(500);' },
        { label: 'Body contains string',      code: 'assert.bodyContains("success");' },
        { label: 'Body matches regex',        code: 'assert.bodyMatches(/success/);' },
        { label: 'Header exists',             code: 'assert.headerExists("content-type");' },
        { label: 'Header equals',             code: 'assert.headerEquals("content-type", "application/json");' },
        { label: 'JSON path exists',          code: 'assert.jsonPath("$.data", null);' },
        { label: 'JSON path equals',          code: 'assert.jsonPath("$.status", "ok");' },
        { label: 'Response size < 1MB',       code: 'assert.responseSizeLessThan(1048576);' },
    ],

    init() {
        this.bindSnippetPalette();
        this.bindRunButton();
    },

    bindSnippetPalette() {
        const palette = document.querySelector('.snippet-palette');
        if (!palette) return;

        this.snippets.forEach(s => {
            const item = document.createElement('div');
            item.className = 'snippet-palette__item';
            item.textContent = s.label;
            item.title = s.code;
            item.addEventListener('click', () => this.insertSnippet(s.code));
            palette.appendChild(item);
        });
    },

    insertSnippet(code) {
        const textarea = document.querySelector('.test-script-editor');
        if (!textarea) return;
        const start = textarea.selectionStart;
        const end = textarea.selectionEnd;
        const text = textarea.value;
        textarea.value = text.substring(0, start) + code + '\n' + text.substring(end);
        textarea.focus();
        textarea.selectionStart = textarea.selectionEnd = start + code.length + 1;
    },

    bindRunButton() {
        const btn = document.querySelector('.test-run-btn');
        if (!btn) return;

        btn.addEventListener('click', async () => {
            const requestId = ApexClient.state.activeRequestId;
            const historyId = ApexClient.state.lastHistoryId;
            const script = document.querySelector('.test-script-editor')?.value;

            if (!script) {
                ApexClient.toast?.show('No test script to run', 'warning');
                return;
            }

            btn.disabled = true;
            btn.textContent = 'Running...';

            try {
                const body = { script };
                if (historyId) body.responseHistoryId = historyId;

                const resp = await fetch('/api/v1/requests/' + (requestId || 0) + '/tests/run', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(body)
                });

                if (!resp.ok) throw new Error(await resp.text());
                const results = await resp.json();
                this.renderResults(results);
            } catch (err) {
                ApexClient.toast?.show('Test run failed: ' + err.message, 'error');
            } finally {
                btn.disabled = false;
                btn.textContent = 'Run Tests';
            }
        });
    },

    renderResults(results) {
        const container = document.querySelector('.test-results');
        if (!container) return;
        container.innerHTML = '';

        let passCount = 0, failCount = 0;

        results.forEach(r => {
            if (r.passed) passCount++;
            else failCount++;

            const div = document.createElement('div');
            div.className = 'test-result test-result--' + (r.passed ? 'pass' : 'fail');
            div.innerHTML = `
                <span class="test-result__icon">${r.passed ? '✅' : '❌'}</span>
                <div>
                    <div class="test-result__name">${ApexClient.utils.escapeHtml(r.testName)}</div>
                    ${!r.passed && r.errorMessage ? `<div class="test-result__detail">${ApexClient.utils.escapeHtml(r.errorMessage)}</div>` : ''}
                    ${r.expectedValue ? `<div class="test-result__detail">Expected: ${ApexClient.utils.escapeHtml(r.expectedValue)}</div>` : ''}
                    ${r.actualValue ? `<div class="test-result__detail">Actual: ${ApexClient.utils.escapeHtml(r.actualValue)}</div>` : ''}
                </div>
                <span class="test-result__time">${r.durationMs}ms</span>
            `;
            container.appendChild(div);
        });

        // Update tab badge
        const badge = document.querySelector('.response-tabs .tab[data-panel="panel-tests"] .tab__badge');
        if (badge) {
            badge.textContent = passCount + '/' + (passCount + failCount);
            badge.className = 'tab__badge tab__badge--' + (failCount > 0 ? 'fail' : 'pass');
        }
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.testScripts?.init());
