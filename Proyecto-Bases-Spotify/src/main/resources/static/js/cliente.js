// ── Buscador canciones ────────────────────────────────────────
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
            if (match) visible++;
        });
        if (countCanciones) countCanciones.textContent = visible + ' canciones';
    });
}

// ── Play canciones (página /cliente/canciones/) ───────────────
document.querySelectorAll('.song-card-cliente').forEach(card => {
    const btn = card.querySelector('.song-card-cliente-play-btn');

    function doPlay() {
        const allCards = Array.from(document.querySelectorAll('.song-card-cliente'));
        const allTracks = allCards
            .filter(c => c.dataset.audio)
            .map(c => ({
                title:     c.dataset.titulo   || '',
                artist:    c.dataset.artista  || '',
                cover:     c.dataset.cover    || '',
                preview:   c.dataset.audio    || '',
                idCancion: c.dataset.idCancion || ''
            }));

        const preview = card.dataset.audio || '';
        if (!preview) return;

        const trackIdx = allTracks.findIndex(t => t.preview === preview);
        window.setQueueAndPlay(allTracks, trackIdx >= 0 ? trackIdx : 0);
    }

    card.addEventListener('click', doPlay);
    if (btn) btn.addEventListener('click', e => { e.stopPropagation(); doPlay(); });
});

// ── Buscador artistas ─────────────────────────────────────────
const searchArtistas = document.getElementById('searchArtistas');
const countArtistas = document.getElementById('countArtistas');

if (searchArtistas) {
    searchArtistas.addEventListener('input', function () {
        const q = this.value.toLowerCase().trim();
        const cards = document.querySelectorAll('#artistasGrid .artista-card-cliente');
        let visible = 0;
        cards.forEach(card => {
            const nombre = (card.dataset.nombre || '').toLowerCase();
            const pais   = (card.dataset.pais   || '').toLowerCase();
            const match  = nombre.includes(q) || pais.includes(q);
            card.classList.toggle('hidden-card', !match);
            if (match) visible++;
        });
        if (countArtistas) countArtistas.textContent = visible + ' artistas';
    });
}

// ── DOMContentLoaded ──────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {

    // ── Buscador álbums ───────────────────────────────────────
    const inputAlbums   = document.getElementById('searchAlbums');
    const counterAlbums = document.getElementById('countAlbums');
    if (inputAlbums) {
        inputAlbums.addEventListener('input', function () {
            const q = this.value.toLowerCase().trim();
            let visible = 0;
            document.querySelectorAll('.album-card-cliente').forEach(card => {
                const match =
                    (card.dataset.nombre  || '').toLowerCase().includes(q) ||
                    (card.dataset.artista || '').toLowerCase().includes(q);
                card.style.display = match ? '' : 'none';
                if (match) visible++;
            });
            if (counterAlbums) counterAlbums.textContent = visible + ' álbum(s)';
        });
    }

    // ── Play álbum listado ────────────────────────────────────
    document.querySelectorAll('.album-card-play').forEach(btn => {
        btn.addEventListener('click', e => {
            e.stopPropagation();
            const card  = btn.closest('.album-card-cliente');
            const spans = card.querySelectorAll('.album-tracks-data span');
            if (!spans.length) return;

            const newQueue = Array.from(spans).map(s => ({
                title:     s.dataset.title    || '',
                artist:    s.dataset.artista  || '',
                cover:     s.dataset.cover    || '',
                preview:   s.dataset.audio    || '',
                idCancion: s.dataset.idCancion || ''
            })).filter(t => t.preview);

            if (!newQueue.length) return;
            window.setQueueAndPlay(newQueue, 0);
        });
    });

    document.querySelectorAll('.album-card-cliente').forEach(card => {
        card.addEventListener('click', e => {
            if (e.target.closest('.album-card-play')) return;
            const href = card.dataset.href;
            if (href) window.location.href = href;
        });
    });

    // ── Play álbum detalle ────────────────────────────────────
    const trackEls = document.querySelectorAll('.album-track');
    if (trackEls.length) {
        const albumQueue = Array.from(trackEls).map(t => ({
            title:     t.dataset.title    || '',
            artist:    t.dataset.artista  || '',
            cover:     t.dataset.cover    || '',
            preview:   t.dataset.audio    || '',
            idCancion: t.dataset.idCancion || ''
        }));

        function activarFila(idx) {
            trackEls.forEach((t, i) => t.classList.toggle('track-active', i === idx));
        }

        trackEls.forEach((t, i) => {
            t.addEventListener('click', () => {
                window.setQueueAndPlay(albumQueue, i);
                activarFila(i);
            });
        });

        document.getElementById('btnPlayAll')?.addEventListener('click', () => {
            window.setQueueAndPlay(albumQueue, 0);
            activarFila(0);
        });

        const audio = document.getElementById('audioPlayer');
        if (audio) {
            audio.addEventListener('play', () => {
                albumQueue.forEach((t, i) => {
                    if (audio.src && audio.src === t.preview) activarFila(i);
                });
            });
        }
    }

    // ── Play Top Canciones ────────────────────────────────────
    const rows = document.querySelectorAll('.top-cancion-row');
    if (rows.length) {
        const allTracks = Array.from(rows)
            .filter(r => r.dataset.audio)
            .map(r => ({
                title:     r.dataset.titulo    || '',
                artist:    '',
                cover:     r.dataset.cover     || '',
                preview:   r.dataset.audio     || '',
                idCancion: r.dataset.idCancion || ''
            }));

        rows.forEach(row => {
            const btn = row.querySelector('.top-cancion-play-btn');

            function doPlay(e) {
                if (e) e.stopPropagation();
                const preview = row.dataset.audio || '';
                if (!preview) return;
                const trackIdx = allTracks.findIndex(t => t.preview === preview);
                window.setQueueAndPlay(allTracks, trackIdx >= 0 ? trackIdx : 0);
            }

            row.addEventListener('click', doPlay);
            if (btn) btn.addEventListener('click', doPlay);
        });
    }

});