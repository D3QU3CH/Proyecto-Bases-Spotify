function initTipoUsuarioForm() {
    const radios = document.querySelectorAll('input[name="tipoUsuario"]');
    const seccionSuscripcion = document.getElementById('seccionSuscripcion');
    if (!radios.length || !seccionSuscripcion) return;

    function toggleSuscripcion() {
        const seleccionado = document.querySelector('input[name="tipoUsuario"]:checked');
        seccionSuscripcion.style.display = (seleccionado && seleccionado.value === 'PREMIUM') ? 'block' : 'none';
    }

    radios.forEach(r => r.addEventListener('change', toggleSuscripcion));
    toggleSuscripcion();
}

function initHomeCarousels() {
    document.querySelectorAll('.carousel-wrap').forEach(wrap => {
        const track = wrap.querySelector('.carousel-track');
        const btnLeft = wrap.querySelector('.carousel-btn-left');
        const btnRight = wrap.querySelector('.carousel-btn-right');
        if (!track) return;

        const scrollAmount = () => Math.min(track.clientWidth * 0.8, 300);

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

        // Keyboard navigation support
        track.addEventListener('keydown', (e) => {
            if (e.key === 'ArrowLeft') {
                e.preventDefault();
                track.scrollBy({ left: -scrollAmount(), behavior: 'smooth' });
            } else if (e.key === 'ArrowRight') {
                e.preventDefault();
                track.scrollBy({ left: scrollAmount(), behavior: 'smooth' });
            }
        });
    });
}

// Play button on hover for song cards
function initSongCardPlayButtons() {
    document.querySelectorAll('.song-card .song-play-btn').forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            const card = this.closest('.song-card');
            const title = card.querySelector('.song-title')?.textContent || 'Canción';
            alert('🔊 Reproduciendo: ' + title + '\n(Preview de audio - integración con Deezer pendiente)');
            // Aquí iría la lógica para reproducir el preview real
        });
    });
}

document.addEventListener('DOMContentLoaded', function () {
    initTipoUsuarioForm();
    initHomeCarousels();
    initSongCardPlayButtons();
});