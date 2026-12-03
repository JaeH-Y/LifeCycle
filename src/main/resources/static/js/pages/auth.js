(() => {
    'use strict';

    document.querySelectorAll('[data-password-toggle]').forEach(button => {
        button.addEventListener('click', () => {
            const input = document.getElementById(button.dataset.passwordToggle);
            if (!input) return;
            const visible = input.type === 'password';
            input.type = visible ? 'text' : 'password';
            button.textContent = visible ? '숨김' : '표시';
            button.setAttribute('aria-pressed', String(visible));
            button.setAttribute('aria-label', `${input.id === 'password-confirm' ? '비밀번호 확인' : '비밀번호'} ${visible ? '숨기기' : '표시하기'}`);
        });
        const input = document.getElementById(button.dataset.passwordToggle);
        button.setAttribute('aria-label', `${input?.id === 'password-confirm' ? '비밀번호 확인' : '비밀번호'} 표시하기`);
    });

    const password = document.getElementById('password');
    const confirmation = document.getElementById('password-confirm');
    if (password && confirmation) {
        const validate = () => {
            const mismatch = confirmation.value !== '' && confirmation.value !== password.value;
            confirmation.setCustomValidity(mismatch ? '비밀번호가 일치하지 않아요.' : '');
            confirmation.setAttribute('aria-invalid', String(mismatch));
            document.getElementById('confirm-hint').textContent = mismatch ? '비밀번호가 일치하지 않아요.' : '';
        };
        password.addEventListener('input', validate);
        confirmation.addEventListener('input', validate);
        confirmation.form.addEventListener('submit', event => {
            validate();
            if (!confirmation.form.reportValidity()) event.preventDefault();
        });
    }
})();
