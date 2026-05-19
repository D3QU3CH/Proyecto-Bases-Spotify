function togglePlanFields(val) {
    document.getElementById('fieldSaltos').style.display  = (val === 'FREE')    ? 'block' : 'none';
    document.getElementById('fieldPremium').style.display = (val === 'PREMIUM') ? 'block' : 'none';
}

document.addEventListener('DOMContentLoaded', function () {
    const sel = document.getElementById('tipoUsuario');
    if (sel && sel.value) togglePlanFields(sel.value);
});