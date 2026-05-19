
function initUserSearch() {
    const input   = document.getElementById('searchInput');
    const tbody   = document.getElementById('tableBody');
    const countEl = document.getElementById('rowCount');
    if (!input || !tbody) return;

    const allRows = () => [...tbody.querySelectorAll('tr:not(#emptyRow)')];

    function update() {
        const q = input.value.trim().toLowerCase();
        let visible = 0;
        allRows().forEach(tr => {
            const match = tr.textContent.toLowerCase().includes(q);
            tr.classList.toggle('hidden-row', !match);
            if (match) visible++;
        });
        const total = allRows().length;
        if (countEl) {
            countEl.textContent = q
                ? `${visible} de ${total} usuarios`
                : `${total} usuario${total !== 1 ? 's' : ''}`;
        }
    }

    input.addEventListener('input', update);
    update();
}

function togglePlanFields(val) {
    const fieldSaltos  = document.getElementById('fieldSaltos');
    const fieldPremium = document.getElementById('fieldPremium');
    if (fieldSaltos)  fieldSaltos.style.display  = (val === 'FREE')    ? 'block' : 'none';
    if (fieldPremium) fieldPremium.style.display  = (val === 'PREMIUM') ? 'block' : 'none';
}

function initPlanFields() {
    const sel = document.getElementById('tipoUsuario');
    if (sel && sel.value) togglePlanFields(sel.value);
    if (sel) sel.addEventListener('change', () => togglePlanFields(sel.value));
}

document.addEventListener('DOMContentLoaded', function () {
    initUserSearch();
    initPlanFields();
});