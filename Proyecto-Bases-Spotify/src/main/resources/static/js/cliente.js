/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/javascript.js to edit this template
 */


// ── Buscador ──────────────────────────────────────────────────
const searchCanciones = document.getElementById('searchCanciones');
const countCanciones = document.getElementById('countCanciones');

if (searchCanciones) {
    searchCanciones.addEventListener('input', function () {
        const q = this.value.toLowerCase().trim();
        const cards = document.querySelectorAll('#cancionesGrid .song-card-cliente');
        let visible = 0;
        cards.forEach(card => {
            const titulo = (card.dataset.titulo || '').toLowerCase();
            const artista = (card.dataset.artista || '').toLowerCase();
            const match = titulo.includes(q) || artista.includes(q);
            card.classList.toggle('hidden-card', !match);
            if (match)
                visible++;
        });
        if (countCanciones) {
            countCanciones.textContent = visible + ' canciones';
        }
    });
}

// ── Play ──────────────────────────────────────────────────────
document.querySelectorAll('.song-card-cliente').forEach((card, idx) => {
    const btn = card.querySelector('.song-card-cliente-play-btn');

    function doPlay() {
        const allCards = Array.from(document.querySelectorAll('.song-card-cliente'));
        const allTracks = allCards
                .filter(c => c.dataset.audio)
                .map(c => ({
                        title: c.dataset.titulo || '',
                        artist: c.dataset.artista || '',
                        cover: c.dataset.cover || '',
                        preview: c.dataset.audio || ''
                    }));
        const clickedTrack = {
            title: card.dataset.titulo || '',
            artist: card.dataset.artista || '',
            cover: card.dataset.cover || '',
            preview: card.dataset.audio || ''
        };
        if (!clickedTrack.preview)
            return;
        const trackIdx = allTracks.findIndex(t => t.preview === clickedTrack.preview);
        window.queue = allTracks;
        window.currentIdx = trackIdx >= 0 ? trackIdx : 0;
        if (typeof playTrack === 'function')
            playTrack(allTracks[window.currentIdx], window.currentIdx);

        // Registrar reproducción
        const idCancion = card.dataset.idCancion;
        if (idCancion) {
            const token = document.cookie.split(';')
                    .find(c => c.trim().startsWith('XSRF-TOKEN='))
                    ?.split('=')[1];
            fetch('/cliente/reproduccion/' + idCancion, {
                method: 'POST',
                headers: {'X-XSRF-TOKEN': token || ''}
            });
        }
    }

    // Click en toda la card o en el botón play
    card.addEventListener('click', doPlay);
    if (btn) {
        btn.addEventListener('click', e => {
            e.stopPropagation();
            doPlay();
        });
    }
});

const searchArtistas = document.getElementById('searchArtistas');
const countArtistas = document.getElementById('countArtistas');

if (searchArtistas) {
    searchArtistas.addEventListener('input', function () {
        const q = this.value.toLowerCase().trim();
        const cards = document.querySelectorAll('#artistasGrid .artista-card-cliente');
        let visible = 0;
        cards.forEach(card => {
            const nombre = (card.dataset.nombre || '').toLowerCase();
            const pais = (card.dataset.pais || '').toLowerCase();
            const match = nombre.includes(q) || pais.includes(q);
            card.classList.toggle('hidden-card', !match);
            if (match)
                visible++;
        });
        if (countArtistas) {
            countArtistas.textContent = visible + ' artistas';
        }
    });
}