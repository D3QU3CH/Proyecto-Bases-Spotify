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

function initHomeCarousels() {
    document.querySelectorAll('.carousel-wrap').forEach(wrap => {
        const track = wrap.querySelector('.carousel-track');
        const btnLeft = wrap.querySelector('.carousel-btn-left');
        const btnRight = wrap.querySelector('.carousel-btn-right');
        if (!track) return;

        const scrollAmount = () => track.clientWidth * 0.8;

        if (btnLeft) {
            btnLeft.addEventListener('click', () => {
                track.scrollBy({ left: -scrollAmount(), behavior: 'smooth' });
            });
        }
        if (btnRight) {
            btnRight.addEventListener('click', () => {
                track.scrollBy({ left: scrollAmount(), behavior: 'smooth' });
            });
        }
    });
}

document.addEventListener('DOMContentLoaded', function () {
    initTipoUsuarioForm();
    initHomeCarousels();
});