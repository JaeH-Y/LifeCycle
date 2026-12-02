(() => {
    'use strict';
    // Native form validation and server POST are used for all settings.
    // Do not show a success message until the Controller confirms the save.
    document.querySelectorAll('.switch input').forEach(input => {
        const sync = () => input.setAttribute('aria-checked', String(input.checked));
        input.setAttribute('role', 'switch');
        input.addEventListener('change', sync);
        sync();
    });
})();
