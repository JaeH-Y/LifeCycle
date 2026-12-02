(() => {
    'use strict';
    const form = document.getElementById('parts-filter');
    const status = new URLSearchParams(location.search).get('status');
    if (status) form.elements.status.value = status;
    const groups = [...document.querySelectorAll('.parts-group')];
    const filter = () => {
        const query = form.elements.q.value.trim().toLocaleLowerCase('ko');
        const state = form.elements.status.value;
        let total = 0;
        groups.forEach(group => {
            let visible = 0;
            const heading = group.querySelector('summary').textContent.toLocaleLowerCase('ko');
            group.querySelectorAll('[data-part-row]').forEach(row => {
                const matches = (!state || state === row.dataset.status) && (heading + row.textContent.toLocaleLowerCase('ko')).includes(query);
                row.hidden = !matches;
                if (matches) visible++;
            });
            group.hidden = visible === 0;
            total += visible;
        });
        document.getElementById('parts-empty').hidden = total > 0;
    };
    form.addEventListener('submit', event => { event.preventDefault(); filter(); });
    form.addEventListener('input', filter);
    form.addEventListener('change', filter);
    const button = document.getElementById('expand-all');
    const syncExpand = () => {
        const allOpen = groups.length > 0 && groups.every(group => group.open);
        button.textContent = allOpen ? '모두 접기' : '모두 펼치기';
        button.setAttribute('aria-expanded', String(allOpen));
    };
    button.addEventListener('click', () => {
        const expand = !groups.every(group => group.open);
        groups.forEach(group => { group.open = expand; });
        syncExpand();
    });
    groups.forEach(group => group.addEventListener('toggle', syncExpand));
    filter(); syncExpand();
})();
