(() => {
    'use strict';
    const form = document.getElementById('history-filter');
    const rows = [...document.querySelectorAll('[data-history-row]')];
    const params = new URLSearchParams(location.search);
    ['category', 'sort'].forEach(name => { if (params.has(name)) form.elements[name].value = params.get(name); });
    const filter = () => {
        const query = form.elements.q.value.trim().toLocaleLowerCase('ko');
        const category = form.elements.category.value;
        let count = 0;
        rows.sort((a, b) => form.elements.sort.value === 'cost-desc'
            ? Number(b.dataset.cost) - Number(a.dataset.cost)
            : b.dataset.date.localeCompare(a.dataset.date));
        rows.forEach(row => {
            row.hidden = !(row.textContent.toLocaleLowerCase('ko').includes(query) && (!category || row.dataset.category === category));
            if (!row.hidden) count++;
            document.getElementById('history-rows').insertBefore(row, document.getElementById('history-empty'));
        });
        document.getElementById('history-visible-count').textContent = count;
        document.getElementById('history-empty').hidden = count > 0;
    };
    form.addEventListener('submit', event => { event.preventDefault(); filter(); });
    form.addEventListener('input', filter);
    form.addEventListener('change', filter);
    filter();
    const recordDialog = document.getElementById('record-dialog');
    if (recordDialog.dataset.open === 'true') recordDialog.showModal();
})();
