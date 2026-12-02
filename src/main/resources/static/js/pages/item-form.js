(() => {
    'use strict';
    const container = document.getElementById('parts-container');
    const template = container.querySelector('[data-part]').cloneNode(true);
    const reindex = () => {
        const parts = [...container.querySelectorAll('[data-part]')];
        parts.forEach((part, index) => {
            part.querySelector('legend').textContent = `소모품 ${index + 1}`;
            part.querySelector('[data-part-heading]').textContent = `소모품 ${index + 1}`;
            const remove = part.querySelector('[data-remove-part]');
            remove.disabled = parts.length === 1;
            remove.setAttribute('aria-label', `소모품 ${index + 1} 삭제`);
            part.querySelectorAll('[data-field]').forEach(field => {
                const label = part.querySelector(`label[for="${field.id}"]`);
                field.id = `part-${index}-${field.dataset.field}`;
                field.name = `parts[${index}].${field.dataset.field}`;
                label.htmlFor = field.id;
            });
        });
        document.getElementById('part-count').textContent = parts.length;
    };
    document.getElementById('add-part').addEventListener('click', () => {
        const part = template.cloneNode(true);
        part.querySelectorAll('input').forEach(input => { input.value = ''; });
        container.append(part);
        reindex();
        part.querySelector('input').focus();
    });
    container.addEventListener('click', event => {
        const button = event.target.closest('[data-remove-part]');
        if (!button || container.children.length <= 1) return;
        button.closest('[data-part]').remove();
        reindex();
        document.getElementById('add-part').focus();
    });
    reindex();
})();
