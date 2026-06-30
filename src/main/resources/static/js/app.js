/**
 * ApexClient — Application Core
 * Namespace, state management, initialization, event bus
 */
window.ApexClient = window.ApexClient || {};

ApexClient.state = {
    activeRequestId: null,
    activeEnvironmentId: null,
    activeWorkspaceId: null,
    activeCollectionId: null,
    lastHistoryId: null,
    theme: 'dark'
};

ApexClient.events = new EventTarget();

ApexClient.on = function(event, fn) {
    ApexClient.events.addEventListener(event, fn);
};

ApexClient.emit = function(event, detail) {
    ApexClient.events.dispatchEvent(new CustomEvent(event, { detail }));
};

ApexClient.init = function() {
    // Load stored preferences
    const storedTheme = localStorage.getItem('apexclient-theme');
    if (storedTheme) {
        ApexClient.state.theme = storedTheme;
        document.documentElement.setAttribute('data-theme', storedTheme);
    }

    // Initialize all modules
    if (ApexClient.keyboard) ApexClient.keyboard.init();
    if (ApexClient.toast) ApexClient.toast.init();

    // Listen for HTMX events to coordinate modules
    document.body.addEventListener('htmx:afterSwap', function(evt) {
        const target = evt.detail.target;
        if (target.id === 'response-viewer') {
            ApexClient.emit('response:updated', { target });
        }
    });

    document.body.addEventListener('htmx:beforeSend', function() {
        // Could show a subtle loading indicator
    });

    console.log('%c🦊 ApexClient %cready',
        'font-weight:bold;color:var(--color-accent,#7c8cf8)',
        'color:var(--color-text-secondary,#9498b0)');
};

document.addEventListener('DOMContentLoaded', () => ApexClient.init());
