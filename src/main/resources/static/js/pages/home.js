(() => {
    'use strict';
    const search = document.getElementById('item-search');
    const cards = [...document.querySelectorAll('#item-grid .item-card')];
    let category = '전체';
    const filter = () => {
        const query = (search?.value || '').trim().toLocaleLowerCase('ko');
        let count = 0;
        cards.forEach(card => {
            const matches = (category === '전체' || card.dataset.category === category)
                && card.dataset.search.toLocaleLowerCase('ko').includes(query);
            card.hidden = !matches;
            if (matches) count++;
        });
        document.getElementById('visible-item-count').textContent = count;
        document.getElementById('home-empty').hidden = count !== 0;
    };
    document.querySelectorAll('[data-category]').forEach(button => {
        if (button.tagName !== 'BUTTON') return;
        button.addEventListener('click', () => {
            category = category === button.dataset.category ? '전체' : button.dataset.category;
            document.querySelectorAll('.category-grid button').forEach(el => el.setAttribute('aria-pressed', String(el.dataset.category === category)));
            filter();
        });
    });
    search?.addEventListener('input', filter);
    document.querySelector('[data-home-search]')?.addEventListener('submit', event => { event.preventDefault(); filter(); });
    filter();
    const slides = [...document.querySelectorAll('[data-slide]')];
    const dots = [...document.querySelectorAll('[data-slide-to]')];
    // Manual carousel avoids unexpected movement while reading or using a keyboard.
    dots.forEach(button => button.addEventListener('click', () => {
        const index = Number(button.dataset.slideTo);
        slides.forEach((slide, i) => { slide.hidden = i !== index; });
        dots.forEach((dot, i) => { dot.classList.toggle('is-active', i === index); dot.setAttribute('aria-pressed', String(i === index)); });
    }));
})();
