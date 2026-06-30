/**
 * ApexClient — Code Generation
 * Language selector, generate and copy code
 */
ApexClient.codegen = {
    languages: [
        { id: 'curl',        label: 'cURL' },
        { id: 'java-okhttp', label: 'Java (OkHttp)' },
        { id: 'python',      label: 'Python (requests)' },
        { id: 'javascript',  label: 'JavaScript (fetch)' },
        { id: 'go',          label: 'Go' },
        { id: 'node-axios',  label: 'Node.js (Axios)' },
    ],

    init() {
        ApexClient.on('codegen:open', () => this.open());
    },

    async open() {
        // Check if modal already exists
        if (document.querySelector('.modal-overlay')) return;

        const overlay = document.createElement('div');
        overlay.className = 'modal-overlay';
        overlay.innerHTML = `
            <div class="modal-content" style="max-width: 640px;">
                <div class="modal__header">
                    <span class="modal__title">Generate Code</span>
                    <span class="modal__close" onclick="this.closest('.modal-overlay').remove()">✕</span>
                </div>
                <div class="modal__body">
                    <div class="flex gap-md mb-sm" style="align-items:center">
                        <label style="font-size:var(--font-size-sm);color:var(--color-text-secondary)">Language:</label>
                        <select class="select" id="codegen-language">
                            ${this.languages.map(l => `<option value="${l.id}">${l.label}</option>`).join('')}
                        </select>
                        <button class="btn btn--primary" id="codegen-generate">Generate</button>
                    </div>
                    <pre style="background:var(--color-bg-primary);border:1px solid var(--border-color);border-radius:var(--border-radius);padding:var(--space-md);overflow:auto;max-height:400px;font-family:var(--font-mono);font-size:var(--font-size-sm);line-height:1.6;white-space:pre-wrap;"><code id="codegen-output">Select a language and click Generate...</code></pre>
                </div>
                <div class="modal__footer">
                    <button class="btn" onclick="this.closest('.modal-overlay').remove()">Close</button>
                    <button class="btn btn--primary" id="codegen-copy">Copy to Clipboard</button>
                </div>
            </div>
        `;
        document.body.appendChild(overlay);

        overlay.querySelector('.modal__close').addEventListener('click', () => overlay.remove());
        overlay.addEventListener('click', (e) => {
            if (e.target === overlay) overlay.classList.add('closing');
            setTimeout(() => { if (overlay.classList.contains('closing')) overlay.remove(); }, 200);
        });

        overlay.querySelector('#codegen-generate').addEventListener('click', () => this.generate(overlay));
        overlay.querySelector('#codegen-copy').addEventListener('click', async () => {
            const code = overlay.querySelector('#codegen-output').textContent;
            await ApexClient.utils.copyToClipboard(code);
        });
    },

    async generate(overlay) {
        const language = overlay.querySelector('#codegen-language').value;
        const output = overlay.querySelector('#codegen-output');
        output.textContent = 'Generating...';

        try {
            const requestId = ApexClient.state.activeRequestId;
            const payload = requestId
                ? { requestId, language }
                : { language, request: ApexClient.requestBuilder?.collectData() };

            const resp = await fetch('/api/v1/codegen/generate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (!resp.ok) throw new Error(await resp.text());
            const result = await resp.json();
            output.textContent = result.code || '// No code generated';
        } catch (err) {
            output.textContent = '// Error: ' + err.message;
        }
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.codegen?.init());
