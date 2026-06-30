/**
 * ApexClient — Keyboard Shortcuts
 */
ApexClient.keyboard = {
    shortcuts: {
        'Ctrl+Enter':       { action: 'sendRequest',    label: 'Send Request' },
        'Ctrl+S':           { action: 'saveRequest',    label: 'Save Request' },
        'Ctrl+E':           { action: 'toggleEnv',      label: 'Environment Switcher' },
        'Ctrl+G':           { action: 'generateCode',   label: 'Generate Code' },
        'Ctrl+/':           { action: 'focusUrl',       label: 'Focus URL Bar' },
        'Ctrl+D':           { action: 'duplicate',      label: 'Duplicate Request' },
        'Ctrl+Shift+F':     { action: 'focusSearch',    label: 'Search Collections' },
        'Ctrl+N':           { action: 'newRequest',     label: 'New Request' },
        'Ctrl+Shift+N':     { action: 'newCollection',  label: 'New Collection' },
        'Ctrl+W':           { action: 'closeTab',       label: 'Close Current Tab' },
        'Ctrl+Shift+T':     { action: 'toggleTheme',    label: 'Toggle Theme' },
        'Ctrl+`:':          { action: 'toggleDebug',    label: 'Toggle Debug Console' },
        'Escape':           { action: 'closeModal',     label: 'Close Modal' },
    },

    init() {
        document.addEventListener('keydown', (e) => {
            // Don't intercept when typing in inputs/textareas (except for Escape, Enter combos)
            const tag = e.target.tagName;
            const isInput = tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT';

            const mod = e.ctrlKey || e.metaKey;
            const shift = e.shiftKey;
            const key = e.key;

            // Escape always works
            if (key === 'Escape') {
                ApexClient.keyboard.handle('closeModal', e);
                return;
            }

            // Ctrl+Enter always works (even in inputs)
            if (mod && key === 'Enter') {
                ApexClient.keyboard.handle('sendRequest', e);
                return;
            }

            // Ctrl+S works even in inputs for save
            if (mod && key === 's' && !shift) {
                e.preventDefault();
                ApexClient.keyboard.handle('saveRequest', e);
                return;
            }

            // Don't fire other shortcuts while typing
            if (isInput && key !== 'Escape') return;

            // Resolve shortcut
            let combo = '';
            if (mod) combo += 'Ctrl+';
            if (shift) combo += 'Shift+';
            combo += key.length === 1 ? key.toUpperCase() : key;

            const shortcut = ApexClient.keyboard.shortcuts[combo];
            if (shortcut) {
                e.preventDefault();
                ApexClient.keyboard.handle(shortcut.action, e);
            }
        });
    },

    handle(action, event) {
        switch (action) {
            case 'sendRequest':
                document.querySelector('.btn--send')?.click();
                break;
            case 'focusUrl':
                document.querySelector('.url-bar__url input')?.focus();
                break;
            case 'closeModal':
                document.querySelector('.modal-overlay')?.classList.add('closing');
                setTimeout(() => document.querySelector('.modal-overlay')?.remove(), 200);
                break;
            case 'toggleTheme':
                const current = document.documentElement.getAttribute('data-theme');
                const next = current === 'light' ? 'dark' : 'light';
                document.documentElement.setAttribute('data-theme', next);
                localStorage.setItem('apexclient-theme', next);
                ApexClient.state.theme = next;
                break;
            case 'generateCode':
                ApexClient.emit('codegen:open');
                break;
            case 'toggleEnv':
                ApexClient.emit('environment:open');
                break;
            case 'toggleDebug':
                ApexClient.emit('debug:toggle');
                break;
            case 'newRequest':
                ApexClient.emit('request:new');
                break;
            case 'saveRequest':
                ApexClient.emit('request:save');
                break;
            case 'duplicate':
                ApexClient.emit('request:duplicate');
                break;
            default:
                console.debug('Shortcut not implemented:', action);
        }
    }
};
