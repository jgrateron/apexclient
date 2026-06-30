/**
 * ApexClient — Environment Manager
 * Variable autocomplete, secret masking, env switching
 */
ApexClient.environment = {
    variables: {},

    init() {
        this.bindEnvSelector();
        this.bindVariableAutocomplete();

        ApexClient.on('environment:open', () => this.openManager());
    },

    bindEnvSelector() {
        const selector = document.querySelector('.env-bar__env-selector');
        if (selector) {
            selector.addEventListener('click', () => this.openManager());
        }
    },

    async openManager() {
        // Load env modal via HTMX or show inline
        try {
            const resp = await fetch('/api/v1/environments/active');
            if (!resp.ok) return;
            const html = await resp.text();
            const container = document.getElementById('modal-container');
            if (container) container.innerHTML = html;
        } catch {}
    },

    bindVariableAutocomplete() {
        const urlInput = document.querySelector('.url-bar__url input');
        if (!urlInput) return;

        let suggestionBox = null;

        urlInput.addEventListener('input', ApexClient.utils.debounce(() => {
            const val = urlInput.value;
            const cursor = urlInput.selectionStart;
            const beforeCursor = val.substring(0, cursor);

            // Check if we're inside {{ }}
            const lastOpen = beforeCursor.lastIndexOf('{{');
            const lastClose = beforeCursor.lastIndexOf('}}');

            if (lastOpen > lastClose) {
                const partial = beforeCursor.substring(lastOpen + 2).trim();
                this.showSuggestions(partial, urlInput, lastOpen);
            } else {
                this.hideSuggestions();
            }
        }, 150));

        urlInput.addEventListener('blur', () => {
            setTimeout(() => this.hideSuggestions(), 200);
        });

        urlInput.addEventListener('keydown', (e) => {
            const box = document.querySelector('.variable-suggestions');
            if (!box) return;
            if (e.key === 'ArrowDown' || e.key === 'ArrowUp' || e.key === 'Enter') {
                e.preventDefault();
                const items = box.querySelectorAll('.variable-suggestion');
                if (e.key === 'Enter') {
                    const selected = box.querySelector('.variable-suggestion--selected');
                    if (selected) selected.click();
                } else {
                    // Navigate suggestions
                    const current = box.querySelector('.variable-suggestion--selected');
                    const idx = current ? Array.from(items).indexOf(current) : -1;
                    const next = e.key === 'ArrowDown' ? idx + 1 : idx - 1;
                    items.forEach(i => i.classList.remove('variable-suggestion--selected'));
                    if (items[Math.max(0, Math.min(next, items.length - 1))]) {
                        items[Math.max(0, Math.min(next, items.length - 1))].classList.add('variable-suggestion--selected');
                    }
                }
            }
        });
    },

    showSuggestions(partial, input, replaceStart) {
        this.hideSuggestions();
        const vars = this.variables;
        const keys = Object.keys(vars).filter(k =>
            !partial || k.toLowerCase().includes(partial.toLowerCase())
        );
        if (!keys.length) return;

        const box = document.createElement('div');
        box.className = 'variable-suggestions';
        keys.forEach(key => {
            const item = document.createElement('div');
            item.className = 'variable-suggestion';
            item.innerHTML = `
                <span class="variable-suggestion__key">{{${key}}}</span>
                <span class="variable-suggestion__value">${ApexClient.utils.escapeHtml(vars[key] || '')}</span>
            `;
            item.addEventListener('mousedown', (e) => {
                e.preventDefault();
                const val = input.value;
                const before = val.substring(0, replaceStart);
                const after = val.substring(input.selectionStart);
                const cursor = val.substring(replaceStart, input.selectionStart);
                const afterBrace = cursor.includes('}}') ? cursor.substring(cursor.indexOf('}}') + 2) : '';
                input.value = before + '{{' + key + '}}' + afterBrace + after;
                this.hideSuggestions();
                input.focus();
            });
            box.appendChild(item);
        });
        input.parentElement.appendChild(box);
    },

    hideSuggestions() {
        document.querySelector('.variable-suggestions')?.remove();
    },

    setVariables(vars) {
        this.variables = vars;
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.environment?.init());
