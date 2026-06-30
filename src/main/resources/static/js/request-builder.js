/**
 * ApexClient — Request Builder
 * Manages the request form: method, URL, headers, body, auth
 */
ApexClient.requestBuilder = {
    init() {
        this.methodSelect = document.querySelector('.url-bar__method select');
        this.urlInput = document.querySelector('.url-bar__url input');
        this.sendBtn = document.querySelector('.btn--send');
        this.saveBtn = document.querySelector('.btn--save');
        this.tabs = document.querySelectorAll('.request-tabs .tab');
        this.panels = document.querySelectorAll('.request-panel');
        this.dirty = false;
        this._autoSavePending = false;

        this.bindTabs();
        this.bindSend();
        this.bindSave();
        this.bindMethodChange();
        this.bindBodyTypeChange();
        this.bindKeyValueEditor();
        this.bindAutoSave();
        this.bindBeforeUnload();

        // Listen for external events
        ApexClient.on('request:save', () => this.save());
        ApexClient.on('request:new', () => this.clear());
    },

    /**
     * Auto-save on changes (debounced 1.5s after last keystroke).
     */
    bindAutoSave() {
        const handler = ApexClient.utils.debounce(() => {
            if (this.dirty && this.urlInput?.value.trim()) {
                this._autoSavePending = true;
                this.save(true); // silent save — no toast on success
            }
        }, 1500);

        // Watch URL changes
        this.urlInput?.addEventListener('input', () => { this.dirty = true; handler(); });

        // Watch body changes on ALL body textareas
        document.querySelectorAll('.body-editor__textarea').forEach(ta => {
            ta.addEventListener('input', () => { this.dirty = true; handler(); });
        });

        // Watch method changes
        this.methodSelect?.addEventListener('change', () => { this.dirty = true; handler(); });

        // Watch header/param changes via delegation on kv-editors
        document.querySelectorAll('.kv-editor').forEach(editor => {
            editor.addEventListener('input', () => { this.dirty = true; handler(); });
        });
    },

    /**
     * Warn before leaving if there are unsaved changes.
     */
    bindBeforeUnload() {
        window.addEventListener('beforeunload', (e) => {
            if (this.dirty && this.urlInput?.value.trim()) {
                e.preventDefault();
                e.returnValue = 'You have unsaved changes. Leave anyway?';
                return e.returnValue;
            }
        });
    },

    bindTabs() {
        this.tabs.forEach(tab => {
            tab.addEventListener('click', () => {
                const panelId = tab.dataset.panel;
                this.tabs.forEach(t => t.classList.remove('tab--active'));
                tab.classList.add('tab--active');
                this.panels.forEach(p => p.classList.remove('request-panel--active'));
                document.getElementById(panelId)?.classList.add('request-panel--active');
            });
        });
    },

    bindSend() {
        if (!this.sendBtn) return;
        this.sendBtn.addEventListener('click', () => this.send());
    },

    bindSave() {
        if (!this.saveBtn) return;
        this.saveBtn.addEventListener('click', () => this.save());
    },

    bindMethodChange() {
        if (!this.methodSelect) return;
        this.methodSelect.addEventListener('change', () => {
            const method = this.methodSelect.value;
            this.methodSelect.style.color = ApexClient.utils.methodColor(method);
            const bodyTypeSelect = document.querySelector('.body-editor__type-select select');
            if (method === 'GRAPHQL' && bodyTypeSelect) {
                bodyTypeSelect.value = 'GRAPHQL_QUERY';
                bodyTypeSelect.dispatchEvent(new Event('change'));
            }
        });
    },

    bindBodyTypeChange() {
        const select = document.querySelector('.body-editor__type-select select');
        if (!select) return;
        select.addEventListener('change', () => {
            const type = select.value;
            document.querySelectorAll('.body-editor__panel').forEach(p => p.style.display = 'none');
            const panel = document.getElementById('body-panel-' + type.toLowerCase());
            if (panel) panel.style.display = 'block';

            // Auto-set Content-Type header based on body type
            this.autoSetContentType(type);
        });
    },

    /**
     * Automatically add/update Content-Type header when body type changes.
     */
    autoSetContentType(bodyType) {
        const contentTypeMap = {
            'JSON':                      'application/json',
            'GRAPHQL_QUERY':             'application/json',
            'FORM_DATA':                 'multipart/form-data',
            'X_WWW_FORM_URLENCODED':     'application/x-www-form-urlencoded',
        };

        const expectedCT = contentTypeMap[bodyType];
        if (!expectedCT) return;

        // Look for existing Content-Type header
        const rows = document.querySelectorAll('#panel-headers .kv-row');
        let ctRow = null;

        rows.forEach(row => {
            const keyInput = row.querySelector('input[placeholder="Key"]');
            if (keyInput && keyInput.value.toLowerCase() === 'content-type') {
                ctRow = row;
            }
        });

        if (ctRow) {
            // Update existing Content-Type
            const valueInput = ctRow.querySelectorAll('input[type="text"]')[1];
            if (valueInput && !valueInput.value) {
                valueInput.value = expectedCT;
            }
        } else {
            // Add new Content-Type header at the top of the headers panel
            const rowsContainer = document.querySelector('#panel-headers .kv-editor__rows');
            if (rowsContainer) {
                const row = document.createElement('div');
                row.className = 'kv-row';
                row.innerHTML = `
                    <input type="checkbox" class="kv-row__checkbox" checked title="Enable/Disable">
                    <input type="text" class="input input--sm" value="Content-Type" style="flex:1;color:var(--color-accent)">
                    <input type="text" class="input input--sm" value="${expectedCT}" style="flex:2">
                    <span class="kv-row__remove" title="Remove">✕</span>
                `;
                rowsContainer.insertBefore(row, rowsContainer.firstChild);
            }
        }
    },

    bindKeyValueEditor() {
        document.querySelectorAll('.kv-editor').forEach(editor => {
            const addBtn = editor.querySelector('.kv-editor__add-btn');
            if (addBtn) {
                addBtn.addEventListener('click', () => this.addKvRow(editor));
            }
            editor.addEventListener('click', (e) => {
                if (e.target.closest('.kv-row__remove')) {
                    e.target.closest('.kv-row').remove();
                }
            });
        });
    },

    addKvRow(editor) {
        const rows = editor.querySelector('.kv-editor__rows') || editor;
        const row = document.createElement('div');
        row.className = 'kv-row';
        row.innerHTML = `
            <input type="checkbox" class="kv-row__checkbox" checked title="Enable/Disable">
            <input type="text" class="input input--sm" placeholder="Key" style="flex:1">
            <input type="text" class="input input--sm" placeholder="Value" style="flex:2">
            <span class="kv-row__remove" title="Remove">✕</span>
        `;
        rows.appendChild(row);
        row.querySelector('input[placeholder="Key"]').focus();
    },

    collectData() {
        const method = this.methodSelect?.value || 'GET';
        const url = this.urlInput?.value || '';
        const bodyType = document.querySelector('.body-editor__type-select select')?.value || 'NONE';
        // Get body from the currently visible panel
        const visibleTextarea = document.querySelector('.body-editor__panel:not([style*="display: none"]) .body-editor__textarea')
                             || document.querySelector('#body-panel-json .body-editor__textarea');
        const body = visibleTextarea?.value || '';

        const headers = [];
        document.querySelectorAll('#panel-headers .kv-row').forEach(row => {
            const inputs = row.querySelectorAll('input[type="text"]');
            const checkbox = row.querySelector('input[type="checkbox"]');
            if (inputs[0]?.value) {
                headers.push({
                    key: inputs[0].value,
                    value: inputs[1]?.value || '',
                    enabled: checkbox?.checked ?? true
                });
            }
        });

        const queryParams = [];
        document.querySelectorAll('#panel-params .kv-row').forEach(row => {
            const inputs = row.querySelectorAll('input[type="text"]');
            const checkbox = row.querySelector('input[type="checkbox"]');
            if (inputs[0]?.value) {
                queryParams.push({
                    key: inputs[0].value,
                    value: inputs[1]?.value || '',
                    enabled: checkbox?.checked ?? true
                });
            }
        });

        return {
            method,
            url,
            bodyType,
            body,
            headersJson: JSON.stringify(headers),
            queryParamsJson: JSON.stringify(queryParams)
        };
    },

    async send() {
        const data = this.collectData();
        if (!data.url) {
            ApexClient.toast?.show('Please enter a URL', 'warning');
            return;
        }

        this.sendBtn.disabled = true;
        this.sendBtn.textContent = 'Sending...';

        // Log the outgoing request to debug console
        ApexClient.debugConsole?.logRequest(data);

        try {
            const resp = await fetch('/api/v1/requests/send-adhoc', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            if (!resp.ok) {
                const errText = await resp.text();
                throw new Error(errText);
            }

            const result = await resp.json();

            // Store last history ID for test scripts
            ApexClient.state.lastHistoryId = result.historyId;

            // Render response viewer from JSON data
            ApexClient.responseViewer?.renderFromData(result);

            // Render debug console traffic
            ApexClient.debugConsole?.showTraffic(result);

            // Auto-open debug console to show timing
            ApexClient.debugConsole?.open();

            ApexClient.emit('response:updated', result);
        } catch (err) {
            ApexClient.toast?.show('Request failed: ' + err.message, 'error');
            ApexClient.debugConsole?.log('error', 'Request failed: ' + err.message);
            ApexClient.debugConsole?.open();
        } finally {
            this.sendBtn.disabled = false;
            this.sendBtn.textContent = '▶ Send';
        }
    },

    async save(silent = false) {
        const data = this.collectData();
        if (!data.url) return;

        const id = ApexClient.state.activeRequestId;
        const collectionId = ApexClient.state.activeCollectionId || 1;

        try {
            let resp;
            if (id) {
                resp = await fetch('/api/v1/requests/' + id, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(data)
                });
            } else {
                resp = await fetch('/api/v1/collections/' + collectionId + '/requests', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ ...data, name: data.url || 'Untitled Request' })
                });
            }
            if (resp.ok) {
                const saved = await resp.json();
                ApexClient.state.activeRequestId = saved.id;
                this.dirty = false;
                this._autoSavePending = false;
                if (!silent) {
                    ApexClient.toast?.show('Request saved', 'success');
                }
                ApexClient.emit('collection:refresh');
            }
        } catch (err) {
            if (!silent) {
                ApexClient.toast?.show('Save failed: ' + err.message, 'error');
            }
        }
    },

    clear() {
        if (this.methodSelect) this.methodSelect.value = 'GET';
        if (this.urlInput) this.urlInput.value = '';
        const ta = document.querySelector('.body-editor__textarea');
        if (ta) ta.value = '';
        ApexClient.state.activeRequestId = null;
        this.dirty = false;
    },

    /**
     * Load a saved request into the form fields.
     * Called when clicking a request in the sidebar.
     */
    loadRequest(data) {
        // Set method
        if (this.methodSelect) {
            this.methodSelect.value = data.method || 'GET';
            this.methodSelect.style.color = ApexClient.utils.methodColor(data.method);
        }

        // Set URL
        if (this.urlInput) {
            this.urlInput.value = data.url || '';
        }

        // Set body type + content
        const bodyTypeSelect = document.querySelector('.body-editor__type-select select');
        if (bodyTypeSelect) {
            bodyTypeSelect.value = data.bodyType || 'NONE';
            bodyTypeSelect.dispatchEvent(new Event('change'));
        }
        // Find the VISIBLE textarea (correct panel after change event)
        const bodyTextarea = document.querySelector('.body-editor__panel[style*="block"] .body-editor__textarea')
                          || document.querySelector('.body-editor__panel:not([style*="none"]) .body-editor__textarea')
                          || document.querySelector('#body-panel-json .body-editor__textarea');
        // @JsonProperty("body") → JSON field is "body", not "bodyContent"
        const bodyValue = data.body || data.bodyContent || '';
        if (bodyTextarea) {
            bodyTextarea.value = (data.bodyType === 'NONE' || !bodyValue) ? '' : bodyValue;
        }

        // Populate headers
        this._populateKeyValues('panel-headers', data.headersJson);

        // Populate query params
        this._populateKeyValues('panel-params', data.queryParamsJson);

        // Populate test script
        const testTextarea = document.querySelector('.test-script-editor');
        if (testTextarea) {
            testTextarea.value = data.testScript || '';
        }

        // Set state
        ApexClient.state.activeRequestId = data.id;
        this.dirty = false;
    },

    /**
     * Fill a key-value editor panel from a JSON string.
     */
    _populateKeyValues(panelId, jsonStr) {
        const panel = document.getElementById(panelId);
        if (!panel) return;

        const rowsContainer = panel.querySelector('.kv-editor__rows');
        if (!rowsContainer) return;

        // Clear existing rows
        rowsContainer.innerHTML = '';

        let pairs = [];
        try {
            pairs = JSON.parse(jsonStr || '[]');
        } catch (e) {
            pairs = [];
        }

        if (pairs.length === 0) {
            // Add one empty row
            this.addKvRow(rowsContainer.closest('.kv-editor') || panel.querySelector('.kv-editor'));
            return;
        }

        pairs.forEach(pair => {
            const row = document.createElement('div');
            row.className = 'kv-row';
            row.innerHTML = `
                <input type="checkbox" class="kv-row__checkbox" ${pair.enabled !== false ? 'checked' : ''} title="Enable/Disable">
                <input type="text" class="input input--sm" value="${ApexClient.utils.escapeHtml(pair.key || '')}" placeholder="Key" style="flex:1">
                <input type="text" class="input input--sm" value="${ApexClient.utils.escapeHtml(pair.value || '')}" placeholder="Value" style="flex:2">
                <span class="kv-row__remove" title="Remove">✕</span>
            `;
            rowsContainer.appendChild(row);
        });
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.requestBuilder?.init());
