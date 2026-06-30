/**
 * ApexClient — Collections Sidebar
 * Tree expand/collapse, context menu, drag-and-drop
 */
ApexClient.collections = {
    expandedNodes: new Set(),

    init() {
        this.loadExpandedState();
        this.bindTreeEvents();
        this.bindContextMenu();
        this.bindDragDrop();
        this.bindFilter();

        ApexClient.on('collection:refresh', () => this.refresh());
    },

    loadExpandedState() {
        try {
            const stored = localStorage.getItem('apexclient-expanded');
            if (stored) this.expandedNodes = new Set(JSON.parse(stored));
        } catch {}
    },

    saveExpandedState() {
        localStorage.setItem('apexclient-expanded', JSON.stringify([...this.expandedNodes]));
    },

    bindTreeEvents() {
        const tree = document.querySelector('.sidebar__tree');
        if (!tree) return;

        tree.addEventListener('click', (e) => {
            // Handle action buttons (🗑️ delete, 📋 duplicate)
            const actionBtn = e.target.closest('button');
            if (actionBtn && actionBtn.closest('.tree-item__actions')) {
                const item = actionBtn.closest('.tree-item');
                const title = actionBtn.getAttribute('title') || '';
                if (title.includes('Delete')) {
                    this.handleContextAction('delete', item);
                } else if (title.includes('Duplicate')) {
                    this.handleContextAction('duplicate', item);
                }
                return;
            }

            const toggle = e.target.closest('.tree-item__toggle');
            if (toggle) {
                const item = toggle.closest('.tree-item');
                const id = item.dataset.id;
                toggle.classList.toggle('tree-item__toggle--expanded');
                if (this.expandedNodes.has(id)) {
                    this.expandedNodes.delete(id);
                } else {
                    this.expandedNodes.add(id);
                }
                this.saveExpandedState();
                item.nextElementSibling?.classList.toggle('hidden');
                return;
            }

            const item = e.target.closest('.tree-item');
            if (item && !e.target.closest('.tree-item__actions')) {
                this.selectItem(item);
            }
        });

        // Double-click to rename
        tree.addEventListener('dblclick', (e) => {
            const nameEl = e.target.closest('.tree-item__name');
            if (nameEl) {
                this.startRename(nameEl.closest('.tree-item'));
            }
        });
    },

    async selectItem(item) {
        document.querySelectorAll('.tree-item--active').forEach(i => i.classList.remove('tree-item--active'));
        item.classList.add('tree-item--active');

        const id = item.dataset.id;
        const type = item.dataset.type;

        if (type === 'request') {
            ApexClient.state.activeRequestId = parseInt(id);
            // Load full request data via JSON and populate the form
            try {
                const resp = await fetch('/api/v1/requests/' + id + '/json');
                if (!resp.ok) throw new Error('Failed to load request');
                const requestData = await resp.json();
                ApexClient.requestBuilder?.loadRequest(requestData);
            } catch (err) {
                console.error('Failed to load request:', err);
                ApexClient.toast?.show('Failed to load request', 'error');
            }
        } else if (type === 'collection') {
            ApexClient.state.activeCollectionId = parseInt(id);
        }
    },

    startRename(item) {
        const nameEl = item.querySelector('.tree-item__name');
        const oldName = nameEl.textContent;
        const input = document.createElement('input');
        input.className = 'input input--sm';
        input.value = oldName;
        input.style.width = '100%';
        nameEl.replaceWith(input);
        input.focus();
        input.select();

        const finish = async () => {
            const newName = input.value.trim() || oldName;
            const id = item.dataset.id;
            const type = item.dataset.type;
            const nameSpan = document.createElement('span');
            nameSpan.className = 'tree-item__name';
            nameSpan.textContent = newName;
            input.replaceWith(nameSpan);

            try {
                const endpoint = type === 'request'
                    ? '/api/v1/requests/' + id
                    : '/api/v1/collections/' + id;
                await fetch(endpoint, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ name: newName })
                });
            } catch (err) {
                nameSpan.textContent = oldName;
            }
        };

        input.addEventListener('blur', finish);
        input.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') finish();
            if (e.key === 'Escape') { input.value = oldName; finish(); }
        });
    },

    bindContextMenu() {
        const tree = document.querySelector('.sidebar__tree');
        if (!tree) return;

        tree.addEventListener('contextmenu', (e) => {
            const item = e.target.closest('.tree-item');
            if (!item) return;
            e.preventDefault();
            this.showContextMenu(e.clientX, e.clientY, item);
        });

        document.addEventListener('click', () => {
            document.querySelector('.context-menu')?.remove();
        });
    },

    showContextMenu(x, y, item) {
        document.querySelector('.context-menu')?.remove();

        const menu = document.createElement('div');
        menu.className = 'context-menu';
        menu.style.left = x + 'px';
        menu.style.top = y + 'px';

        const type = item.dataset.type;
        const isFolder = item.dataset.isFolder === 'true' || type === 'collection';

        const items = [
            isFolder ? { label: 'New Request',   action: 'newRequest',   icon: '➕' } : null,
            isFolder ? { label: 'New Folder',    action: 'newFolder',    icon: '📁' } : null,
            { label: 'Rename',        action: 'rename',        icon: '✏️' },
            { label: 'Duplicate',     action: 'duplicate',     icon: '📋' },
            { separate: true },
            { label: 'Delete',        action: 'delete',        icon: '🗑️', danger: true },
        ];

        items.filter(Boolean).forEach(it => {
            if (it.separate) {
                const sep = document.createElement('div');
                sep.className = 'context-menu__separator';
                menu.appendChild(sep);
            } else {
                const el = document.createElement('div');
                el.className = 'context-menu__item' + (it.danger ? ' context-menu__item--danger' : '');
                el.innerHTML = `<span>${it.icon}</span> ${it.label}`;
                el.addEventListener('click', () => this.handleContextAction(it.action, item));
                menu.appendChild(el);
            }
        });

        document.body.appendChild(menu);

        // Keep in viewport
        const r = menu.getBoundingClientRect();
        if (r.right > window.innerWidth) menu.style.left = (x - r.width) + 'px';
        if (r.bottom > window.innerHeight) menu.style.top = (y - r.height) + 'px';
    },

    handleContextAction(action, item) {
        document.querySelector('.context-menu')?.remove();
        const id = item.dataset.id;
        const type = item.dataset.type;

        switch (action) {
            case 'rename':
                this.startRename(item);
                break;
            case 'delete':
                if (confirm('Delete this item?')) {
                    const endpoint = type === 'request' ? '/api/v1/requests/' : '/api/v1/collections/';
                    fetch(endpoint + id, { method: 'DELETE' })
                        .then(r => {
                            if (!r.ok) throw new Error('Delete failed: ' + r.status);
                            ApexClient.toast?.show('Deleted successfully', 'success');
                            this.refresh();
                            // Clear the request builder if we deleted the active request
                            if (type === 'request' && parseInt(id) === ApexClient.state.activeRequestId) {
                                ApexClient.requestBuilder?.clear();
                            }
                        })
                        .catch(err => {
                            ApexClient.toast?.show('Delete failed: ' + err.message, 'error');
                        });
                }
                break;
            case 'newRequest':
                ApexClient.state.activeCollectionId = parseInt(id);
                ApexClient.emit('request:new');
                break;
            case 'duplicate':
                const dupEndpoint = type === 'request' ? '/api/v1/requests/' : '/api/v1/collections/';
                fetch(dupEndpoint + id + '/duplicate', { method: 'POST' }).then(() => this.refresh());
                break;
        }
    },

    bindDragDrop() {
        const tree = document.querySelector('.sidebar__tree');
        if (!tree) return;

        tree.addEventListener('dragstart', (e) => {
            const item = e.target.closest('.tree-item');
            if (!item) return;
            e.dataTransfer.setData('text/plain', JSON.stringify({
                id: item.dataset.id,
                type: item.dataset.type
            }));
            item.style.opacity = '0.5';
        });

        tree.addEventListener('dragend', (e) => {
            const item = e.target.closest('.tree-item');
            if (item) item.style.opacity = '1';
        });

        tree.addEventListener('dragover', (e) => e.preventDefault());

        tree.addEventListener('drop', async (e) => {
            e.preventDefault();
            const target = e.target.closest('.tree-item');
            if (!target) return;

            const data = JSON.parse(e.dataTransfer.getData('text/plain'));
            const targetId = target.dataset.id;
            const targetType = target.dataset.type;

            if (targetType === 'collection') {
                const endpoint = data.type === 'request' ? '/api/v1/requests/' : '/api/v1/collections/';
                try {
                    await fetch(endpoint + data.id + '/move', {
                        method: 'PATCH',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ collectionId: parseInt(targetId), sortOrder: 0 })
                    });
                    this.refresh();
                } catch (err) {
                    console.error('Move failed:', err);
                }
            }
        });
    },

    bindFilter() {
        const input = document.querySelector('.sidebar__filter input');
        if (!input) return;

        input.addEventListener('input', ApexClient.utils.debounce(() => {
            const q = input.value.toLowerCase();
            document.querySelectorAll('.tree-item').forEach(item => {
                const name = (item.querySelector('.tree-item__name')?.textContent || '').toLowerCase();
                const url = (item.dataset.url || '').toLowerCase();
                item.style.display = (name.includes(q) || url.includes(q)) ? '' : 'none';
            });
        }, 200));
    },

    refresh() {
        const tree = document.getElementById('sidebar-tree');
        if (tree) {
            htmx.ajax('GET', '/api/v1/workspaces/1/collections', '#sidebar-tree');
        }
    }
};

document.addEventListener('DOMContentLoaded', () => ApexClient.collections?.init());
