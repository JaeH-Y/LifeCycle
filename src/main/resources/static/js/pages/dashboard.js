(() => {
    'use strict';
    const buttons = document.querySelectorAll('[data-chart-mode]');
    buttons.forEach(button => button.addEventListener('click', () => {
        const table = button.dataset.chartMode === 'table';
        document.getElementById('cost-chart').hidden = table;
        document.getElementById('cost-table').hidden = !table;
        buttons.forEach(el => {
            const active = el === button;
            el.classList.toggle('is-active', active);
            el.setAttribute('aria-pressed', String(active));
        });
    }));
})();
