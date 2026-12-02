(() => {
    'use strict';
    const toggle = document.getElementById('toggle-annotations');
    toggle.addEventListener('click', () => {
        const visible = toggle.getAttribute('aria-pressed') !== 'true';
        toggle.setAttribute('aria-pressed', String(visible));
        toggle.textContent = visible ? '편집 이력 숨기기' : '편집 이력 표시';
        document.querySelectorAll('[data-annotation]').forEach(annotation => { annotation.hidden = !visible; });
    });
})();
