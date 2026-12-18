document.querySelectorAll('form[data-swap-pair]').forEach(form => {
    const [first, second] = form.querySelectorAll('select');
    function filterTargets() {
        const allowed = new Set((first.selectedOptions[0]?.dataset.targets || '').split(','));
        second.disabled = !first.value;
        for (const option of second.options) {
            if (!option.value) continue;
            option.disabled = option.hidden = !allowed.has(option.value);
        }
        if (!allowed.has(second.value)) second.value = '';
    }
    first.addEventListener('change', filterTargets);
    filterTargets();
});
