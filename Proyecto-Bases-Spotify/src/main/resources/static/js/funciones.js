function initTipoUsuarioForm() {
    const radios = document.querySelectorAll('input[name="tipoUsuario"]');
    const seccionSuscripcion = document.getElementById('seccionSuscripcion');
    if (!radios.length || !seccionSuscripcion) return;

    function toggleSuscripcion() {
        const seleccionado = document.querySelector('input[name="tipoUsuario"]:checked');
        seccionSuscripcion.style.display = (seleccionado && seleccionado.value === 'PREMIUM') ? 'block' : 'none';
    }

    radios.forEach(r => r.addEventListener('change', toggleSuscripcion));
    toggleSuscripcion(); // ejecutar al cargar por si ya está seleccionado PREMIUM
}

document.addEventListener('DOMContentLoaded', function () {
    initTipoUsuarioForm();
});