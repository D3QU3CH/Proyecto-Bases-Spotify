// ── Preview del formulario de crear playlist ─────────────────
(function () {
    const nombreInput = document.getElementById('playlistNombre');
    const counter = document.getElementById('charCounter');
    const btnGuardar = document.getElementById('btnGuardarPlaylist');
    const previewCover = document.getElementById('playlistPreviewCover');
    const previewIcon = document.getElementById('playlistPreviewIcon');
    const form = document.getElementById('formPlaylist');

    if (!nombreInput || !previewCover)
        return;

    const SWATCHES = ['swatch-0', 'swatch-1', 'swatch-2', 'swatch-3', 'swatch-4', 'swatch-5'];
    const MIN_LEN = 2, MAX_LEN = 100;

    function hashTexto(str) {
        let h = 0;
        for (let i = 0; i < str.length; i++)
            h = (h * 31 + str.charCodeAt(i)) % 997;
        return Math.abs(h);
    }

    function obtenerSpanIniciales() {
        let span = document.getElementById('playlistPreviewInitials');
        if (!span) {
            span = document.createElement('span');
            span.id = 'playlistPreviewInitials';
            previewCover.appendChild(span);
        }
        return span;
    }

    function actualizarPreview() {
        const valorCrudo = nombreInput.value;
        const valor = valorCrudo.trim();

        if (counter) {
            counter.textContent = String(valorCrudo.length);
            counter.style.color = valorCrudo.length > MAX_LEN ? 'var(--red)' : '';
        }

        SWATCHES.forEach(s => previewCover.classList.remove(s));

        if (valor.length === 0) {
            previewCover.classList.add('swatch-empty');
            if (previewIcon)
                previewIcon.style.display = 'flex';
            const span = document.getElementById('playlistPreviewInitials');
            if (span)
                span.remove();
        } else {
            previewCover.classList.remove('swatch-empty');
            previewCover.classList.add(SWATCHES[hashTexto(valor) % SWATCHES.length]);
            if (previewIcon)
                previewIcon.style.display = 'none';
            obtenerSpanIniciales().textContent = valor.substring(0, 2).toUpperCase();
        }

        const esValido = valor.length >= MIN_LEN && valorCrudo.length <= MAX_LEN;
        if (btnGuardar)
            btnGuardar.disabled = !esValido;
        nombreInput.classList.toggle('input-invalid', valorCrudo.length > 0 && valor.length < MIN_LEN);
    }

    nombreInput.addEventListener('input', actualizarPreview);
    actualizarPreview();

    if (form) {
        form.addEventListener('submit', (e) => {
            const valor = nombreInput.value.trim();
            if (valor.length < MIN_LEN || nombreInput.value.length > MAX_LEN) {
                e.preventDefault();
                nombreInput.classList.add('input-invalid');
                nombreInput.focus();
            }
        });
    }
})();

// ── Filtro de "Mis Playlists" ─────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('filtroPlaylists');
    const grid = document.getElementById('playlistGrid');
    const sinResultados = document.getElementById('sinResultadosPlaylist');
    const counter = document.getElementById('countPlaylists');
    if (!input || !grid)
        return;

    const total = grid.querySelectorAll('.playlist-card').length;

    input.addEventListener('input', () => {
        const q = input.value.trim().toLowerCase();
        let visibles = 0;
        grid.querySelectorAll('.playlist-card').forEach(card => {
            const coincide = (card.getAttribute('data-nombre') || '').includes(q);
            card.style.display = coincide ? '' : 'none';
            if (coincide)
                visibles++;
        });
        if (sinResultados)
            sinResultados.style.display = visibles === 0 ? 'block' : 'none';
        if (counter)
            counter.textContent = q === '' ? total + ' playlist(s)' : visibles + ' de ' + total + ' playlist(s)';
    });
});

// ── Filtro de canciones disponibles (verPlaylist) ─────────────
document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('filtroCanciones');
    const grid = document.getElementById('cancionGrid');
    const sinResultados = document.getElementById('sinResultadosCanciones');
    if (!input || !grid)
        return;

    input.addEventListener('input', () => {
        const q = input.value.trim().toLowerCase();
        let visibles = 0;
        grid.querySelectorAll('.pv-available-card').forEach(card => {
            const coincide = (card.getAttribute('data-busqueda') || '').includes(q);
            card.style.display = coincide ? '' : 'none';
            if (coincide)
                visibles++;
        });
        if (sinResultados)
            sinResultados.style.display = visibles === 0 ? 'block' : 'none';
    });
});

// ── Play desde card en indexPlaylists ────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.playlist-card').forEach(card => {
        const playBtn = card.querySelector('.playlist-card-play');
        const dataEl = card.querySelector('.playlist-card-songs-data');
        if (!playBtn || !dataEl)
            return;

        playBtn.addEventListener('click', (e) => {
            e.preventDefault();
            e.stopPropagation();

            const spans = dataEl.querySelectorAll('span');
            if (!spans.length)
                return;

            const queueLocal = Array.from(spans).map(s => ({
                    title: s.dataset.title || '',
                    artist: s.dataset.artist || '',
                    cover: s.dataset.cover || '',
                    preview: s.dataset.preview || '',
                    idCancion: s.dataset.idCancion || ''
                })).filter(t => t.preview);

            if (!queueLocal.length)
                return;
            window.setQueueAndPlay(queueLocal, 0);
        });
    });
});

// ── Play desde verPlaylist ────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    const filas = document.querySelectorAll('.pv-song-row');
    if (!filas.length)
        return;

    const playlistQueue = Array.from(filas).map(f => ({
            title: f.dataset.title || '',
            artist: f.dataset.artist || '',
            cover: f.dataset.cover || '',
            preview: f.dataset.preview || '',
            idCancion: f.dataset.idCancion || ''
        })).filter(t => t.preview);

    function activarFila(idx) {
        filas.forEach((f, i) => f.classList.toggle('track-active', i === idx));
    }

    /* Click en cover o info de la fila → reproduce */
    filas.forEach((fila, i) => {
        const clickables = fila.querySelectorAll('.pv-song-cover, .pv-song-info');
        clickables.forEach(el => {
            el.addEventListener('click', () => {
                window.setQueueAndPlay(playlistQueue, i);
                activarFila(i);
            });
        });
    });

    /* Botón play all */
    document.getElementById('btnPlayAll')?.addEventListener('click', () => {
        window.setQueueAndPlay(playlistQueue, 0);
        activarFila(0);
    });

    /* Sincronizar fila activa cuando cambia el audio */
    const audio = document.getElementById('audioPlayer');
    if (audio) {
        audio.addEventListener('play', () => {
            playlistQueue.forEach((t, i) => {
                if (audio.src && audio.src === t.preview)
                    activarFila(i);
            });
        });
    }
});