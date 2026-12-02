(() => {
    'use strict';
    const sidebar = document.getElementById('app-sidebar');
    const toggles = document.querySelectorAll('[data-nav-toggle]');
    const desktop = matchMedia('(min-width: 961px)');
    const backdrop = document.createElement('div');
    backdrop.className = 'nav-backdrop';
    backdrop.hidden = true;
    document.body.append(backdrop);
    let previousFocus;
    const closeMenu = () => {
        sidebar?.classList.remove('is-open');
        if (sidebar) sidebar.inert = !desktop.matches;
        backdrop.hidden = true;
        toggles.forEach(button => button.setAttribute('aria-expanded', 'false'));
        document.body.style.overflow = '';
    };
    toggles.forEach(button => button.addEventListener('click', () => {
        if (!backdrop.hidden) { closeMenu(); previousFocus?.focus(); return; }
        previousFocus = button;
        if (sidebar) sidebar.inert = false;
        sidebar?.classList.add('is-open');
        backdrop.hidden = false;
        toggles.forEach(toggle => toggle.setAttribute('aria-expanded', 'true'));
        document.body.style.overflow = 'hidden';
        sidebar?.querySelector('[data-nav-toggle]')?.focus();
    }));
    backdrop.addEventListener('click', () => { closeMenu(); previousFocus?.focus(); });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && !backdrop.hidden) { closeMenu(); previousFocus?.focus(); }
        if (event.key === 'Tab' && !backdrop.hidden && sidebar) {
            const focusable = [...sidebar.querySelectorAll('a[href],button:not([disabled])')].filter(el => el.getClientRects().length);
            const first = focusable[0], last = focusable.at(-1);
            if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
            else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
        }
    });
    desktop.addEventListener('change', () => {
        if (desktop.matches) closeMenu();
        else if (sidebar) sidebar.inert = !sidebar.classList.contains('is-open');
    });
    closeMenu();
    document.querySelectorAll('[data-dialog-open]').forEach(button => button.addEventListener('click', () => {
        document.getElementById(button.dataset.dialogOpen)?.showModal();
    }));
    document.querySelectorAll('[data-dialog-close]').forEach(button => button.addEventListener('click', () => button.closest('dialog')?.close()));
    // All server mutations use normal forms. If asynchronous features are added,
    // use axios with the server's CSRF token rather than fetch/XMLHttpRequest.
})();
